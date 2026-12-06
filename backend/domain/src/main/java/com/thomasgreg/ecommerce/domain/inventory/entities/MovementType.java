package com.thomasgreg.ecommerce.domain.inventory.entities;

import com.thomasgreg.ecommerce.domain.common.entities.EntityBase;

/**
 * Catálogo fijo INVENTORY.MovementTypes. Los ids son constantes conocidas por el código.
 */
public class MovementType extends EntityBase<Short> {

    public static final short IN = 1;
    public static final short OUT = 2;
    public static final short ADJUST = 3;

    private String code;
    private String name;
    private short sign;

    /**
     * Signo del movimiento según su id: IN suma (+1), OUT resta (-1), ADJUST no afecta (0).
     */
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
}
