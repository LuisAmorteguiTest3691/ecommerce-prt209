package com.thomasgreg.ecommerce.application.inventory.interfaces.services.inventory;

import com.thomasgreg.ecommerce.application.inventory.dtos.response.inventory.InventoryResponse;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;

public interface GetInventoryByProductService {

    ResponseBase<InventoryResponse> getByProduct(Integer productId);
}