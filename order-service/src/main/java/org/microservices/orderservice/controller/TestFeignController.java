package org.microservices.orderservice.controller;

import org.microservices.orderservice.client.CustomerRestClient;
import org.microservices.orderservice.client.ProductRestClient;
import org.microservices.orderservice.dto.CustomerDto;
import org.microservices.orderservice.dto.ProductDto;
import org.microservices.orderservice.repository.CommandeRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test-feign")
public class TestFeignController {

    private final CustomerRestClient customerRestClient;
    private final ProductRestClient productRestClient;
    private final CommandeRepository commandeRepository;

    public TestFeignController(
            CustomerRestClient customerRestClient,
            ProductRestClient productRestClient,
            CommandeRepository commandeRepository) {
        this.customerRestClient = customerRestClient;
        this.productRestClient = productRestClient;
        this.commandeRepository = commandeRepository;
    }

    @GetMapping("/ping")
    public String ping() {
        long count = commandeRepository.count();
        return "order-service OK ! Nombre de commandes en base : " + count;
    }

    @GetMapping("/customer/{id}")
    public CustomerDto testCustomer(@PathVariable Long id) {
        return customerRestClient.getCustomerById(id);
    }

    @GetMapping("/product/{id}")
    public ProductDto testProduct(@PathVariable Long id) {
        return productRestClient.getProductById(id);
    }
}