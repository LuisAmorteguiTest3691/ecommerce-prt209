package com.thomasgreg.ecommerce.domain.common.repositories;

import java.util.function.Supplier;

public interface UnitOfWork {

    <R> R executeInTransaction(Supplier<R> action);

    void executeInTransaction(Runnable action);

}