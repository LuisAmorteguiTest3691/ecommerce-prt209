package com.thomasgreg.ecommerce.api.validation.catalog.request;

import am.ik.yavi.builder.ValidatorBuilder;
import com.thomasgreg.ecommerce.api.validation.common.AbstractValidator;
import com.thomasgreg.ecommerce.application.catalog.dtos.request.product.ProductRequest;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ProductRequestValidation extends AbstractValidator<ProductRequest> {

    public ProductRequestValidation() {
        super(ProductRequest.class, ValidatorBuilder.<ProductRequest>of()
                ._string(ProductRequest::sku, "sku", rule -> rule
                        .notBlank().message("El campo SKU es obligatorio.")
                        .lessThanOrEqual(30).message("El campo SKU debe tener máximo 30 caracteres."))
                ._integer(ProductRequest::categoryId, "categoryId", rule -> rule
                        .notNull().message("El campo Categoría es obligatorio.")
                        .greaterThan(0).message("El campo Categoría no es válido."))
                ._string(ProductRequest::name, "name", rule -> rule
                        .notBlank().message("El campo Nombre es obligatorio.")
                        .lessThanOrEqual(150).message("El campo Nombre debe tener máximo 150 caracteres."))
                ._string(ProductRequest::description, "description", rule -> rule
                        .lessThanOrEqual(500).message("El campo Descripción debe tener máximo 500 caracteres."))
                ._bigDecimal(ProductRequest::price, "price", rule -> rule
                        .notNull().message("El campo Precio es obligatorio.")
                        .greaterThanOrEqual(BigDecimal.ZERO).message("El campo Precio no puede ser negativo."))
                .build());
    }
}