package org.microservices.customerservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "customers")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String nom;

    @NotBlank
    private String prenom;

    @Email
    @NotBlank
    @Column(unique = true)
    private String email;

    private String telephone;
    private String adresse;
    private String ville;

    private LocalDate dateInscription;

    @Builder.Default
    @Column(name = "actif", nullable = false)
    private Boolean actif = true;

    @PrePersist
    void onCreate() {
        if (dateInscription == null) dateInscription = LocalDate.now();
        if (actif == null) actif = true;
    }
}