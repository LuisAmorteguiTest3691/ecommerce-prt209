package com.thomasgreg.ecommerce.application.promotions.services.discount;

import com.thomasgreg.ecommerce.application.promotions.strategies.FrequentCustomerDiscountStrategy;
import com.thomasgreg.ecommerce.application.promotions.strategies.RandomOrderDiscountStrategy;
import com.thomasgreg.ecommerce.application.promotions.strategies.TimeRangeDiscountStrategy;
import com.thomasgreg.ecommerce.domain.master.entities.SystemParameter;
import com.thomasgreg.ecommerce.domain.master.interfaces.repositories.SystemParameterRepository;
import com.thomasgreg.ecommerce.domain.promotions.entities.DiscountPeriod;
import com.thomasgreg.ecommerce.domain.promotions.entities.DiscountType;
import com.thomasgreg.ecommerce.domain.promotions.interfaces.repositories.DiscountTypeRepository;
import com.thomasgreg.ecommerce.domain.sales.entities.Order;
import com.thomasgreg.ecommerce.domain.sales.entities.OrderDiscount;
import com.thomasgreg.ecommerce.domain.sales.interfaces.repositories.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DiscountCalculatorServiceImplTest {

    private static final short TIME_RANGE_ID = 1;
    private static final short RANDOM_ORDER_ID = 2;
    private static final short FREQUENT_CUSTOMER_ID = 3;
    private static final int CUSTOMER_ID = 10;

    @Mock
    private DiscountTypeRepository discountTypeRepository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private SystemParameterRepository systemParameterRepository;

    private DiscountCalculatorServiceImpl calculator;

    @BeforeEach
    void setUp() {
        calculator = new DiscountCalculatorServiceImpl(discountTypeRepository, orderRepository,
                systemParameterRepository, List.of(
                        new TimeRangeDiscountStrategy(),
                        new RandomOrderDiscountStrategy(),
                        new FrequentCustomerDiscountStrategy()));
    }

    @Test
    void applyDiscounts_withActivePeriodRandomOrderAndFrequentCustomer_appliesAllDiscounts() {
        givenDiscountTypes(defaultDiscountTypes());
        givenPaidOrders(5);
        givenMinOrdersParameter("5");
        Order order = order(true);

        calculator.applyDiscounts(order, new DiscountPeriod());

        assertThat(appliedTypeIds(order)).containsExactlyInAnyOrder(TIME_RANGE_ID, RANDOM_ORDER_ID, FREQUENT_CUSTOMER_ID);
        assertThat(order.getSubtotal()).isEqualByComparingTo("200.00");
        assertThat(order.getDiscountTotal()).isEqualByComparingTo("130.00");
        assertThat(order.getTotal()).isEqualByComparingTo("70.00");
    }

    @Test
    void applyDiscounts_withoutActivePeriod_appliesOnlyFrequentCustomerDiscount() {
        givenDiscountTypes(defaultDiscountTypes());
        givenPaidOrders(5);
        givenMinOrdersParameter("5");
        Order order = order(true);

        calculator.applyDiscounts(order, null);

        assertThat(appliedTypeIds(order)).containsExactly(FREQUENT_CUSTOMER_ID);
        assertThat(order.getTotal()).isEqualByComparingTo("190.00");
    }

    @Test
    void applyDiscounts_withActivePeriodNotRandomAndNotFrequent_appliesOnlyTimeRangeDiscount() {
        givenDiscountTypes(defaultDiscountTypes());
        givenPaidOrders(4);
        givenMinOrdersParameter("5");
        Order order = order(false);

        calculator.applyDiscounts(order, new DiscountPeriod());

        assertThat(appliedTypeIds(order)).containsExactly(TIME_RANGE_ID);
        assertThat(order.getTotal()).isEqualByComparingTo("180.00");
    }

    @Test
    void applyDiscounts_whenTypeRequiresActivePeriodAndThereIsNone_skipsIt() {
        givenDiscountTypes(List.of(
                discountType(FREQUENT_CUSTOMER_ID, DiscountType.FREQUENT_CUSTOMER, "5", true)));
        givenPaidOrders(10);
        givenMinOrdersParameter("5");
        Order order = order(false);

        calculator.applyDiscounts(order, null);

        assertThat(order.getDiscounts()).isEmpty();
        assertThat(order.getTotal()).isEqualByComparingTo("200.00");
    }

    @Test
    void applyDiscounts_whenTypeHasNoStrategy_ignoresIt() {
        givenDiscountTypes(List.of(discountType((short) 9, "UNKNOWN", "20", false)));
        givenPaidOrders(0);
        givenMinOrdersParameter("5");
        Order order = order(false);

        calculator.applyDiscounts(order, new DiscountPeriod());

        assertThat(order.getDiscounts()).isEmpty();
    }

    @Test
    void applyDiscounts_whenMinOrdersParameterIsMissing_usesDefaultOfFive() {
        givenDiscountTypes(defaultDiscountTypes());
        givenPaidOrders(5);
        when(systemParameterRepository.findByKey(SystemParameter.FREQUENT_CUSTOMER_MIN_ORDERS))
                .thenReturn(Optional.empty());
        Order order = order(false);

        calculator.applyDiscounts(order, null);

        assertThat(appliedTypeIds(order)).containsExactly(FREQUENT_CUSTOMER_ID);
    }

    @Test
    void applyDiscounts_usesMinOrdersFromParameter() {
        givenDiscountTypes(defaultDiscountTypes());
        givenPaidOrders(3);
        givenMinOrdersParameter("3");
        Order order = order(false);

        calculator.applyDiscounts(order, null);

        assertThat(appliedTypeIds(order)).containsExactly(FREQUENT_CUSTOMER_ID);
    }

    private void givenDiscountTypes(List<DiscountType> discountTypes) {
        when(discountTypeRepository.findAllActive()).thenReturn(discountTypes);
    }

    private void givenPaidOrders(long paidOrders) {
        when(orderRepository.countPaidOrdersByCustomerId(CUSTOMER_ID)).thenReturn(paidOrders);
    }

    private void givenMinOrdersParameter(String value) {
        SystemParameter parameter = new SystemParameter();
        parameter.setParamKey(SystemParameter.FREQUENT_CUSTOMER_MIN_ORDERS);
        parameter.changeValue(value);
        when(systemParameterRepository.findByKey(SystemParameter.FREQUENT_CUSTOMER_MIN_ORDERS))
                .thenReturn(Optional.of(parameter));
    }

    private List<DiscountType> defaultDiscountTypes() {
        return List.of(
                discountType(TIME_RANGE_ID, DiscountType.TIME_RANGE, "10", true),
                discountType(RANDOM_ORDER_ID, DiscountType.RANDOM_ORDER, "50", true),
                discountType(FREQUENT_CUSTOMER_ID, DiscountType.FREQUENT_CUSTOMER, "5", false));
    }

    private DiscountType discountType(short id, String code, String percentage, boolean requiresActivePeriod) {
        DiscountType discountType = new DiscountType();
        discountType.setId(id);
        discountType.setCode(code);
        discountType.changePercentage(new BigDecimal(percentage));
        discountType.setRequiresActivePeriod(requiresActivePeriod);
        return discountType;
    }

    private Order order(boolean randomOrder) {
        Order order = new Order();
        order.setCustomerId(CUSTOMER_ID);
        order.setRandomOrder(randomOrder);
        order.addItem(1, 2, new BigDecimal("100.00"));
        return order;
    }

    private List<Short> appliedTypeIds(Order order) {
        return order.getDiscounts().stream()
                .map(OrderDiscount::getDiscountTypeId)
                .toList();
    }
}
