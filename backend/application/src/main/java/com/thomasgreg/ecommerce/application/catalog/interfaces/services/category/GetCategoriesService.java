package com.thomasgreg.ecommerce.application.catalog.interfaces.services.category;

import com.thomasgreg.ecommerce.application.catalog.dtos.response.category.CategoryResponse;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;

import java.util.List;

public interface GetCategoriesService {

    ResponseBase<List<CategoryResponse>> getAll();
}