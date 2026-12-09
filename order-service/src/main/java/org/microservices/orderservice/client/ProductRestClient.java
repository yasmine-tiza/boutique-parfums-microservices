package org.microservices.orderservice.client;

import org.microservices.orderservice.dto.ProductDto;
import org.microservices.orderservice.dto.StockRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "product-service", url = "${product.service.url}")
public interface ProductRestClient {

    @GetMapping("/products/{id}")
    ProductDto getProductById(@PathVariable("id") Long id);

    @PutMapping("/products/{id}/stock/decrementer")
    void decreaseStock(@PathVariable("id") Long id, @RequestBody StockRequest request);

    @PutMapping("/products/{id}/stock/incrementer")
    void increaseStock(@PathVariable("id") Long id, @RequestBody StockRequest request);
}