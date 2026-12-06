package com.thomasgreg.ecommerce.infrastructure.persistence.promotions.mappers;

import com.thomasgreg.ecommerce.domain.promotions.entities.DiscountPeriod;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.interfaces.mappers.EntityMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.mappers.AuditableMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.promotions.entities.DiscountPeriodJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class DiscountPeriodMapper implements EntityMapper<DiscountPeriod, DiscountPeriodJpaEntity> {

    @Override
    public DiscountPeriod toDomain(DiscountPeriodJpaEntity entity) {
        DiscountPeriod period = new DiscountPeriod();
        period.setId(entity.getId());
        period.setName(entity.getName());
        period.changeRange(entity.getStartAt(), entity.getEndAt());
        if (!entity.isActive()) {
            period.deactivate();
        }
        AuditableMapper.copyAudit(entity, period);
        return period;
    }

    @Override
    public DiscountPeriodJpaEntity toEntity(DiscountPeriod domain) {
        DiscountPeriodJpaEntity entity = new DiscountPeriodJpaEntity();
        updateEntity(domain, entity);
        return entity;
    }

    @Override
    public void updateEntity(DiscountPeriod domain, DiscountPeriodJpaEntity entity) {
        entity.setName(domain.getName());
        entity.setStartAt(domain.getStartAt());
        entity.setEndAt(domain.getEndAt());
        entity.setActive(domain.isActive());
    }
}
