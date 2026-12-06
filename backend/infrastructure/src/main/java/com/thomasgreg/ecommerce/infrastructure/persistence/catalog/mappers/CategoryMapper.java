package com.thomasgreg.ecommerce.infrastructure.persistence.catalog.mappers;

import com.thomasgreg.ecommerce.domain.catalog.entities.Category;
import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.entities.CategoryJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.interfaces.mappers.EntityMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.mappers.AuditableMapper;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper implements EntityMapper<Category, CategoryJpaEntity> {

    @Override
    public Category toDomain(CategoryJpaEntity entity) {
        Category category = new Category();
        category.setId(entity.getId());
        category.setCode(entity.getCode());
        category.setName(entity.getName());
        category.setDescription(entity.getDescription());
        if (!entity.isActive()) {
            category.deactivate();
        }
        AuditableMapper.copyAudit(entity, category);
        return category;
    }

    @Override
    public CategoryJpaEntity toEntity(Category domain) {
        CategoryJpaEntity entity = new CategoryJpaEntity();
        updateEntity(domain, entity);
        return entity;
    }

    @Override
    public void updateEntity(Category domain, CategoryJpaEntity entity) {
        entity.setCode(domain.getCode());
        entity.setName(domain.getName());
        entity.setDescription(domain.getDescription());
        entity.setActive(domain.isActive());
    }
}
