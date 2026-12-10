package org.microservices.productservice.controller;
import org.springframework.core.env.Environment;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.microservices.productservice.dto.DisponibiliteResponse;
import org.microservices.productservice.dto.StockRequest;
import org.microservices.productservice.entity.Product;
import org.microservices.productservice.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService service;
    private final Environment environment;
    @GetMapping
    public List<Product> getAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Product getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Product create(@Valid @RequestBody Product product) {
        return service.create(product);
    }

    @PutMapping("/{id}")
    public Product update(@PathVariable Long id, @Valid @RequestBody Product product) {
        return service.update(id, product);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    // --- Endpoints utilisés par le order-service ---

    @GetMapping("/{id}/disponibilite")
    public DisponibiliteResponse disponibilite(@PathVariable Long id,
                                               @RequestParam int quantite) {
        return service.verifierDisponibilite(id, quantite);
    }

    @PutMapping("/{id}/stock/decrementer")
    public Product decrementerStock(@PathVariable Long id,
                                    @Valid @RequestBody StockRequest request) {
        return service.decrementerStock(id, request.quantite());
    }

    @PutMapping("/{id}/stock/incrementer")
    public Product incrementerStock(@PathVariable Long id,
                                    @Valid @RequestBody StockRequest request) {
        return service.incrementerStock(id, request.quantite());
    }
    @GetMapping("/instance")
    public String getInstance() {
        return "product-service sur le port : "
                + environment.getProperty("local.server.port");
    }
}
