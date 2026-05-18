package com.andercore.orders.service;

import com.andercore.orders.exception.OrderValidationException;
import com.andercore.orders.model.OrderRequest;
import com.andercore.orders.model.ShipmentAddress;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderServiceTest {

    private final OrderService orderService = new OrderService();

    @Test
    void processOrder_returnsResponse_whenShipmentAddressPresent() {
        var address = new ShipmentAddress("123 Main St", "Berlin", "10115", "DE");
        var request = new OrderRequest("customer-1", "product-1", address);

        var response = orderService.processOrder(request);

        assertThat(response.customerId()).isEqualTo("customer-1");
        assertThat(response.productId()).isEqualTo("product-1");
        assertThat(response.shipmentAddress()).isEqualTo(address);
        assertThat(response.status()).isEqualTo("PENDING");
        assertThat(response.orderId()).isNotBlank();
    }

    @Test
    void processOrder_throwsOnNullShipmentAddress() {
        var request = new OrderRequest("customer-1", "product-1", null);

        assertThatThrownBy(() -> orderService.processOrder(request))
            .isInstanceOf(OrderValidationException.class)
            .hasMessage("shipmentAddress is required");
    }
}
