package com.thomasgreg.ecommerce.application.inventory.interfaces.services.inventory;

import com.thomasgreg.ecommerce.application.inventory.dtos.request.inventory.MinStockRequest;
import com.thomasgreg.ecommerce.application.inventory.dtos.response.inventory.InventoryResponse;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;

public interface UpdateMinStockService {

    ResponseBase<InventoryResponse> update(Integer productId, MinStockRequest request);
}