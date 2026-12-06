package com.thomasgreg.ecommerce.infrastructure.persistence.common.interfaces.mappers;

public interface EntityMapper<D, E> {

    D toDomain(E entity);

    E toEntity(D domain);

    void updateEntity(D domain, E entity);
}
