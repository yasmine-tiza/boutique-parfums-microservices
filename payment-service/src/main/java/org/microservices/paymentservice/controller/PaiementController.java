package org.microservices.paymentservice.controller;

import jakarta.validation.Valid;
import org.microservices.paymentservice.dto.PaymentRequest;
import org.microservices.paymentservice.model.Paiement;
import org.microservices.paymentservice.service.PaiementService;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/payments")
public class PaiementController {

    private final PaiementService service;
    private final Environment environment;

    public PaiementController(PaiementService service, Environment environment) {
        this.service = service;
        this.environment = environment;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Paiement pay(@Valid @RequestBody PaymentRequest request) { return service.pay(request); }

    @PutMapping("/{id}/refund")
    public Paiement refund(@PathVariable Long id) { return service.refund(id); }

    @GetMapping("/{id}")
    public Paiement findById(@PathVariable Long id) { return service.findById(id); }

    @GetMapping("/order/{orderId}")
    public Paiement findByOrderId(@PathVariable Long orderId) { return service.findByOrderId(orderId); }

    @GetMapping
    public List<Paiement> findAll() { return service.findAll(); }

    @GetMapping("/instance")
    public Map<String, String> instance() {
        return Map.of("service", "payment-service",
                "port", String.valueOf(environment.getProperty("local.server.port")));
    }
}
