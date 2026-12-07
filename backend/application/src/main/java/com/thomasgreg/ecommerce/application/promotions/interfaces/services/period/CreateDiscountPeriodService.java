package com.thomasgreg.ecommerce.application.promotions.interfaces.services.period;

import com.thomasgreg.ecommerce.application.promotions.dtos.request.period.DiscountPeriodRequest;
import com.thomasgreg.ecommerce.application.promotions.dtos.response.period.DiscountPeriodResponse;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;

public interface CreateDiscountPeriodService {

    ResponseBase<DiscountPeriodResponse> create(DiscountPeriodRequest request);
}