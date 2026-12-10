package org.microservices.paymentservice.service;

import org.microservices.paymentservice.dto.PaymentRequest;
import org.microservices.paymentservice.exception.ApiException;
import org.microservices.paymentservice.model.Paiement;
import org.microservices.paymentservice.model.StatutPaiement;
import org.microservices.paymentservice.repository.PaiementRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PaiementService {

    private final PaiementRepository repository;
    private final BigDecimal plafond;

    public PaiementService(PaiementRepository repository,
                           @Value("${payment.plafond:100000}") BigDecimal plafond) {
        this.repository = repository;
        this.plafond = plafond;
    }

    @Transactional
    public Paiement pay(PaymentRequest request) {
        Optional<Paiement> existant = repository.findByOrderId(request.orderId());
        if (existant.isPresent()) {                       // idempotence
            Paiement p = existant.get();
            if (p.getStatut() == StatutPaiement.REFUNDED) {
                throw ApiException.conflict("Le paiement de la commande " + request.orderId() + " a deja ete rembourse.");
            }
            return p;
        }
        if (request.montant().compareTo(plafond) > 0) {
            throw ApiException.paymentRefused("Paiement refuse : le montant " + request.montant()
                    + " depasse le plafond autorise (" + plafond + ").");
        }
        Paiement p = new Paiement();
        p.setOrderId(request.orderId());
        p.setCustomerId(request.customerId());
        p.setMontant(request.montant());
        p.setMethode(request.methode() != null ? request.methode() : "CARTE");
        p.setStatut(StatutPaiement.PAID);
        p.setDatePaiement(LocalDateTime.now());
        return repository.save(p);
    }

    @Transactional
    public Paiement refund(Long id) {                     // compensation, idempotente
        Paiement p = findById(id);
        if (p.getStatut() == StatutPaiement.PAID) {
            p.setStatut(StatutPaiement.REFUNDED);
            p = repository.save(p);
        }
        return p;
    }

    public Paiement findById(Long id) {
        return repository.findById(id).orElseThrow(() -> ApiException.notFound("Paiement introuvable : " + id));
    }

    public Paiement findByOrderId(Long orderId) {
        return repository.findByOrderId(orderId)
                .orElseThrow(() -> ApiException.notFound("Aucun paiement pour la commande : " + orderId));
    }

    public List<Paiement> findAll() { return repository.findAll(); }
}
