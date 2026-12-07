package com.thomasgreg.ecommerce.api.controllers.reports;

import com.thomasgreg.ecommerce.application.reports.dtos.response.TopSellingProductResponse;
import com.thomasgreg.ecommerce.application.reports.interfaces.services.GetTopSellingProductsReportService;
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
public class GetTopSellingProductsReportController {

    private final GetTopSellingProductsReportService getTopSellingProductsReportService;

    public GetTopSellingProductsReportController(GetTopSellingProductsReportService getTopSellingProductsReportService) {
        this.getTopSellingProductsReportService = getTopSellingProductsReportService;
    }

    @GetMapping("/top-selling-products")
    public ResponseEntity<ResponseBase<List<TopSellingProductResponse>>> generate() {
        ResponseBase<List<TopSellingProductResponse>> response = getTopSellingProductsReportService.generate();
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}
