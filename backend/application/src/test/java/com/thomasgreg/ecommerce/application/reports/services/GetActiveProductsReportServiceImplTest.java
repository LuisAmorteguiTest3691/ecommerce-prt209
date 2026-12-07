package com.thomasgreg.ecommerce.application.reports.services;

import com.thomasgreg.ecommerce.application.reports.dtos.response.ActiveProductResponse;
import com.thomasgreg.ecommerce.domain.catalog.interfaces.repositories.ProductRepository;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.inventory.interfaces.repositories.InventoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static com.thomasgreg.ecommerce.application.support.TestData.inventory;
import static com.thomasgreg.ecommerce.application.support.TestData.product;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetActiveProductsReportServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private InventoryRepository inventoryRepository;

    @InjectMocks
    private GetActiveProductsReportServiceImpl service;

    @Test
    void generate_returnsActiveProductsWithTheirStock() {
        when(productRepository.findActive()).thenReturn(List.of(
                product(1, "Mouse", "50.00"),
                product(2, "Teclado", "120.00")));
        when(inventoryRepository.getAll()).thenReturn(List.of(inventory(1, 1, 7)));

        ResponseBase<List<ActiveProductResponse>> response = service.generate();

        assertThat(response.getResponse())
                .extracting(ActiveProductResponse::name, ActiveProductResponse::stock)
                .containsExactly(tuple("Mouse", 7), tuple("Teclado", 0));
    }
}
