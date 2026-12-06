package com.thomasgreg.ecommerce.infrastructure.persistence.common.repositories;

import com.thomasgreg.ecommerce.domain.common.repositories.UnitOfWork;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.function.Supplier;

@Component
public class UnitOfWorkImpl implements UnitOfWork {

    private final TransactionTemplate transactionTemplate;

    public UnitOfWorkImpl(PlatformTransactionManager transactionManager) {
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    @Override
    public <R> R executeInTransaction(Supplier<R> action) {
        return transactionTemplate.execute(status -> action.get());
    }

    @Override
    public void executeInTransaction(Runnable action) {
        transactionTemplate.executeWithoutResult(status -> action.run());
    }
}
