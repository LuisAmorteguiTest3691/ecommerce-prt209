package com.thomasgreg.ecommerce.application.reports.interfaces.services;

import com.thomasgreg.ecommerce.application.reports.dtos.response.ActiveProductResponse;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;

import java.util.List;

public interface GetActiveProductsReportService {

    ResponseBase<List<ActiveProductResponse>> generate();
}
