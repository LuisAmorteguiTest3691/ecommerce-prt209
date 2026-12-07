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
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration("applicationDependencyContainer")
public class DependencyContainer {

    @Bean
    public UserService userService(UserRepository userRepository, RoleRepository roleRepository,
                                   JwtService jwtService) {
        return new UserServiceImpl(userRepository, roleRepository, jwtService);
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
}
