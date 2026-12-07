package com.thomasgreg.ecommerce.application.reports.services;

import com.thomasgreg.ecommerce.application.reports.dtos.response.TopSellingProductResponse;
import com.thomasgreg.ecommerce.application.reports.interfaces.services.GetTopSellingProductsReportService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.reports.interfaces.repositories.ReportRepository;

import java.util.List;

public class GetTopSellingProductsReportServiceImpl implements GetTopSellingProductsReportService {

    private static final int TOP = 5;

    private final ReportRepository reportRepository;

    public GetTopSellingProductsReportServiceImpl(ReportRepository reportRepository) {
        this.reportRepository = reportRepository;
    }

    @Override
    public ResponseBase<List<TopSellingProductResponse>> generate() {
        return ResponseBase.ok(reportRepository.findTopSellingProducts(TOP).stream()
                .map(TopSellingProductResponse::from)
                .toList());
    }
}
