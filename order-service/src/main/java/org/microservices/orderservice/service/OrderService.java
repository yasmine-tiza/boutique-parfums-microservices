package org.microservices.orderservice.service;

import feign.FeignException;
import org.microservices.orderservice.client.CustomerRestClient;
import org.microservices.orderservice.client.ProductRestClient;
import org.microservices.orderservice.dto.CustomerDto;
import org.microservices.orderservice.dto.OrderLineRequest;
import org.microservices.orderservice.dto.OrderRequest;
import org.microservices.orderservice.dto.OrderResponse;
import org.microservices.orderservice.dto.ProductDto;
import org.microservices.orderservice.dto.StockRequest;
import org.microservices.orderservice.exception.ApiException;
import org.microservices.orderservice.model.Commande;
import org.microservices.orderservice.model.LigneCommande;
import org.microservices.orderservice.model.StatutCommande;
import org.microservices.orderservice.repository.CommandeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final CommandeRepository commandeRepository;
    private final CustomerRestClient customerRestClient;
    private final ProductRestClient productRestClient;

    public OrderService(
            CommandeRepository commandeRepository,
            CustomerRestClient customerRestClient,
            ProductRestClient productRestClient) {
        this.commandeRepository = commandeRepository;
        this.customerRestClient = customerRestClient;
        this.productRestClient = productRestClient;
    }

    public OrderResponse createOrder(OrderRequest request) {
        if (request == null || request.getCustomerId() == null) {
            throw ApiException.badRequest("L'identifiant client (customerId) est obligatoire.");
        }
        if (request.getLignes() == null || request.getLignes().isEmpty()) {
            throw ApiException.badRequest("La commande doit contenir au moins une ligne.");
        }

        CustomerDto customer = fetchCustomer(request.getCustomerId());
        if (!isCustomerActive(customer)) {
            throw ApiException.conflict("Le client " + request.getCustomerId() + " n'est pas actif.");
        }

        Map<Long, ProductDto> productsById = new LinkedHashMap<>();
        for (OrderLineRequest line : request.getLignes()) {
            if (line.getProductId() == null || line.getQuantite() == null || line.getQuantite() <= 0) {
                throw ApiException.badRequest("Chaque ligne doit avoir un productId et une quantite strictement positive.");
            }
            ProductDto product = fetchProduct(line.getProductId());
            if (product.getStock() == null || product.getStock() < line.getQuantite()) {
                throw ApiException.conflict("Stock insuffisant pour le produit " + line.getProductId());
            }
            productsById.put(line.getProductId(), product);
        }

        Commande commande = new Commande();
        commande.setCustomerId(request.getCustomerId());
        commande.setDateCommande(LocalDateTime.now());
        commande.setStatut(StatutCommande.PENDING);

        List<LigneCommande> lignesEntites = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (OrderLineRequest lineReq : request.getLignes()) {
            ProductDto product = productsById.get(lineReq.getProductId());
            BigDecimal prixUnitaire = product.getPrix() != null ? product.getPrix() : BigDecimal.ZERO;

            LigneCommande ligne = new LigneCommande();
            ligne.setProductId(lineReq.getProductId());
            ligne.setQuantite(lineReq.getQuantite());
            ligne.setPrixUnitaire(prixUnitaire);
            ligne.setCommande(commande);
            lignesEntites.add(ligne);

            total = total.add(prixUnitaire.multiply(BigDecimal.valueOf(lineReq.getQuantite())));
        }

        commande.setLignes(lignesEntites);
        commande.setTotal(total);
        commande = commandeRepository.save(commande);

        List<OrderLineRequest> decrementedLines = new ArrayList<>();
        try {
            for (OrderLineRequest lineReq : request.getLignes()) {
                productRestClient.decreaseStock(
                        lineReq.getProductId(),
                        new StockRequest(lineReq.getQuantite()));
                decrementedLines.add(lineReq);
            }
        } catch (FeignException ex) {
            log.warn("Erreur Feign lors de la decrementation du stock pour la commande {}", commande.getId(), ex);
            compensateStock(decrementedLines);
            commande.setStatut(StatutCommande.CANCELLED);
            commande.setMotifAnnulation("Echec lors de la mise a jour du stock produit");
            commandeRepository.save(commande);
            throw toApiException(
                    ex,
                    "Produit introuvable lors de la mise a jour du stock.",
                    "Conflit ou stock insuffisant lors de la mise a jour du stock.",
                    "Service produit indisponible pendant la commande."
            );
        } catch (RuntimeException ex) {
            log.error("Erreur inattendue lors de la decrementation du stock pour la commande {}", commande.getId(), ex);
            compensateStock(decrementedLines);
            commande.setStatut(StatutCommande.CANCELLED);
            commande.setMotifAnnulation("Erreur interne lors de la validation de la commande");
            commandeRepository.save(commande);
            throw ApiException.serviceUnavailable("Erreur lors de la mise a jour du stock.");
        }

        commande.setStatut(StatutCommande.CONFIRMED);
        commande = commandeRepository.save(commande);
        return toResponse(commande);
    }

    public List<OrderResponse> getAllOrders() {
        return commandeRepository.findAll().stream().map(this::toResponse).toList();
    }

    public OrderResponse getOrderById(Long id) {
        Commande commande = commandeRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Commande introuvable avec l'id : " + id));
        return toResponse(commande);
    }

    public List<OrderResponse> getOrdersByCustomerId(Long customerId) {
        return commandeRepository.findByCustomerId(customerId).stream().map(this::toResponse).toList();
    }

    private CustomerDto fetchCustomer(Long customerId) {
        try {
            CustomerDto customer = customerRestClient.getCustomerById(customerId);
            if (customer == null) {
                throw ApiException.notFound("Client introuvable : " + customerId);
            }
            return customer;
        } catch (FeignException ex) {
            throw toApiException(
                    ex,
                    "Client introuvable : " + customerId,
                    "Conflit lors de la recuperation du client : " + customerId,
                    "Service client indisponible."
            );
        }
    }

    private ProductDto fetchProduct(Long productId) {
        try {
            ProductDto product = productRestClient.getProductById(productId);
            if (product == null) {
                throw ApiException.notFound("Produit introuvable : " + productId);
            }
            return product;
        } catch (FeignException ex) {
            throw toApiException(
                    ex,
                    "Produit introuvable : " + productId,
                    "Conflit lors de la recuperation du produit : " + productId,
                    "Service produit indisponible."
            );
        }
    }

    private boolean isCustomerActive(CustomerDto customer) {
        return customer != null && Boolean.TRUE.equals(customer.getActif());
    }

    private void compensateStock(List<OrderLineRequest> decrementedLines) {
        for (OrderLineRequest line : decrementedLines) {
            try {
                productRestClient.increaseStock(
                        line.getProductId(),
                        new StockRequest(line.getQuantite()));
            } catch (Exception ex) {
                log.error("Echec de compensation du stock pour le produit {} (quantite {})",
                        line.getProductId(), line.getQuantite(), ex);
            }
        }
    }

    private ApiException toApiException(
            FeignException ex,
            String notFoundMessage,
            String conflictMessage,
            String unavailableMessage) {
        if (ex.status() == 404) {
            return ApiException.notFound(notFoundMessage);
        }
        if (ex.status() == 409 || ex.status() == 400) {
            return ApiException.conflict(conflictMessage);
        }
        return ApiException.serviceUnavailable(unavailableMessage);
    }

    private OrderResponse toResponse(Commande commande) {
        OrderResponse res = new OrderResponse();
        res.setId(commande.getId());
        res.setCustomerId(commande.getCustomerId());
        res.setDateCommande(commande.getDateCommande());
        res.setStatut(commande.getStatut());
        res.setTotal(commande.getTotal());
        res.setMotifAnnulation(commande.getMotifAnnulation());

        if (commande.getLignes() != null) {
            List<OrderResponse.OrderLineItemResponse> items = commande.getLignes().stream().map(l -> {
                OrderResponse.OrderLineItemResponse item = new OrderResponse.OrderLineItemResponse();
                item.setId(l.getId());
                item.setProductId(l.getProductId());
                item.setQuantite(l.getQuantite());
                item.setPrixUnitaire(l.getPrixUnitaire());
                return item;
            }).toList();
            res.setLignes(items);
        }
        return res;
    }
}