package com.thomasgreg.ecommerce.application.inventory.interfaces.services.movement;

import com.thomasgreg.ecommerce.application.inventory.dtos.request.movement.InventoryAdjustmentRequest;
import com.thomasgreg.ecommerce.application.inventory.dtos.response.inventory.InventoryResponse;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;

public interface AdjustInventoryService {

    ResponseBase<InventoryResponse> adjust(InventoryAdjustmentRequest request);
}