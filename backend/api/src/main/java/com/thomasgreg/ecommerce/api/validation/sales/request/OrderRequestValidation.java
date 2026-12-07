package com.thomasgreg.ecommerce.api.validation.sales.request;

import am.ik.yavi.builder.ValidatorBuilder;
import com.thomasgreg.ecommerce.api.validation.common.AbstractValidator;
import com.thomasgreg.ecommerce.application.sales.dtos.request.order.OrderItemRequest;
import com.thomasgreg.ecommerce.application.sales.dtos.request.order.OrderRequest;
import org.springframework.stereotype.Component;

@Component
public class OrderRequestValidation extends AbstractValidator<OrderRequest> {

    public OrderRequestValidation() {
        super(OrderRequest.class, ValidatorBuilder.<OrderRequest>of()
                ._collection(OrderRequest::items, "items", rule -> rule
                        .notEmpty().message("Debes agregar al menos un producto al pedido.")
                        .lessThanOrEqual(50).message("El pedido puede tener máximo 50 productos."))
                .forEachIfPresent(OrderRequest::items, "items", item -> item
                        ._integer(OrderItemRequest::productId, "productId", rule -> rule
                                .notNull().message("El campo Producto es obligatorio.")
                                .greaterThan(0).message("El campo Producto no es válido."))
                        ._integer(OrderItemRequest::quantity, "quantity", rule -> rule
                                .notNull().message("El campo Cantidad es obligatorio.")
                                .greaterThan(0).message("La cantidad debe ser mayor a cero.")
                                .lessThanOrEqual(1000).message("La cantidad máxima por producto es 1000.")))
                .build());
    }
}
