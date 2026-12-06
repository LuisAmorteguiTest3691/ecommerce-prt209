package com.thomasgreg.ecommerce.domain.enums.audit;
import java.util.Arrays;

public enum AuditAction {
    INSERT((short) 1),
    UPDATE((short) 2),
    DELETE((short) 3),
    LOGIN((short) 4);

    private final short id;

    AuditAction(short id) {
        this.id = id;
    }

    public short getId() {
        return id;
    }

    public static AuditAction fromId(short id) {
        return Arrays.stream(values())
                .filter(a -> a.id == id)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("AuditAction no válida: " + id));
    }
}
