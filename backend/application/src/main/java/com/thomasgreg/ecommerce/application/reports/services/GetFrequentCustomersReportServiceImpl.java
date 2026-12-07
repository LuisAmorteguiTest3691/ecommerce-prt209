package com.thomasgreg.ecommerce.application.reports.services;

import com.thomasgreg.ecommerce.application.reports.dtos.response.FrequentCustomerResponse;
import com.thomasgreg.ecommerce.application.reports.interfaces.services.GetFrequentCustomersReportService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.reports.interfaces.repositories.ReportRepository;

import java.util.List;

public class GetFrequentCustomersReportServiceImpl implements GetFrequentCustomersReportService {

    private static final int TOP = 5;

    private final ReportRepository reportRepository;

    public GetFrequentCustomersReportServiceImpl(ReportRepository reportRepository) {
        this.reportRepository = reportRepository;
    }

    @Override
    public ResponseBase<List<FrequentCustomerResponse>> generate() {
        return ResponseBase.ok(reportRepository.findTopFrequentCustomers(TOP).stream()
                .map(FrequentCustomerResponse::from)
                .toList());
    }
}
