package com.thomasgreg.ecommerce.domain.enums.inventory;

import java.util.Arrays;

public enum MovementType {

    IN((short) 1, (short) 1),
    OUT((short) 2, (short) -1),
    ADJUST((short) 3, (short) 0);

    private final short id;
    private final short sign;

    MovementType(short id, short sign) {
        this.id = id;
        this.sign = sign;
    }

    public short getId() {
        return id;
    }

    public short getSign() {
        return sign;
    }

    public static MovementType fromId(short id) {
        return Arrays.stream(values())
                .filter(m -> m.id == id)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("MovementType no válido: " + id));
    }
}
