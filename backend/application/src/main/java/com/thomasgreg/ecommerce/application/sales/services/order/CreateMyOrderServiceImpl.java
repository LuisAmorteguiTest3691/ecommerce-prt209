package com.thomasgreg.ecommerce.application.sales.services.order;

import com.thomasgreg.ecommerce.application.helpers.OrderNumberHelper;
import com.thomasgreg.ecommerce.application.promotions.interfaces.services.discount.DiscountCalculatorService;
import com.thomasgreg.ecommerce.application.sales.dtos.request.order.OrderItemRequest;
import com.thomasgreg.ecommerce.application.sales.dtos.request.order.OrderRequest;
import com.thomasgreg.ecommerce.application.sales.dtos.response.order.OrderResponse;
import com.thomasgreg.ecommerce.application.sales.interfaces.services.order.CreateMyOrderService;
import com.thomasgreg.ecommerce.application.sales.mappers.OrderResponseMapper;
import com.thomasgreg.ecommerce.domain.audit.entities.AuditAction;
import com.thomasgreg.ecommerce.domain.audit.interfaces.services.AuditService;
import com.thomasgreg.ecommerce.domain.catalog.entities.Product;
import com.thomasgreg.ecommerce.domain.catalog.interfaces.repositories.ProductRepository;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.inventory.entities.Inventory;
import com.thomasgreg.ecommerce.domain.inventory.interfaces.repositories.InventoryRepository;
import com.thomasgreg.ecommerce.domain.promotions.entities.DiscountPeriod;
import com.thomasgreg.ecommerce.domain.promotions.interfaces.repositories.DiscountPeriodRepository;
import com.thomasgreg.ecommerce.domain.sales.entities.Customer;
import com.thomasgreg.ecommerce.domain.sales.entities.Order;
import com.thomasgreg.ecommerce.domain.sales.interfaces.repositories.CustomerRepository;
import com.thomasgreg.ecommerce.domain.sales.interfaces.repositories.OrderRepository;
import com.thomasgreg.ecommerce.domain.security.interfaces.services.CurrentUserService;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.Optional;

public class CreateMyOrderServiceImpl implements CreateMyOrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;
    private final DiscountPeriodRepository discountPeriodRepository;
    private final DiscountCalculatorService discountCalculatorService;
    private final CurrentUserService currentUserService;
    private final OrderResponseMapper orderResponseMapper;
    private final AuditService auditService;

    public CreateMyOrderServiceImpl(OrderRepository orderRepository,
                                    CustomerRepository customerRepository,
                                    ProductRepository productRepository,
                                    InventoryRepository inventoryRepository,
                                    DiscountPeriodRepository discountPeriodRepository,
                                    DiscountCalculatorService discountCalculatorService,
                                    CurrentUserService currentUserService,
                                    OrderResponseMapper orderResponseMapper,
                                    AuditService auditService) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.inventoryRepository = inventoryRepository;
        this.discountPeriodRepository = discountPeriodRepository;
        this.discountCalculatorService = discountCalculatorService;
        this.currentUserService = currentUserService;
        this.orderResponseMapper = orderResponseMapper;
        this.auditService = auditService;
    }

    @Override
    public ResponseBase<OrderResponse> create(OrderRequest request) {
        Integer userId = currentUserService.getUserId();
        if (userId == null) {
            return ResponseBase.fail("No fue posible identificar al usuario", 401);
        }

        Optional<Customer> customer = customerRepository.findByUserId(userId);
        if (customer.isEmpty()) {
            return ResponseBase.fail("Debes registrar tus datos de cliente antes de crear un pedido", 400);
        }
        if (!customer.get().isActive()) {
            return ResponseBase.fail("Tu perfil de cliente está inactivo", 400);
        }

        long distinctProducts = request.items().stream().map(OrderItemRequest::productId).distinct().count();
        if (distinctProducts != request.items().size()) {
            return ResponseBase.fail("No puedes repetir un producto en el pedido", 400);
        }

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        Order order = new Order();
        order.setCustomerId(customer.get().getId());
        order.setOrderNumber(OrderNumberHelper.generate(now));
        order.setOrderDate(now);
        order.setRandomOrder(Boolean.TRUE.equals(request.randomOrder()));

        for (OrderItemRequest item : request.items()) {
            Optional<Product> product = productRepository.getById(item.productId());
            if (product.isEmpty() || !product.get().isActive()) {
                return ResponseBase.fail("El producto con id " + item.productId() + " no existe o no está disponible", 400);
            }

            int available = inventoryRepository.findByProductId(item.productId())
                    .map(Inventory::getQuantity)
                    .orElse(0);
            if (available < item.quantity()) {
                return ResponseBase.fail("Stock insuficiente para el producto " + product.get().getName()
                        + ". Disponible: " + available, 400);
            }

            order.addItem(product.get().getId(), item.quantity(), product.get().getPrice());
        }

        DiscountPeriod activePeriod = discountPeriodRepository.findActiveAt(now).orElse(null);
        order.setDiscountPeriod(activePeriod);
        discountCalculatorService.applyDiscounts(order, activePeriod);

        Order saved = orderRepository.add(order);

        auditService.register(AuditAction.INSERT, "Order", saved.getId(), Map.of(
                "orderNumber", saved.getOrderNumber(),
                "subtotal", saved.getSubtotal(),
                "discountTotal", saved.getDiscountTotal(),
                "total", saved.getTotal()));

        return new ResponseBase<>("Pedido creado exitosamente", 201, orderResponseMapper.toResponse(saved), true);
    }
}
