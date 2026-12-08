package org.microservices.productservice.dto;

import jakarta.validation.constraints.Min;

public record StockRequest(@Min(1) int quantite) {
}

