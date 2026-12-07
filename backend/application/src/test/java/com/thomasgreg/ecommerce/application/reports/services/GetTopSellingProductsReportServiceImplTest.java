package com.thomasgreg.ecommerce.application.reports.services;

import com.thomasgreg.ecommerce.application.reports.dtos.response.TopSellingProductResponse;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.reports.interfaces.repositories.ReportRepository;
import com.thomasgreg.ecommerce.domain.reports.models.TopSellingProduct;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetTopSellingProductsReportServiceImplTest {

    @Mock
    private ReportRepository reportRepository;

    @InjectMocks
    private GetTopSellingProductsReportServiceImpl service;

    @Test
    void generate_returnsTheTopFiveProducts() {
        when(reportRepository.findTopSellingProducts(5)).thenReturn(List.of(
                new TopSellingProduct(1, "SKU-1", "Mouse", 20, new BigDecimal("1000.00"))));

        ResponseBase<List<TopSellingProductResponse>> response = service.generate();

        assertThat(response.getResponse()).singleElement().satisfies(product -> {
            assertThat(product.name()).isEqualTo("Mouse");
            assertThat(product.totalQuantity()).isEqualTo(20);
        });
    }
}
