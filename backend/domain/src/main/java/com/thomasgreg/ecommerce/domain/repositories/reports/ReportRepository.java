package com.thomasgreg.ecommerce.domain.repositories.reports;

import com.thomasgreg.ecommerce.domain.models.FrequentCustomer;
import com.thomasgreg.ecommerce.domain.models.TopSellingProduct;

import java.util.List;

public interface ReportRepository {

    List<TopSellingProduct> findTopSellingProducts(int limit);

    List<FrequentCustomer> findTopFrequentCustomers(int limit);
}