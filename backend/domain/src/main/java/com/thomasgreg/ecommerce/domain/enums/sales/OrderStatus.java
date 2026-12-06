package com.thomasgreg.ecommerce.domain.enums.sales;
import java.util.Arrays;

public enum OrderStatus {

    PENDING((short) 1),
    PAID((short) 2),
    CANCELLED((short) 3);

    private final short id;

    OrderStatus(short id) {
        this.id = id;
    }

    public short getId() {
        return id;
    }

    public static OrderStatus fromId(short id) {
        return Arrays.stream(values())
                .filter(s -> s.id == id)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("OrderStatus no válido: " + id));
    }
}