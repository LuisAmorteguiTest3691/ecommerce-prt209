package com.thomasgreg.ecommerce.application;

import com.thomasgreg.ecommerce.application.catalog.interfaces.services.category.ActivateCategoryService;
import com.thomasgreg.ecommerce.application.catalog.interfaces.services.category.CreateCategoryService;
import com.thomasgreg.ecommerce.application.catalog.interfaces.services.category.DeactivateCategoryService;
import com.thomasgreg.ecommerce.application.catalog.interfaces.services.category.GetCategoriesService;
import com.thomasgreg.ecommerce.application.catalog.interfaces.services.category.GetCategoryByIdService;
import com.thomasgreg.ecommerce.application.catalog.interfaces.services.category.UpdateCategoryService;
import com.thomasgreg.ecommerce.application.catalog.services.category.ActivateCategoryServiceImpl;
import com.thomasgreg.ecommerce.application.catalog.services.category.CreateCategoryServiceImpl;
import com.thomasgreg.ecommerce.application.catalog.services.category.DeactivateCategoryServiceImpl;
import com.thomasgreg.ecommerce.application.catalog.services.category.GetCategoriesServiceImpl;
import com.thomasgreg.ecommerce.application.catalog.services.category.GetCategoryByIdServiceImpl;
import com.thomasgreg.ecommerce.application.catalog.services.category.UpdateCategoryServiceImpl;
import com.thomasgreg.ecommerce.application.security.interfaces.services.UserService;
import com.thomasgreg.ecommerce.application.security.services.UserServiceImpl;
import com.thomasgreg.ecommerce.domain.catalog.interfaces.repositories.CategoryRepository;
import com.thomasgreg.ecommerce.domain.security.interfaces.repositories.RoleRepository;
import com.thomasgreg.ecommerce.domain.security.interfaces.repositories.UserRepository;
import com.thomasgreg.ecommerce.domain.security.interfaces.services.JwtService;
import com.thomasgreg.ecommerce.application.catalog.interfaces.services.product.ActivateProductService;
import com.thomasgreg.ecommerce.application.catalog.interfaces.services.product.CreateProductService;
import com.thomasgreg.ecommerce.application.catalog.interfaces.services.product.DeactivateProductService;
import com.thomasgreg.ecommerce.application.catalog.interfaces.services.product.GetProductByIdService;
import com.thomasgreg.ecommerce.application.catalog.interfaces.services.product.GetProductsService;
import com.thomasgreg.ecommerce.application.catalog.interfaces.services.product.UpdateProductService;
import com.thomasgreg.ecommerce.application.catalog.services.product.ActivateProductServiceImpl;
import com.thomasgreg.ecommerce.application.catalog.services.product.CreateProductServiceImpl;
import com.thomasgreg.ecommerce.application.catalog.services.product.DeactivateProductServiceImpl;
import com.thomasgreg.ecommerce.application.catalog.services.product.GetProductByIdServiceImpl;
import com.thomasgreg.ecommerce.application.catalog.services.product.GetProductsServiceImpl;
import com.thomasgreg.ecommerce.application.catalog.services.product.UpdateProductServiceImpl;
import com.thomasgreg.ecommerce.domain.catalog.interfaces.repositories.ProductRepository;
import com.thomasgreg.ecommerce.application.inventory.interfaces.services.inventory.GetInventoryByProductService;
import com.thomasgreg.ecommerce.application.inventory.interfaces.services.inventory.GetLowStockService;
import com.thomasgreg.ecommerce.application.inventory.interfaces.services.inventory.UpdateMinStockService;
import com.thomasgreg.ecommerce.application.inventory.services.inventory.GetInventoryByProductServiceImpl;
import com.thomasgreg.ecommerce.application.inventory.services.inventory.GetLowStockServiceImpl;
import com.thomasgreg.ecommerce.application.inventory.services.inventory.UpdateMinStockServiceImpl;
import com.thomasgreg.ecommerce.domain.inventory.interfaces.repositories.InventoryRepository;
import com.thomasgreg.ecommerce.application.inventory.interfaces.services.movement.AdjustInventoryService;
import com.thomasgreg.ecommerce.application.inventory.interfaces.services.movement.GetInventoryMovementsService;
import com.thomasgreg.ecommerce.application.inventory.interfaces.services.movement.RegisterEntryService;
import com.thomasgreg.ecommerce.application.inventory.interfaces.services.movement.RegisterExitService;
import com.thomasgreg.ecommerce.application.inventory.services.movement.AdjustInventoryServiceImpl;
import com.thomasgreg.ecommerce.application.inventory.services.movement.GetInventoryMovementsServiceImpl;
import com.thomasgreg.ecommerce.application.inventory.services.movement.RegisterEntryServiceImpl;
import com.thomasgreg.ecommerce.application.inventory.services.movement.RegisterExitServiceImpl;
import com.thomasgreg.ecommerce.domain.common.repositories.UnitOfWork;
import com.thomasgreg.ecommerce.domain.inventory.interfaces.repositories.InventoryMovementRepository;
import com.thomasgreg.ecommerce.domain.security.interfaces.services.CurrentUserService;
import com.thomasgreg.ecommerce.application.promotions.interfaces.services.period.ActivateDiscountPeriodService;
import com.thomasgreg.ecommerce.application.promotions.interfaces.services.period.CreateDiscountPeriodService;
import com.thomasgreg.ecommerce.application.promotions.interfaces.services.period.DeactivateDiscountPeriodService;
import com.thomasgreg.ecommerce.application.promotions.interfaces.services.period.GetCurrentDiscountPeriodService;
import com.thomasgreg.ecommerce.application.promotions.interfaces.services.period.GetDiscountPeriodsService;
import com.thomasgreg.ecommerce.application.promotions.interfaces.services.period.UpdateDiscountPeriodService;
import com.thomasgreg.ecommerce.application.promotions.services.period.ActivateDiscountPeriodServiceImpl;
import com.thomasgreg.ecommerce.application.promotions.services.period.CreateDiscountPeriodServiceImpl;
import com.thomasgreg.ecommerce.application.promotions.services.period.DeactivateDiscountPeriodServiceImpl;
import com.thomasgreg.ecommerce.application.promotions.services.period.GetCurrentDiscountPeriodServiceImpl;
import com.thomasgreg.ecommerce.application.promotions.services.period.GetDiscountPeriodsServiceImpl;
import com.thomasgreg.ecommerce.application.promotions.services.period.UpdateDiscountPeriodServiceImpl;
import com.thomasgreg.ecommerce.domain.promotions.interfaces.repositories.DiscountPeriodRepository;
import com.thomasgreg.ecommerce.application.master.interfaces.services.documenttype.GetDocumentTypesService;
import com.thomasgreg.ecommerce.application.master.services.documenttype.GetDocumentTypesServiceImpl;
import com.thomasgreg.ecommerce.application.sales.interfaces.services.customer.CreateMyCustomerService;
import com.thomasgreg.ecommerce.application.sales.interfaces.services.customer.GetMyCustomerService;
import com.thomasgreg.ecommerce.application.sales.interfaces.services.customer.UpdateMyCustomerService;
import com.thomasgreg.ecommerce.application.sales.services.customer.CreateMyCustomerServiceImpl;
import com.thomasgreg.ecommerce.application.sales.services.customer.GetMyCustomerServiceImpl;
import com.thomasgreg.ecommerce.application.sales.services.customer.UpdateMyCustomerServiceImpl;
import com.thomasgreg.ecommerce.domain.master.interfaces.repositories.DocumentTypeRepository;
import com.thomasgreg.ecommerce.domain.sales.interfaces.repositories.CustomerRepository;
import com.thomasgreg.ecommerce.application.promotions.interfaces.services.discount.DiscountCalculatorService;
import com.thomasgreg.ecommerce.application.promotions.interfaces.strategies.DiscountStrategy;
import com.thomasgreg.ecommerce.application.promotions.services.discount.DiscountCalculatorServiceImpl;
import com.thomasgreg.ecommerce.application.promotions.strategies.FrequentCustomerDiscountStrategy;
import com.thomasgreg.ecommerce.application.promotions.strategies.RandomOrderDiscountStrategy;
import com.thomasgreg.ecommerce.application.promotions.strategies.TimeRangeDiscountStrategy;
import com.thomasgreg.ecommerce.domain.master.interfaces.repositories.SystemParameterRepository;
import com.thomasgreg.ecommerce.domain.promotions.interfaces.repositories.DiscountTypeRepository;
import com.thomasgreg.ecommerce.domain.sales.interfaces.repositories.OrderRepository;
import com.thomasgreg.ecommerce.application.sales.mappers.OrderResponseMapper;
import com.thomasgreg.ecommerce.domain.audit.interfaces.services.AuditService;
import com.thomasgreg.ecommerce.application.sales.interfaces.services.order.CreateMyOrderService;
import com.thomasgreg.ecommerce.application.sales.services.order.CreateMyOrderServiceImpl;
import com.thomasgreg.ecommerce.application.sales.interfaces.services.order.GetMyOrdersService;
import com.thomasgreg.ecommerce.application.sales.services.order.GetMyOrdersServiceImpl;
import com.thomasgreg.ecommerce.application.sales.interfaces.services.order.GetMyOrderByIdService;
import com.thomasgreg.ecommerce.application.sales.services.order.GetMyOrderByIdServiceImpl;
import com.thomasgreg.ecommerce.application.sales.interfaces.services.order.PayMyOrderService;
import com.thomasgreg.ecommerce.application.sales.services.order.PayMyOrderServiceImpl;
import com.thomasgreg.ecommerce.application.sales.interfaces.services.order.CancelMyOrderService;
import com.thomasgreg.ecommerce.application.sales.services.order.CancelMyOrderServiceImpl;
import com.thomasgreg.ecommerce.application.sales.interfaces.services.order.GetOrdersService;
import com.thomasgreg.ecommerce.application.sales.services.order.GetOrdersServiceImpl;
import com.thomasgreg.ecommerce.application.sales.interfaces.services.order.GetOrderByIdService;
import com.thomasgreg.ecommerce.application.sales.services.order.GetOrderByIdServiceImpl;
import com.thomasgreg.ecommerce.application.sales.interfaces.services.order.CancelOrderService;
import com.thomasgreg.ecommerce.application.sales.services.order.CancelOrderServiceImpl;
import com.thomasgreg.ecommerce.application.security.interfaces.services.role.GetRolesService;
import com.thomasgreg.ecommerce.application.security.services.role.GetRolesServiceImpl;
import com.thomasgreg.ecommerce.application.security.interfaces.services.user.GetUsersService;
import com.thomasgreg.ecommerce.application.security.services.user.GetUsersServiceImpl;
import com.thomasgreg.ecommerce.application.security.interfaces.services.user.GetUserByIdService;
import com.thomasgreg.ecommerce.application.security.services.user.GetUserByIdServiceImpl;
import com.thomasgreg.ecommerce.application.security.interfaces.services.user.CreateUserService;
import com.thomasgreg.ecommerce.application.security.services.user.CreateUserServiceImpl;
import com.thomasgreg.ecommerce.application.security.interfaces.services.user.UpdateUserService;
import com.thomasgreg.ecommerce.application.security.services.user.UpdateUserServiceImpl;
import com.thomasgreg.ecommerce.application.security.interfaces.services.user.ActivateUserService;
import com.thomasgreg.ecommerce.application.security.services.user.ActivateUserServiceImpl;
import com.thomasgreg.ecommerce.application.security.interfaces.services.user.DeactivateUserService;
import com.thomasgreg.ecommerce.application.security.services.user.DeactivateUserServiceImpl;
import com.thomasgreg.ecommerce.application.reports.interfaces.services.GetActiveProductsReportService;
import com.thomasgreg.ecommerce.application.reports.services.GetActiveProductsReportServiceImpl;
import com.thomasgreg.ecommerce.application.reports.interfaces.services.GetTopSellingProductsReportService;
import com.thomasgreg.ecommerce.application.reports.services.GetTopSellingProductsReportServiceImpl;
import com.thomasgreg.ecommerce.application.reports.interfaces.services.GetFrequentCustomersReportService;
import com.thomasgreg.ecommerce.application.reports.services.GetFrequentCustomersReportServiceImpl;
import com.thomasgreg.ecommerce.application.audit.interfaces.services.GetAuditLogsService;
import com.thomasgreg.ecommerce.application.audit.services.GetAuditLogsServiceImpl;
import com.thomasgreg.ecommerce.domain.reports.interfaces.repositories.ReportRepository;
import com.thomasgreg.ecommerce.domain.audit.interfaces.repositories.AuditLogRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration("applicationDependencyContainer")
public class DependencyContainer {

    @Bean
    public UserService userService(UserRepository userRepository, RoleRepository roleRepository,
                                   JwtService jwtService, SystemParameterRepository systemParameterRepository,
                                   AuditService auditService) {
        return new UserServiceImpl(userRepository, roleRepository, jwtService, systemParameterRepository,
                auditService);
    }

    @Bean
    public GetCategoriesService getCategoriesService(CategoryRepository categoryRepository) {
        return new GetCategoriesServiceImpl(categoryRepository);
    }

    @Bean
    public GetCategoryByIdService getCategoryByIdService(CategoryRepository categoryRepository) {
        return new GetCategoryByIdServiceImpl(categoryRepository);
    }

    @Bean
    public CreateCategoryService createCategoryService(CategoryRepository categoryRepository) {
        return new CreateCategoryServiceImpl(categoryRepository);
    }

    @Bean
    public UpdateCategoryService updateCategoryService(CategoryRepository categoryRepository) {
        return new UpdateCategoryServiceImpl(categoryRepository);
    }

    @Bean
    public ActivateCategoryService activateCategoryService(CategoryRepository categoryRepository) {
        return new ActivateCategoryServiceImpl(categoryRepository);
    }

    @Bean
    public DeactivateCategoryService deactivateCategoryService(CategoryRepository categoryRepository) {
        return new DeactivateCategoryServiceImpl(categoryRepository);
    }

    @Bean
    public GetProductsService getProductsService(ProductRepository productRepository) {
        return new GetProductsServiceImpl(productRepository);
    }

    @Bean
    public GetProductByIdService getProductByIdService(ProductRepository productRepository) {
        return new GetProductByIdServiceImpl(productRepository);
    }

    @Bean
    public CreateProductService createProductService(ProductRepository productRepository,
                                                     CategoryRepository categoryRepository) {
        return new CreateProductServiceImpl(productRepository, categoryRepository);
    }

    @Bean
    public UpdateProductService updateProductService(ProductRepository productRepository,
                                                     CategoryRepository categoryRepository) {
        return new UpdateProductServiceImpl(productRepository, categoryRepository);
    }

    @Bean
    public ActivateProductService activateProductService(ProductRepository productRepository) {
        return new ActivateProductServiceImpl(productRepository);
    }

    @Bean
    public DeactivateProductService deactivateProductService(ProductRepository productRepository) {
        return new DeactivateProductServiceImpl(productRepository);
    }

    @Bean
    public GetInventoryByProductService getInventoryByProductService(InventoryRepository inventoryRepository,
                                                                     ProductRepository productRepository) {
        return new GetInventoryByProductServiceImpl(inventoryRepository, productRepository);
    }

    @Bean
    public GetLowStockService getLowStockService(InventoryRepository inventoryRepository) {
        return new GetLowStockServiceImpl(inventoryRepository);
    }

    @Bean
    public UpdateMinStockService updateMinStockService(InventoryRepository inventoryRepository,
                                                       ProductRepository productRepository) {
        return new UpdateMinStockServiceImpl(inventoryRepository, productRepository);
    }

    @Bean
    public GetInventoryMovementsService getInventoryMovementsService(
            InventoryMovementRepository inventoryMovementRepository, ProductRepository productRepository) {
        return new GetInventoryMovementsServiceImpl(inventoryMovementRepository, productRepository);
    }

    @Bean
    public RegisterEntryService registerEntryService(InventoryRepository inventoryRepository,
                                                     InventoryMovementRepository inventoryMovementRepository,
                                                     ProductRepository productRepository,
                                                     UnitOfWork unitOfWork,
                                                     CurrentUserService currentUserService) {
        return new RegisterEntryServiceImpl(inventoryRepository, inventoryMovementRepository, productRepository,
                unitOfWork, currentUserService);
    }

    @Bean
    public RegisterExitService registerExitService(InventoryRepository inventoryRepository,
                                                   InventoryMovementRepository inventoryMovementRepository,
                                                   ProductRepository productRepository,
                                                   UnitOfWork unitOfWork,
                                                   CurrentUserService currentUserService) {
        return new RegisterExitServiceImpl(inventoryRepository, inventoryMovementRepository, productRepository,
                unitOfWork, currentUserService);
    }

    @Bean
    public AdjustInventoryService adjustInventoryService(InventoryRepository inventoryRepository,
                                                         InventoryMovementRepository inventoryMovementRepository,
                                                         ProductRepository productRepository,
                                                         UnitOfWork unitOfWork,
                                                         CurrentUserService currentUserService) {
        return new AdjustInventoryServiceImpl(inventoryRepository, inventoryMovementRepository, productRepository,
                unitOfWork, currentUserService);
    }

    @Bean
    public GetDiscountPeriodsService getDiscountPeriodsService(
            DiscountPeriodRepository discountPeriodRepository) {
        return new GetDiscountPeriodsServiceImpl(discountPeriodRepository);
    }

    @Bean
    public GetCurrentDiscountPeriodService getCurrentDiscountPeriodService(
            DiscountPeriodRepository discountPeriodRepository) {
        return new GetCurrentDiscountPeriodServiceImpl(discountPeriodRepository);
    }

    @Bean
    public CreateDiscountPeriodService createDiscountPeriodService(
            DiscountPeriodRepository discountPeriodRepository) {
        return new CreateDiscountPeriodServiceImpl(discountPeriodRepository);
    }

    @Bean
    public UpdateDiscountPeriodService updateDiscountPeriodService(
            DiscountPeriodRepository discountPeriodRepository) {
        return new UpdateDiscountPeriodServiceImpl(discountPeriodRepository);
    }

    @Bean
    public ActivateDiscountPeriodService activateDiscountPeriodService(
            DiscountPeriodRepository discountPeriodRepository) {
        return new ActivateDiscountPeriodServiceImpl(discountPeriodRepository);
    }

    @Bean
    public DeactivateDiscountPeriodService deactivateDiscountPeriodService(
            DiscountPeriodRepository discountPeriodRepository) {
        return new DeactivateDiscountPeriodServiceImpl(discountPeriodRepository);
    }

    @Bean
    public GetDocumentTypesService getDocumentTypesService(DocumentTypeRepository documentTypeRepository) {
        return new GetDocumentTypesServiceImpl(documentTypeRepository);
    }

    @Bean
    public GetMyCustomerService getMyCustomerService(CustomerRepository customerRepository,
                                                     CurrentUserService currentUserService) {
        return new GetMyCustomerServiceImpl(customerRepository, currentUserService);
    }

    @Bean
    public CreateMyCustomerService createMyCustomerService(CustomerRepository customerRepository,
                                                           DocumentTypeRepository documentTypeRepository,
                                                           CurrentUserService currentUserService) {
        return new CreateMyCustomerServiceImpl(customerRepository, documentTypeRepository, currentUserService);
    }

    @Bean
    public UpdateMyCustomerService updateMyCustomerService(CustomerRepository customerRepository,
                                                           DocumentTypeRepository documentTypeRepository,
                                                           CurrentUserService currentUserService) {
        return new UpdateMyCustomerServiceImpl(customerRepository, documentTypeRepository, currentUserService);
    }

    @Bean
    public DiscountStrategy timeRangeDiscountStrategy() {
        return new TimeRangeDiscountStrategy();
    }

    @Bean
    public DiscountStrategy randomOrderDiscountStrategy() {
        return new RandomOrderDiscountStrategy();
    }

    @Bean
    public DiscountStrategy frequentCustomerDiscountStrategy() {
        return new FrequentCustomerDiscountStrategy();
    }

    @Bean
    public DiscountCalculatorService discountCalculatorService(
            DiscountTypeRepository discountTypeRepository,
            OrderRepository orderRepository,
            SystemParameterRepository systemParameterRepository,
            List<DiscountStrategy> discountStrategies) {
        return new DiscountCalculatorServiceImpl(discountTypeRepository, orderRepository,
                systemParameterRepository, discountStrategies);
    }

    @Bean
    public OrderResponseMapper orderResponseMapper(ProductRepository productRepository,
                                                   DiscountTypeRepository discountTypeRepository) {
        return new OrderResponseMapper(productRepository, discountTypeRepository);
    }

    @Bean
    public CreateMyOrderService createMyOrderService(
            OrderRepository orderRepository,
            CustomerRepository customerRepository,
            ProductRepository productRepository,
            InventoryRepository inventoryRepository,
            DiscountPeriodRepository discountPeriodRepository,
            DiscountCalculatorService discountCalculatorService,
            CurrentUserService currentUserService,
            OrderResponseMapper orderResponseMapper,
            AuditService auditService) {
        return new CreateMyOrderServiceImpl(orderRepository, customerRepository, productRepository,
                inventoryRepository, discountPeriodRepository, discountCalculatorService, currentUserService,
                orderResponseMapper, auditService);
    }

    @Bean
    public GetMyOrdersService getMyOrdersService(
            OrderRepository orderRepository,
            CustomerRepository customerRepository,
            CurrentUserService currentUserService,
            OrderResponseMapper orderResponseMapper) {
        return new GetMyOrdersServiceImpl(orderRepository, customerRepository, currentUserService, orderResponseMapper);
    }

    @Bean
    public GetMyOrderByIdService getMyOrderByIdService(
            OrderRepository orderRepository,
            CustomerRepository customerRepository,
            CurrentUserService currentUserService,
            OrderResponseMapper orderResponseMapper) {
        return new GetMyOrderByIdServiceImpl(orderRepository, customerRepository, currentUserService,
                orderResponseMapper);
    }

    @Bean
    public PayMyOrderService payMyOrderService(
            OrderRepository orderRepository,
            CustomerRepository customerRepository,
            InventoryRepository inventoryRepository,
            InventoryMovementRepository inventoryMovementRepository,
            UnitOfWork unitOfWork,
            CurrentUserService currentUserService,
            OrderResponseMapper orderResponseMapper,
            AuditService auditService) {
        return new PayMyOrderServiceImpl(orderRepository, customerRepository, inventoryRepository,
                inventoryMovementRepository, unitOfWork, currentUserService, orderResponseMapper, auditService);
    }

    @Bean
    public CancelMyOrderService cancelMyOrderService(
            OrderRepository orderRepository,
            CustomerRepository customerRepository,
            CurrentUserService currentUserService,
            OrderResponseMapper orderResponseMapper,
            AuditService auditService) {
        return new CancelMyOrderServiceImpl(orderRepository, customerRepository, currentUserService,
                orderResponseMapper, auditService);
    }

    @Bean
    public GetOrdersService getOrdersService(OrderRepository orderRepository,
                                             OrderResponseMapper orderResponseMapper) {
        return new GetOrdersServiceImpl(orderRepository, orderResponseMapper);
    }

    @Bean
    public GetOrderByIdService getOrderByIdService(OrderRepository orderRepository,
                                                   OrderResponseMapper orderResponseMapper) {
        return new GetOrderByIdServiceImpl(orderRepository, orderResponseMapper);
    }

    @Bean
    public CancelOrderService cancelOrderService(
            OrderRepository orderRepository,
            InventoryRepository inventoryRepository,
            InventoryMovementRepository inventoryMovementRepository,
            UnitOfWork unitOfWork,
            CurrentUserService currentUserService,
            OrderResponseMapper orderResponseMapper,
            AuditService auditService) {
        return new CancelOrderServiceImpl(orderRepository, inventoryRepository, inventoryMovementRepository,
                unitOfWork, currentUserService, orderResponseMapper, auditService);
    }

    @Bean
    public GetUsersService getUsersService(UserRepository userRepository) {
        return new GetUsersServiceImpl(userRepository);
    }

    @Bean
    public GetUserByIdService getUserByIdService(UserRepository userRepository) {
        return new GetUserByIdServiceImpl(userRepository);
    }

    @Bean
    public CreateUserService createUserService(UserRepository userRepository, RoleRepository roleRepository,
                                               CurrentUserService currentUserService, AuditService auditService) {
        return new CreateUserServiceImpl(userRepository, roleRepository, currentUserService, auditService);
    }

    @Bean
    public UpdateUserService updateUserService(UserRepository userRepository, RoleRepository roleRepository,
                                               CurrentUserService currentUserService, AuditService auditService) {
        return new UpdateUserServiceImpl(userRepository, roleRepository, currentUserService, auditService);
    }

    @Bean
    public ActivateUserService activateUserService(UserRepository userRepository,
                                                   CurrentUserService currentUserService,
                                                   AuditService auditService) {
        return new ActivateUserServiceImpl(userRepository, currentUserService, auditService);
    }

    @Bean
    public DeactivateUserService deactivateUserService(UserRepository userRepository,
                                                       CurrentUserService currentUserService,
                                                       AuditService auditService) {
        return new DeactivateUserServiceImpl(userRepository, currentUserService, auditService);
    }

    @Bean
    public GetRolesService getRolesService(RoleRepository roleRepository) {
        return new GetRolesServiceImpl(roleRepository);
    }

    @Bean
    public GetActiveProductsReportService getActiveProductsReportService(ProductRepository productRepository,
                                                                         InventoryRepository inventoryRepository) {
        return new GetActiveProductsReportServiceImpl(productRepository, inventoryRepository);
    }

    @Bean
    public GetTopSellingProductsReportService getTopSellingProductsReportService(ReportRepository reportRepository) {
        return new GetTopSellingProductsReportServiceImpl(reportRepository);
    }

    @Bean
    public GetFrequentCustomersReportService getFrequentCustomersReportService(ReportRepository reportRepository) {
        return new GetFrequentCustomersReportServiceImpl(reportRepository);
    }

    @Bean
    public GetAuditLogsService getAuditLogsService(AuditLogRepository auditLogRepository) {
        return new GetAuditLogsServiceImpl(auditLogRepository);
    }
}
