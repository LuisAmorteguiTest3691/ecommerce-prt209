package com.thomasgreg.ecommerce.domain.common.repositories;

import java.util.List;
import java.util.Optional;

public interface BaseRepository<T, ID> {

    Optional<T> getById(ID id);

    List<T> getAll();

    T add(T entity);

    List<T> addRange(List<T> entities);

    T update(T entity);

    void delete(T entity);


}