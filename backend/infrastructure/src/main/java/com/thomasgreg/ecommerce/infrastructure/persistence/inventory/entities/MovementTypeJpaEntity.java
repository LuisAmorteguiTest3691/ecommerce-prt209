package com.thomasgreg.ecommerce.infrastructure.persistence.inventory.entities;

import jakarta.persistence.*;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "MovementTypes", schema = "INVENTORY",
        uniqueConstraints = @UniqueConstraint(name = "UQ_MovementTypes_Code", columnNames = "Code"))
@Check(name = "CK_MovementTypes_Sign", constraints = "Sign IN (-1, 0, 1)")
public class MovementTypeJpaEntity {

    @Id
    @Column(name = "Id", columnDefinition = "tinyint")
    private Short id;

    @Column(name = "Code", length = 20, nullable = false)
    private String code;

    @Column(name = "Name", length = 100, nullable = false)
    private String name;

    @Column(name = "Sign", nullable = false)
    private short sign;

    public Short getId() {
        return id;
    }

    public void setId(Short id) {
        this.id = id;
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
