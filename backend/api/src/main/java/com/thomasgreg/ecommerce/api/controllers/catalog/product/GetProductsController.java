package com.thomasgreg.ecommerce.api.controllers.catalog.product;

import com.thomasgreg.ecommerce.application.catalog.dtos.request.product.ProductSearchRequest;
import com.thomasgreg.ecommerce.application.catalog.dtos.response.product.ProductResponse;
import com.thomasgreg.ecommerce.application.catalog.interfaces.services.product.GetProductsService;
import com.thomasgreg.ecommerce.application.common.dtos.response.PagedResponse;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/catalog/products")
@Tag(name = "Productos")
public class GetProductsController {

    private final GetProductsService getProductsService;

    public GetProductsController(GetProductsService getProductsService) {
        this.getProductsService = getProductsService;
    }

    @GetMapping
    public ResponseEntity<ResponseBase<PagedResponse<ProductResponse>>> search(
            @ParameterObject @ModelAttribute ProductSearchRequest request) {
        ResponseBase<PagedResponse<ProductResponse>> response = getProductsService.search(request);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}