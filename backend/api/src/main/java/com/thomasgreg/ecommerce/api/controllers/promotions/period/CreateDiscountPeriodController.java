package com.thomasgreg.ecommerce.api.controllers.promotions.period;

import com.thomasgreg.ecommerce.application.promotions.dtos.request.period.DiscountPeriodRequest;
import com.thomasgreg.ecommerce.application.promotions.dtos.response.period.DiscountPeriodResponse;
import com.thomasgreg.ecommerce.application.promotions.interfaces.services.period.CreateDiscountPeriodService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/promotions/discount-periods")
@Tag(name = "Periodos de descuento")
public class CreateDiscountPeriodController {

    private final CreateDiscountPeriodService createDiscountPeriodService;

    public CreateDiscountPeriodController(CreateDiscountPeriodService createDiscountPeriodService) {
        this.createDiscountPeriodService = createDiscountPeriodService;
    }

    @PostMapping
    public ResponseEntity<ResponseBase<DiscountPeriodResponse>> create(@RequestBody DiscountPeriodRequest request) {
        ResponseBase<DiscountPeriodResponse> response = createDiscountPeriodService.create(request);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}