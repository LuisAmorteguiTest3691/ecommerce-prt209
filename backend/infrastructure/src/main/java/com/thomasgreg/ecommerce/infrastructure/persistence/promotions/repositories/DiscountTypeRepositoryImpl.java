package com.thomasgreg.ecommerce.infrastructure.persistence.promotions.repositories;

import com.thomasgreg.ecommerce.domain.promotions.entities.DiscountType;
import com.thomasgreg.ecommerce.domain.promotions.interfaces.repositories.DiscountTypeRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.repositories.BaseRepositoryImpl;
import com.thomasgreg.ecommerce.infrastructure.persistence.promotions.entities.DiscountTypeJpaEntity;
import com.thomasgreg.ecommerce.infrastructure.persistence.promotions.interfaces.repositories.DiscountTypeJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.promotions.mappers.DiscountTypeMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DiscountTypeRepositoryImpl extends BaseRepositoryImpl<DiscountType, DiscountTypeJpaEntity, Short>
        implements DiscountTypeRepository {

    private final DiscountTypeJpaRepository discountTypeJpaRepository;

    public DiscountTypeRepositoryImpl(DiscountTypeJpaRepository discountTypeJpaRepository, DiscountTypeMapper mapper) {
        super(discountTypeJpaRepository, mapper);
        this.discountTypeJpaRepository = discountTypeJpaRepository;
    }

    @Override
    public Optional<DiscountType> findByCode(String code) {
        return discountTypeJpaRepository.findByCode(code).map(mapper::toDomain);
    }

    @Override
    public List<DiscountType> findAllActive() {
        return toDomainList(discountTypeJpaRepository.findByActiveTrue());
    }
}
