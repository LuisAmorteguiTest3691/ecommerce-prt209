package com.thomasgreg.ecommerce.application.reports.services;

import com.thomasgreg.ecommerce.application.reports.dtos.response.FrequentCustomerResponse;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.reports.interfaces.repositories.ReportRepository;
import com.thomasgreg.ecommerce.domain.reports.models.FrequentCustomer;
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
class GetFrequentCustomersReportServiceImplTest {

    @Mock
    private ReportRepository reportRepository;

    @InjectMocks
    private GetFrequentCustomersReportServiceImpl service;

    @Test
    void generate_returnsTheTopFiveCustomers() {
        when(reportRepository.findTopFrequentCustomers(5)).thenReturn(List.of(
                new FrequentCustomer(10, "Ana Pérez", "123456", 7, new BigDecimal("850.00"))));

        ResponseBase<List<FrequentCustomerResponse>> response = service.generate();

        assertThat(response.getResponse()).singleElement().satisfies(customer -> {
            assertThat(customer.fullName()).isEqualTo("Ana Pérez");
            assertThat(customer.totalOrders()).isEqualTo(7);
        });
    }
}
