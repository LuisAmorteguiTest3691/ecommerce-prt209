package com.thomasgreg.ecommerce.domain.reports.interfaces.repositories;

import com.thomasgreg.ecommerce.domain.reports.models.FrequentCustomer;
import com.thomasgreg.ecommerce.domain.reports.models.TopSellingProduct;

import java.util.List;

public interface ReportRepository {

    List<TopSellingProduct> findTopSellingProducts(int limit);

    List<FrequentCustomer> findTopFrequentCustomers(int limit);
}
