package com.andercore.orders.model;

import java.util.Objects;

public record ShipmentAddress(String street, String city, String postalCode, String country) {
    public ShipmentAddress {
        Objects.requireNonNull(street, "street must not be null");
        Objects.requireNonNull(city, "city must not be null");
        Objects.requireNonNull(postalCode, "postalCode must not be null");
        Objects.requireNonNull(country, "country must not be null");
    }
}
