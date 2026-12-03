package org.microservices.productservice.config;

import lombok.RequiredArgsConstructor;
import org.microservices.productservice.entity.Product;
import org.microservices.productservice.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final ProductRepository repository;

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return; // la base contient déjà des produits
        }

        repository.saveAll(List.of(
                Product.builder().nom("Sauvage").marque("Dior")
                        .description("Fragrance fraîche et épicée, notes de bergamote et d'ambroxan")
                        .genre("HOMME").dosage(100).concentration("Eau de toilette")
                        .prix(new BigDecimal("14500.00")).quantiteStock(25).build(),

                Product.builder().nom("Bleu de Chanel").marque("Chanel")
                        .description("Boisé aromatique, élégant et intemporel")
                        .genre("HOMME").dosage(100).concentration("Eau de parfum")
                        .prix(new BigDecimal("17500.00")).quantiteStock(18).build(),

                Product.builder().nom("La Vie Est Belle").marque("Lancôme")
                        .description("Gourmand aux notes d'iris, de praliné et de vanille")
                        .genre("FEMME").dosage(75).concentration("Eau de parfum")
                        .prix(new BigDecimal("15800.00")).quantiteStock(30).build(),

                Product.builder().nom("J'adore").marque("Dior")
                        .description("Bouquet floral lumineux de jasmin et de rose")
                        .genre("FEMME").dosage(100).concentration("Eau de parfum")
                        .prix(new BigDecimal("18200.00")).quantiteStock(12).build(),

                Product.builder().nom("Acqua di Giò").marque("Giorgio Armani")
                        .description("Senteur marine, fraîche et légère")
                        .genre("HOMME").dosage(50).concentration("Eau de toilette")
                        .prix(new BigDecimal("9800.00")).quantiteStock(40).build(),

                Product.builder().nom("Black Opium").marque("Yves Saint Laurent")
                        .description("Floral gourmand aux notes de café et de vanille")
                        .genre("FEMME").dosage(50).concentration("Eau de parfum")
                        .prix(new BigDecimal("12500.00")).quantiteStock(22).build(),

                Product.builder().nom("1 Million").marque("Paco Rabanne")
                        .description("Épicé et cuiré, sillage puissant")
                        .genre("HOMME").dosage(100).concentration("Eau de toilette")
                        .prix(new BigDecimal("11000.00")).quantiteStock(35).build(),

                Product.builder().nom("Chance").marque("Chanel")
                        .description("Floral frais et pétillant, notes d'agrumes et de jasmin")
                        .genre("FEMME").dosage(50).concentration("Eau de toilette")
                        .prix(new BigDecimal("13500.00")).quantiteStock(15).build(),
                Product.builder().nom("Libre").marque("Yves Saint Laurent")
                        .description("Floral aromatique, lavande et fleur d'oranger")
                        .genre("FEMME").dosage(50).concentration("Eau de parfum")
                        .prix(new BigDecimal("14000.00")).quantiteStock(20).build(),

                Product.builder().nom("Eros").marque("Versace")
                        .description("Frais et boisé, notes de menthe et de vanille")
                        .genre("HOMME").dosage(100).concentration("Eau de toilette")
                        .prix(new BigDecimal("10500.00")).quantiteStock(28).build()
        ));
    }
}

