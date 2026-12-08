package org.microservices.customerservice.config;

import lombok.RequiredArgsConstructor;
import org.microservices.customerservice.entity.Customer;
import org.microservices.customerservice.repository.CustomerRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final CustomerRepository repository;

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return; // la base contient déjà des clients
        }

        repository.saveAll(List.of(
                Customer.builder()
                        .nom("HOCINE").prenom("Zahia")
                        .email("zahia.hocine@mail.com")
                        .telephone("0555123456")
                        .adresse("12 rue des Roses")
                        .ville("Tizi-Ouzou")
                        .actif(true).build(),

                Customer.builder()
                        .nom("YANINA").prenom("Narimane")
                        .email("narimane.yanina@mail.com")
                        .telephone("0666987654")
                        .adresse("5 avenue de la Paix")
                        .ville("Alger")
                        .actif(true).build(),

                Customer.builder()
                        .nom("TIZA").prenom("Yasmine")
                        .email("yasmine.tiza@mail.com")
                        .telephone("0777456123")
                        .adresse("8 rue Didouche")
                        .ville("Bejaia")
                        .actif(true).build(),

                Customer.builder()
                        .nom("BENALI").prenom("Karim")
                        .email("karim.benali@mail.com")
                        .telephone("0550111222")
                        .adresse("3 rue de la Liberté")
                        .ville("Oran")
                        .actif(false).build()
        ));
    }
}