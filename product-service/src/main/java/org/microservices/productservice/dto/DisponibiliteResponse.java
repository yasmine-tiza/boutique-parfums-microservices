package org.microservices.productservice.dto;

import java.math.BigDecimal;

public record DisponibiliteResponse(
        Long produitId,
        boolean disponible,
        int quantiteStock,
        BigDecimal prix) {
}
