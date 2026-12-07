package com.thomasgreg.ecommerce.application.reports.interfaces.services;

import com.thomasgreg.ecommerce.application.reports.dtos.response.TopSellingProductResponse;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;

import java.util.List;

public interface GetTopSellingProductsReportService {

    ResponseBase<List<TopSellingProductResponse>> generate();
}
