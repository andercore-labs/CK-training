package com.andercore.orders.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record OrderRequest(
    @NotBlank String customerId,
    @NotBlank String productId,
    @NotNull(message = "shipmentAddress is required") @Valid ShipmentAddress shipmentAddress
) {}
