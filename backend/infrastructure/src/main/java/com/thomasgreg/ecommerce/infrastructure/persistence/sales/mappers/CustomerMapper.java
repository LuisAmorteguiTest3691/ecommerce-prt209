package com.thomasgreg.ecommerce.infrastructure.persistence.sales.mappers;

import com.thomasgreg.ecommerce.domain.sales.entities.Customer;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.interfaces.mappers.EntityMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.mappers.AuditableMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.master.entities.DocumentTypeJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.entities.CustomerJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.entities.UserJpaEntity;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper implements EntityMapper<Customer, CustomerJpaEntity> {

    private final EntityManager entityManager;

    public CustomerMapper(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public Customer toDomain(CustomerJpaEntity entity) {
        Customer customer = new Customer();
        customer.setId(entity.getId());
        customer.setUserId(entity.getUser().getId());
        customer.setDocumentTypeId(entity.getDocumentType().getId());
        customer.setDocumentNumber(entity.getDocumentNumber());
        customer.setFirstName(entity.getFirstName());
        customer.setLastName(entity.getLastName());
        customer.setPhone(entity.getPhone());
        customer.setAddress(entity.getAddress());
        if (!entity.isActive()) {
            customer.deactivate();
        }
        AuditableMapper.copyAudit(entity, customer);
        return customer;
    }

    @Override
    public CustomerJpaEntity toEntity(Customer domain) {
        CustomerJpaEntity entity = new CustomerJpaEntity();
        updateEntity(domain, entity);
        return entity;
    }

    @Override
    public void updateEntity(Customer domain, CustomerJpaEntity entity) {
        entity.setUser(entityManager.getReference(UserJpaEntity.class, domain.getUserId()));
        entity.setDocumentType(entityManager.getReference(DocumentTypeJpaEntity.class, domain.getDocumentTypeId()));
        entity.setDocumentNumber(domain.getDocumentNumber());
        entity.setFirstName(domain.getFirstName());
        entity.setLastName(domain.getLastName());
        entity.setPhone(domain.getPhone());
        entity.setAddress(domain.getAddress());
        entity.setActive(domain.isActive());
    }
}
