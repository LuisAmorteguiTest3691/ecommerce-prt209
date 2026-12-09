package com.thomasgreg.ecommerce.application.promotions.services.discount;

import com.thomasgreg.ecommerce.application.promotions.interfaces.services.discount.DiscountCalculatorService;
import com.thomasgreg.ecommerce.application.promotions.interfaces.strategies.DiscountStrategy;
import com.thomasgreg.ecommerce.application.promotions.strategies.DiscountContext;
import com.thomasgreg.ecommerce.domain.master.entities.SystemParameter;
import com.thomasgreg.ecommerce.domain.master.interfaces.repositories.SystemParameterRepository;
import com.thomasgreg.ecommerce.domain.promotions.entities.DiscountPeriod;
import com.thomasgreg.ecommerce.domain.promotions.entities.DiscountType;
import com.thomasgreg.ecommerce.domain.promotions.interfaces.repositories.DiscountTypeRepository;
import com.thomasgreg.ecommerce.domain.sales.entities.Order;
import com.thomasgreg.ecommerce.domain.sales.interfaces.repositories.OrderRepository;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class DiscountCalculatorServiceImpl implements DiscountCalculatorService {

    private static final int DEFAULT_FREQUENT_CUSTOMER_MIN_ORDERS = 5;

    private final DiscountTypeRepository discountTypeRepository;
    private final OrderRepository orderRepository;
    private final SystemParameterRepository systemParameterRepository;
    private final Map<String, DiscountStrategy> strategies;

    public DiscountCalculatorServiceImpl(DiscountTypeRepository discountTypeRepository,
                                         OrderRepository orderRepository,
                                         SystemParameterRepository systemParameterRepository,
                                         List<DiscountStrategy> strategies) {
        this.discountTypeRepository = discountTypeRepository;
        this.orderRepository = orderRepository;
        this.systemParameterRepository = systemParameterRepository;
        this.strategies = strategies.stream()
                .collect(Collectors.toMap(DiscountStrategy::getCode, Function.identity()));
    }

    @Override
    public void applyDiscounts(Order order, DiscountPeriod activePeriod) {
        DiscountContext context = new DiscountContext(
                order,
                activePeriod,
                orderRepository.countPaidOrdersByCustomerId(order.getCustomerId()),
                frequentCustomerMinOrders());

        discountTypeRepository.findAllActive().stream()
                .filter(discountType -> !discountType.isRequiresActivePeriod() || context.hasActivePeriod())
                .filter(discountType -> isApplicable(discountType, context))
                .forEach(discountType -> order.applyDiscount(discountType.getId(), discountType.getPercentage()));
    }

    private boolean isApplicable(DiscountType discountType, DiscountContext context) {
        DiscountStrategy strategy = strategies.get(discountType.getCode());
        return strategy != null && strategy.isApplicable(context);
    }

    private int frequentCustomerMinOrders() {
        return systemParameterRepository.findByKey(SystemParameter.FREQUENT_CUSTOMER_MIN_ORDERS)
                .filter(SystemParameter::isActive)
                .map(SystemParameter::asInt)
                .orElse(DEFAULT_FREQUENT_CUSTOMER_MIN_ORDERS);
    }
}
