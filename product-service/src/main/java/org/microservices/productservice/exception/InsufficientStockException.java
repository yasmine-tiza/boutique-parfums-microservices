package org.microservices.productservice.exception;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(Long id, int quantiteDemandee) {
        super("Stock insuffisant pour le produit " + id
                + " (quantité demandée : " + quantiteDemandee + ")");
    }
}

