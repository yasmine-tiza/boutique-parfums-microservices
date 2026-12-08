package org.microservices.orderservice.client;

import org.microservices.orderservice.dto.ProductDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "product-service", url = "${product.service.url}")
public interface ProductRestClient {

    @GetMapping("/products/{id}")
    ProductDto getProductById(@PathVariable("id") Long id);

    @PutMapping("/products/{id}/decrease-stock")
    void decreaseStock(@PathVariable("id") Long id, @RequestParam("quantite") Integer quantite);

    @PutMapping("/products/{id}/increase-stock")
    void increaseStock(@PathVariable("id") Long id, @RequestParam("quantite") Integer quantite);
}