package org.microservices.orderservice.dto;

import java.util.List;

public class OrderRequest {
    private Long customerId;
    private List<OrderLineRequest> lignes;

    public OrderRequest() {
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public List<OrderLineRequest> getLignes() {
        return lignes;
    }

    public void setLignes(List<OrderLineRequest> lignes) {
        this.lignes = lignes;
    }
}