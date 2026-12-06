package com.thomasgreg.ecommerce.domain.promotions.interfaces.repositories;

import com.thomasgreg.ecommerce.domain.common.repositories.BaseRepository;
import com.thomasgreg.ecommerce.domain.promotions.entities.DiscountType;

import java.util.List;
import java.util.Optional;

public interface DiscountTypeRepository extends BaseRepository<DiscountType, Short> {

    Optional<DiscountType> findByCode(String code);

    List<DiscountType> findAllActive();
}
