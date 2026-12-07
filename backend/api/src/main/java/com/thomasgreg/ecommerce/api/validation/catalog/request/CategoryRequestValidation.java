package com.thomasgreg.ecommerce.api.validation.catalog.request;

import am.ik.yavi.builder.ValidatorBuilder;
import com.thomasgreg.ecommerce.api.validation.common.AbstractValidator;
import com.thomasgreg.ecommerce.application.catalog.dtos.request.category.CategoryRequest;
import org.springframework.stereotype.Component;

@Component
public class CategoryRequestValidation extends AbstractValidator<CategoryRequest> {

    public CategoryRequestValidation() {
        super(CategoryRequest.class, ValidatorBuilder.<CategoryRequest>of()
                ._string(CategoryRequest::code, "code", rule -> rule
                        .notBlank().message("El campo Código es obligatorio.")
                        .lessThanOrEqual(20).message("El campo Código debe tener máximo 20 caracteres."))
                ._string(CategoryRequest::name, "name", rule -> rule
                        .notBlank().message("El campo Nombre es obligatorio.")
                        .lessThanOrEqual(100).message("El campo Nombre debe tener máximo 100 caracteres."))
                ._string(CategoryRequest::description, "description", rule -> rule
                        .lessThanOrEqual(300).message("El campo Descripción debe tener máximo 300 caracteres."))
                .build());
    }
}