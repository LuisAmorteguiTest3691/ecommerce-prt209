package com.thomasgreg.ecommerce.api.controllers.promotions.period;

import com.thomasgreg.ecommerce.application.promotions.dtos.response.period.DiscountPeriodResponse;
import com.thomasgreg.ecommerce.application.promotions.interfaces.services.period.GetDiscountPeriodsService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/promotions/discount-periods")
@Tag(name = "Periodos de descuento")
public class GetDiscountPeriodsController {

    private final GetDiscountPeriodsService getDiscountPeriodsService;

    public GetDiscountPeriodsController(GetDiscountPeriodsService getDiscountPeriodsService) {
        this.getDiscountPeriodsService = getDiscountPeriodsService;
    }

    @GetMapping
    public ResponseEntity<ResponseBase<List<DiscountPeriodResponse>>> getAll() {
        ResponseBase<List<DiscountPeriodResponse>> response = getDiscountPeriodsService.getAll();
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}