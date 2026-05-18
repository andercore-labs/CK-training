package com.andercore.orders.service;

import com.andercore.orders.exception.OrderValidationException;
import com.andercore.orders.model.OrderRequest;
import com.andercore.orders.model.OrderResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    public OrderResponse processOrder(OrderRequest request) {
        if (request.shipmentAddress() == null) {
            throw new OrderValidationException("shipmentAddress is required");
        }
        log.info("Processing order for customer {}", request.customerId());
        return new OrderResponse(
            UUID.randomUUID().toString(),
            request.customerId(),
            request.productId(),
            request.shipmentAddress(),
            "PENDING"
        );
    }
}
