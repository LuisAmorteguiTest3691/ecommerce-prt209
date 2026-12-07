package com.thomasgreg.ecommerce.api.controllers.promotions.period;

import com.thomasgreg.ecommerce.application.promotions.dtos.response.period.DiscountPeriodResponse;
import com.thomasgreg.ecommerce.application.promotions.interfaces.services.period.ActivateDiscountPeriodService;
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
public class ActivateDiscountPeriodController {

    private final ActivateDiscountPeriodService activateDiscountPeriodService;

    public ActivateDiscountPeriodController(ActivateDiscountPeriodService activateDiscountPeriodService) {
        this.activateDiscountPeriodService = activateDiscountPeriodService;
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<ResponseBase<DiscountPeriodResponse>> activate(@PathVariable Integer id) {
        ResponseBase<DiscountPeriodResponse> response = activateDiscountPeriodService.activate(id);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}