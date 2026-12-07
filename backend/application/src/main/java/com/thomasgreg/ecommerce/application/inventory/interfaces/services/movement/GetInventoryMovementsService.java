package com.thomasgreg.ecommerce.application.inventory.interfaces.services.movement;

import com.thomasgreg.ecommerce.application.inventory.dtos.response.movement.InventoryMovementResponse;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;

import java.util.List;

public interface GetInventoryMovementsService {

    ResponseBase<List<InventoryMovementResponse>> getByProduct(Integer productId);
}