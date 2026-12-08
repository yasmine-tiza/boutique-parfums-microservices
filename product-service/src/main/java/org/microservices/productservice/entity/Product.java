package org.microservices.productservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "products")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String nom;

    @NotBlank
    private String marque;

    private String description;

    @NotBlank
    private String genre;           // "Homme", "Femme" ou "Mixte"

    @NotBlank
    private String concentration;   // "Eau de toilette" ou "Eau de parfum"

    @Min(1)
    private int dosage;             // volume du flacon en ml

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal prix;

    @Min(0)
    private int quantiteStock;
}
