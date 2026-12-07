package com.thomasgreg.ecommerce.application.reports.interfaces.services;

import com.thomasgreg.ecommerce.application.reports.dtos.response.FrequentCustomerResponse;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;

import java.util.List;

public interface GetFrequentCustomersReportService {

    ResponseBase<List<FrequentCustomerResponse>> generate();
}
