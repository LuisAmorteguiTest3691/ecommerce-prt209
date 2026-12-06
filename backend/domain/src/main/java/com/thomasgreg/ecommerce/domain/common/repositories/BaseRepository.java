package com.thomasgreg.ecommerce.domain.common.repositories;

import java.util.List;
import java.util.Optional;

public interface BaseRepository<T, ID> {

    Optional<T> getById(ID id);

    List<T> getAll();

    T add(T entity);

    void addRange(List<T> entities);

    void update(T entity);

    void updateRange(List<T> entities);

    void delete(T entity);
}
