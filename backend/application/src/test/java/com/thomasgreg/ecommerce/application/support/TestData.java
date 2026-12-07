package com.thomasgreg.ecommerce.application.support;

import com.thomasgreg.ecommerce.domain.catalog.entities.Product;
import com.thomasgreg.ecommerce.domain.inventory.entities.Inventory;
import com.thomasgreg.ecommerce.domain.sales.entities.Customer;
import com.thomasgreg.ecommerce.domain.sales.entities.Order;
import com.thomasgreg.ecommerce.domain.security.entities.Role;

import java.math.BigDecimal;

public final class TestData {

    private TestData() {
    }

    public static Customer customer(Integer id, Integer userId) {
        Customer customer = new Customer();
        customer.setId(id);
        customer.setUserId(userId);
        return customer;
    }

    public static Product product(Integer id, String name, String price) {
        Product product = new Product();
        product.setId(id);
        product.setSku("SKU-" + id);
        product.setName(name);
        product.changePrice(new BigDecimal(price));
        return product;
    }

    public static Inventory inventory(Integer id, Integer productId, int quantity) {
        Inventory inventory = new Inventory();
        inventory.setId(id);
        inventory.setProductId(productId);
        if (quantity > 0) {
            inventory.increase(quantity);
        }
        return inventory;
    }

    public static Order order(Long id, Integer customerId, Integer productId, int quantity, String unitPrice) {
        Order order = new Order();
        order.setId(id);
        order.setCustomerId(customerId);
        order.setOrderNumber("PED" + id);
        order.addItem(productId, quantity, new BigDecimal(unitPrice));
        return order;
    }

    public static Role role(Integer id, String code) {
        Role role = new Role();
        role.setId(id);
        role.setCode(code);
        role.setName(code);
        return role;
    }
}
