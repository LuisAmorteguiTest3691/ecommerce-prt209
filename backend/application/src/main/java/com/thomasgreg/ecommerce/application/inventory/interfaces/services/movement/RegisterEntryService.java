package com.thomasgreg.ecommerce.application.inventory.interfaces.services.movement;

import com.thomasgreg.ecommerce.application.inventory.dtos.request.movement.InventoryMovementRequest;
import com.thomasgreg.ecommerce.application.inventory.dtos.response.inventory.InventoryResponse;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;

public interface RegisterEntryService {

    ResponseBase<InventoryResponse> register(InventoryMovementRequest request);
}