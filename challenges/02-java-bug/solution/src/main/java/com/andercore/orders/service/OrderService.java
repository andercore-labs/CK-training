package com.andercore.orders.service;

import com.andercore.orders.model.Order;
import com.andercore.orders.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public Order processOrder(Order order) {
        if (order.getShipmentAddress() == null) {
            throw new IllegalArgumentException("shipmentAddress is required");
        }
        String city = order.getShipmentAddress().getCity();
        log.info("Processing order for city: {}", city);
        order.setStatus("PROCESSING");
        return orderRepository.save(order);
    }

    public Optional<Order> findById(Long id) {
        return orderRepository.findById(id);
    }
}
