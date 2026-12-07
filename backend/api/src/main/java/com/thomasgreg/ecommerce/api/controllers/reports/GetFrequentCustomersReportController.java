package com.thomasgreg.ecommerce.api.controllers.reports;

import com.thomasgreg.ecommerce.application.reports.dtos.response.FrequentCustomerResponse;
import com.thomasgreg.ecommerce.application.reports.interfaces.services.GetFrequentCustomersReportService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@Tag(name = "Reportes")
public class GetFrequentCustomersReportController {

    private final GetFrequentCustomersReportService getFrequentCustomersReportService;

    public GetFrequentCustomersReportController(GetFrequentCustomersReportService getFrequentCustomersReportService) {
        this.getFrequentCustomersReportService = getFrequentCustomersReportService;
    }

    @GetMapping("/frequent-customers")
    public ResponseEntity<ResponseBase<List<FrequentCustomerResponse>>> generate() {
        ResponseBase<List<FrequentCustomerResponse>> response = getFrequentCustomersReportService.generate();
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}
