package com.thomasgreg.ecommerce.application.catalog.interfaces.services.category;

import com.thomasgreg.ecommerce.application.catalog.dtos.response.category.CategoryResponse;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;

public interface DeactivateCategoryService {

    ResponseBase<CategoryResponse> deactivate(Integer id);
}