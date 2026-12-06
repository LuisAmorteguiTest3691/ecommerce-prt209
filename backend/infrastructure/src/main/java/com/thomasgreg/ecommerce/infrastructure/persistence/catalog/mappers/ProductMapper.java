package com.thomasgreg.ecommerce.infrastructure.persistence.catalog.mappers;

import com.thomasgreg.ecommerce.domain.catalog.entities.Product;
import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.entities.CategoryJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.entities.ProductJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.interfaces.mappers.EntityMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.mappers.AuditableMapper;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper implements EntityMapper<Product, ProductJpaEntity> {

    private final EntityManager entityManager;

    public ProductMapper(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public Product toDomain(ProductJpaEntity entity) {
        Product product = new Product();
        product.setId(entity.getId());
        product.setSku(entity.getSku());
        product.setCategoryId(entity.getCategory().getId());
        product.setName(entity.getName());
        product.setDescription(entity.getDescription());
        product.changePrice(entity.getPrice());
        if (!entity.isActive()) {
            product.deactivate();
        }
        AuditableMapper.copyAudit(entity, product);
        return product;
    }

    @Override
    public ProductJpaEntity toEntity(Product domain) {
        ProductJpaEntity entity = new ProductJpaEntity();
        updateEntity(domain, entity);
        return entity;
    }

    @Override
    public void updateEntity(Product domain, ProductJpaEntity entity) {
        entity.setSku(domain.getSku());
        entity.setCategory(entityManager.getReference(CategoryJpaEntity.class, domain.getCategoryId()));
        entity.setName(domain.getName());
        entity.setDescription(domain.getDescription());
        entity.setPrice(domain.getPrice());
        entity.setActive(domain.isActive());
    }
}
