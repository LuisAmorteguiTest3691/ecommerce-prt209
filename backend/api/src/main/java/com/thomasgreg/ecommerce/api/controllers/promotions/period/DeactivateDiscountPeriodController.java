package com.thomasgreg.ecommerce.api.controllers.promotions.period;

import com.thomasgreg.ecommerce.application.promotions.dtos.response.period.DiscountPeriodResponse;
import com.thomasgreg.ecommerce.application.promotions.interfaces.services.period.DeactivateDiscountPeriodService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/promotions/discount-periods")
@Tag(name = "Periodos de descuento")
public class DeactivateDiscountPeriodController {

    private final DeactivateDiscountPeriodService deactivateDiscountPeriodService;

    public DeactivateDiscountPeriodController(DeactivateDiscountPeriodService deactivateDiscountPeriodService) {
        this.deactivateDiscountPeriodService = deactivateDiscountPeriodService;
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<ResponseBase<DiscountPeriodResponse>> deactivate(@PathVariable Integer id) {
        ResponseBase<DiscountPeriodResponse> response = deactivateDiscountPeriodService.deactivate(id);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}