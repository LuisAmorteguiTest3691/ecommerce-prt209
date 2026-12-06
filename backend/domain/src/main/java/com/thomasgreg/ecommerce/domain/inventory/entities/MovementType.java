package com.thomasgreg.ecommerce.domain.inventory.entities;

import com.thomasgreg.ecommerce.domain.common.entities.EntityBase;

import java.util.ArrayList;
import java.util.List;

public class MovementType extends EntityBase<Short> {

    public static final short IN = 1;
    public static final short OUT = 2;
    public static final short ADJUST = 3;

    private String code;
    private String name;
    private short sign;

    private List<InventoryMovement> inventoryMovements = new ArrayList<>();

    public static short signOf(short movementTypeId) {
        return switch (movementTypeId) {
            case IN -> 1;
            case OUT -> -1;
            default -> 0;
        };
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public short getSign() {
        return sign;
    }

    public void setSign(short sign) {
        this.sign = sign;
    }

    public List<InventoryMovement> getInventoryMovements() {
        return inventoryMovements;
    }

    public void setInventoryMovements(List<InventoryMovement> inventoryMovements) {
        this.inventoryMovements = inventoryMovements;
    }
}
