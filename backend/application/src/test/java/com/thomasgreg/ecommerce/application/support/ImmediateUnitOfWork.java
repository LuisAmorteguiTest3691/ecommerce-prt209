package com.thomasgreg.ecommerce.application.support;

import com.thomasgreg.ecommerce.domain.common.repositories.UnitOfWork;

import java.util.function.Supplier;

public class ImmediateUnitOfWork implements UnitOfWork {

    @Override
    public <R> R executeInTransaction(Supplier<R> action) {
        return action.get();
    }

    @Override
    public void executeInTransaction(Runnable action) {
        action.run();
    }
}
