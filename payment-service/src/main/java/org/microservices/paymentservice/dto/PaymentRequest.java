package org.microservices.paymentservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record PaymentRequest(
        @NotNull(message = "orderId est obligatoire") Long orderId,
        @NotNull(message = "customerId est obligatoire") Long customerId,
        @NotNull(message = "montant est obligatoire") @Positive(message = "montant doit etre positif") BigDecimal montant,
        String methode) { }
