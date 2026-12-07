package com.thomasgreg.ecommerce.application.promotions.interfaces.services.period;

import com.thomasgreg.ecommerce.application.promotions.dtos.request.period.DiscountPeriodRequest;
import com.thomasgreg.ecommerce.application.promotions.dtos.response.period.DiscountPeriodResponse;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;

public interface UpdateDiscountPeriodService {

    ResponseBase<DiscountPeriodResponse> update(Integer id, DiscountPeriodRequest request);
}