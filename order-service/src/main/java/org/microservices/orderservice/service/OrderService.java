package org.microservices.orderservice.service;

import feign.FeignException;
import org.microservices.orderservice.client.CustomerRestClient;
import org.microservices.orderservice.client.ProductRestClient;
import org.microservices.orderservice.dto.CustomerDto;
import org.microservices.orderservice.dto.OrderLineRequest;
import org.microservices.orderservice.dto.OrderRequest;
import org.microservices.orderservice.dto.OrderResponse;
import org.microservices.orderservice.dto.ProductDto;
import org.microservices.orderservice.exception.ApiException;
import org.microservices.orderservice.model.Commande;
import org.microservices.orderservice.model.LigneCommande;
import org.microservices.orderservice.model.StatutCommande;
import org.microservices.orderservice.repository.CommandeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class OrderService {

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

    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        if (request == null || request.getCustomerId() == null) {
            throw ApiException.badRequest("L'identifiant client (customerId) est obligatoire.");
        }
        if (request.getLignes() == null || request.getLignes().isEmpty()) {
            throw ApiException.badRequest("La commande doit contenir au moins une ligne.");
        }

        // 1. Vérifier le client
        CustomerDto customer = fetchCustomer(request.getCustomerId());
        if (!isCustomerActive(customer)) {
            throw ApiException.conflict("Le client " + request.getCustomerId() + " n'est pas actif.");
        }

        // 2. Vérifier tous les produits et le stock AVANT toute modification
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

        // 3. Préparer et sauvegarder la commande initiale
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

        // 4. Décrémenter le stock avec compensation en cas d'échec
        List<OrderLineRequest> decrementedLines = new ArrayList<>();
        try {
            for (OrderLineRequest lineReq : request.getLignes()) {
                productRestClient.decrementStock(lineReq.getProductId(), lineReq.getQuantite());
                decrementedLines.add(lineReq);
            }
        } catch (FeignException ex) {
            compensateStock(decrementedLines);
            commande.setStatut(StatutCommande.CANCELLED);
            commande.setMotifAnnulation("Echec lors de la mise a jour du stock produit");
            commandeRepository.save(commande);
            if (ex.status() == 404) {
                throw ApiException.notFound("Produit introuvable lors de la mise a jour du stock.");
            }
            if (ex.status() == 409 || ex.status() == 400) {
                throw ApiException.conflict("Conflit ou stock insuffisant lors de la mise a jour du stock.");
            }
            throw ApiException.serviceUnavailable("Service produit indisponible pendant la commande.");
        } catch (RuntimeException ex) {
            compensateStock(decrementedLines);
            commande.setStatut(StatutCommande.CANCELLED);
            commande.setMotifAnnulation("Erreur interne lors de la validation de la commande");
            commandeRepository.save(commande);
            throw ApiException.serviceUnavailable("Erreur lors de la mise a jour du stock.");
        }

        // 5. Confirmer la commande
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
            if (ex.status() == 404) {
                throw ApiException.notFound("Client introuvable : " + customerId);
            }
            throw ApiException.serviceUnavailable("Service client indisponible.");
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
            if (ex.status() == 404) {
                throw ApiException.notFound("Produit introuvable : " + productId);
            }
            throw ApiException.serviceUnavailable("Service produit indisponible.");
        }
    }

    private boolean isCustomerActive(CustomerDto customer) {
        // Adapte selon le champ réel de CustomerDto (ex: customer.isActif() ou customer.getActif())
        return true;
    }

    private void compensateStock(List<OrderLineRequest> decrementedLines) {
        for (OrderLineRequest line : decrementedLines) {
            try {
                productRestClient.decrementStock(line.getProductId(), -line.getQuantite());
            } catch (Exception ignored) {
                // On tente de restaurer toutes les lignes déjà décrémentées
            }
        }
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