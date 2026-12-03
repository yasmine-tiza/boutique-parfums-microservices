package org.microservices.productservice.service;

import lombok.RequiredArgsConstructor;
import org.microservices.productservice.dto.DisponibiliteResponse;
import org.microservices.productservice.entity.Product;
import org.microservices.productservice.exception.InsufficientStockException;
import org.microservices.productservice.exception.ProductNotFoundException;
import org.microservices.productservice.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository repository;

    public List<Product> findAll() {
        return repository.findAll();
    }

    public Product findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    public Product create(Product product) {
        product.setId(null);
        return repository.save(product);
    }

    public Product update(Long id, Product product) {
        findById(id); // lève une 404 si le produit n'existe pas
        product.setId(id);
        return repository.save(product);
    }

    public void delete(Long id) {
        findById(id);
        repository.deleteById(id);
    }

    public DisponibiliteResponse verifierDisponibilite(Long id, int quantite) {
        Product p = findById(id);
        return new DisponibiliteResponse(
                p.getId(),
                p.getQuantiteStock() >= quantite,
                p.getQuantiteStock(),
                p.getPrix());
    }

    @Transactional
    public Product decrementerStock(Long id, int quantite) {
        findById(id); // 404 si inexistant
        int lignesModifiees = repository.decrementerStock(id, quantite);
        if (lignesModifiees == 0) {
            throw new InsufficientStockException(id, quantite);
        }
        return findById(id);
    }

    @Transactional
    public Product incrementerStock(Long id, int quantite) {
        findById(id);
        repository.incrementerStock(id, quantite);
        return findById(id);
    }
}

