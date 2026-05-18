package com.andercore.orders.model;

public record OrderResponse(
    String orderId,
    String customerId,
    String productId,
    ShipmentAddress shipmentAddress,
    String status
) {}
