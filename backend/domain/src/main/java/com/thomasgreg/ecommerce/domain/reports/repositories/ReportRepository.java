package com.thomasgreg.ecommerce.domain.reports.repositories;

import com.thomasgreg.ecommerce.domain.reports.models.FrequentCustomer;
import com.thomasgreg.ecommerce.domain.reports.models.TopSellingProduct;

import java.util.List;

/**
 * Consultas de solo lectura para los reportes (idea de CQRS).
 */
public interface ReportRepository {

    List<TopSellingProduct> findTopSellingProducts(int limit);

    List<FrequentCustomer> findTopFrequentCustomers(int limit);
}
