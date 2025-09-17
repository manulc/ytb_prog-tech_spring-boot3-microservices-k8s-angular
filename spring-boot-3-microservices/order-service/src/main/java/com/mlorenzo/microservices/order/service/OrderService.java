package com.mlorenzo.microservices.order.service;

import com.mlorenzo.microservices.order.dto.OrderRequest;

public interface OrderService {
    String placeOrder(OrderRequest orderRequest);
}
