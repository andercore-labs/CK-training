package com.andercore.orders.service;

import com.andercore.orders.model.Order;
import com.andercore.orders.model.ShipmentAddress;
import com.andercore.orders.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderService orderService;

    @Test
    void processOrder_withValidAddress_setsStatusToProcessing() {
        Order order = new Order();
        order.setCustomerId(42L);
        order.setTotalAmount(BigDecimal.valueOf(99.99));

        ShipmentAddress address = new ShipmentAddress();
        address.setCity("Berlin");
        address.setStreet("Unter den Linden 1");
        address.setPostalCode("10117");
        address.setCountry("DE");
        order.setShipmentAddress(address);

        when(orderRepository.save(any(Order.class))).thenReturn(order);

        Order result = orderService.processOrder(order);

        assertThat(result.getStatus()).isEqualTo("PROCESSING");
    }

    // TODO (CKT-3): Add a test that verifies processOrder() throws a meaningful
    // exception (not NPE) when shipmentAddress is null. The fix should cause this
    // test to pass:
    //
    // @Test
    // void processOrder_withNullAddress_throwsIllegalArgumentException() {
    //     Order order = new Order();
    //     order.setCustomerId(1L);
    //     order.setShipmentAddress(null);
    //
    //     assertThatThrownBy(() -> orderService.processOrder(order))
    //         .isInstanceOf(IllegalArgumentException.class)
    //         .hasMessageContaining("shipmentAddress is required");
    // }
}
