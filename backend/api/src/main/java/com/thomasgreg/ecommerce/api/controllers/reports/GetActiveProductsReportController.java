package com.thomasgreg.ecommerce.api.controllers.reports;

import com.thomasgreg.ecommerce.application.reports.dtos.response.ActiveProductResponse;
import com.thomasgreg.ecommerce.application.reports.interfaces.services.GetActiveProductsReportService;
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
public class GetActiveProductsReportController {

    private final GetActiveProductsReportService getActiveProductsReportService;

    public GetActiveProductsReportController(GetActiveProductsReportService getActiveProductsReportService) {
        this.getActiveProductsReportService = getActiveProductsReportService;
    }

    @GetMapping("/active-products")
    public ResponseEntity<ResponseBase<List<ActiveProductResponse>>> generate() {
        ResponseBase<List<ActiveProductResponse>> response = getActiveProductsReportService.generate();
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}
