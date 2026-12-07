package com.thomasgreg.ecommerce.application.catalog.interfaces.services.category;

import com.thomasgreg.ecommerce.application.catalog.dtos.request.category.CategoryRequest;
import com.thomasgreg.ecommerce.application.catalog.dtos.response.category.CategoryResponse;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;

public interface UpdateCategoryService {

    ResponseBase<CategoryResponse> update(Integer id, CategoryRequest request);
}
