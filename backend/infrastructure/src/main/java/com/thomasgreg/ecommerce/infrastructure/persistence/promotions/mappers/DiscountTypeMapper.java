package com.thomasgreg.ecommerce.infrastructure.persistence.promotions.mappers;

import com.thomasgreg.ecommerce.domain.promotions.entities.DiscountType;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.interfaces.mappers.EntityMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.mappers.AuditableMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.promotions.entities.DiscountTypeJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class DiscountTypeMapper implements EntityMapper<DiscountType, DiscountTypeJpaEntity> {

    @Override
    public DiscountType toDomain(DiscountTypeJpaEntity entity) {
        DiscountType discountType = new DiscountType();
        discountType.setId(entity.getId());
        discountType.setCode(entity.getCode());
        discountType.setName(entity.getName());
        discountType.changePercentage(entity.getPercentage());
        discountType.setRequiresActivePeriod(entity.isRequiresActivePeriod());
        if (!entity.isActive()) {
            discountType.deactivate();
        }
        AuditableMapper.copyAudit(entity, discountType);
        return discountType;
    }

    @Override
    public DiscountTypeJpaEntity toEntity(DiscountType domain) {
        DiscountTypeJpaEntity entity = new DiscountTypeJpaEntity();
        entity.setId(domain.getId());
        updateEntity(domain, entity);
        return entity;
    }

    @Override
    public void updateEntity(DiscountType domain, DiscountTypeJpaEntity entity) {
        entity.setCode(domain.getCode());
        entity.setName(domain.getName());
        entity.setPercentage(domain.getPercentage());
        entity.setRequiresActivePeriod(domain.isRequiresActivePeriod());
        entity.setActive(domain.isActive());
    }
}
