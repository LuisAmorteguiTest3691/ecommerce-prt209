package com.thomasgreg.ecommerce.api.controllers.promotions.period;

import com.thomasgreg.ecommerce.application.promotions.dtos.response.period.DiscountPeriodResponse;
import com.thomasgreg.ecommerce.application.promotions.interfaces.services.period.GetCurrentDiscountPeriodService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/promotions/discount-periods")
@Tag(name = "Periodos de descuento")
public class GetCurrentDiscountPeriodController {

    private final GetCurrentDiscountPeriodService getCurrentDiscountPeriodService;

    public GetCurrentDiscountPeriodController(GetCurrentDiscountPeriodService getCurrentDiscountPeriodService) {
        this.getCurrentDiscountPeriodService = getCurrentDiscountPeriodService;
    }

    @GetMapping("/current")
    public ResponseEntity<ResponseBase<DiscountPeriodResponse>> getCurrent() {
        ResponseBase<DiscountPeriodResponse> response = getCurrentDiscountPeriodService.getCurrent();
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}