package com.thomasgreg.ecommerce.api.controllers.promotions.period;

import com.thomasgreg.ecommerce.application.promotions.dtos.request.period.DiscountPeriodRequest;
import com.thomasgreg.ecommerce.application.promotions.dtos.response.period.DiscountPeriodResponse;
import com.thomasgreg.ecommerce.application.promotions.interfaces.services.period.UpdateDiscountPeriodService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/promotions/discount-periods")
@Tag(name = "Periodos de descuento")
public class UpdateDiscountPeriodController {

    private final UpdateDiscountPeriodService updateDiscountPeriodService;

    public UpdateDiscountPeriodController(UpdateDiscountPeriodService updateDiscountPeriodService) {
        this.updateDiscountPeriodService = updateDiscountPeriodService;
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseBase<DiscountPeriodResponse>> update(@PathVariable Integer id,
                                                                       @RequestBody DiscountPeriodRequest request) {
        ResponseBase<DiscountPeriodResponse> response = updateDiscountPeriodService.update(id, request);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}