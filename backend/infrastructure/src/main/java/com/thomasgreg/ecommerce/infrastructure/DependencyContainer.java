package com.thomasgreg.ecommerce.infrastructure;

import com.thomasgreg.ecommerce.domain.audit.interfaces.repositories.AuditLogRepository;
import com.thomasgreg.ecommerce.domain.catalog.interfaces.repositories.CategoryRepository;
import com.thomasgreg.ecommerce.domain.catalog.interfaces.repositories.ProductRepository;
import com.thomasgreg.ecommerce.domain.common.repositories.UnitOfWork;
import com.thomasgreg.ecommerce.domain.inventory.interfaces.repositories.InventoryMovementRepository;
import com.thomasgreg.ecommerce.domain.inventory.interfaces.repositories.InventoryRepository;
import com.thomasgreg.ecommerce.domain.master.interfaces.repositories.DocumentTypeRepository;
import com.thomasgreg.ecommerce.domain.master.interfaces.repositories.SystemParameterRepository;
import com.thomasgreg.ecommerce.domain.promotions.interfaces.repositories.DiscountPeriodRepository;
import com.thomasgreg.ecommerce.domain.promotions.interfaces.repositories.DiscountTypeRepository;
import com.thomasgreg.ecommerce.domain.reports.interfaces.repositories.ReportRepository;
import com.thomasgreg.ecommerce.domain.sales.interfaces.repositories.CustomerRepository;
import com.thomasgreg.ecommerce.domain.sales.interfaces.repositories.OrderRepository;
import com.thomasgreg.ecommerce.domain.security.interfaces.repositories.RoleRepository;
import com.thomasgreg.ecommerce.domain.security.interfaces.repositories.UserRepository;
import com.thomasgreg.ecommerce.domain.security.interfaces.services.CurrentUserService;
import com.thomasgreg.ecommerce.domain.security.interfaces.services.JwtService;
import com.thomasgreg.ecommerce.infrastructure.externalservices.security.configurations.JwtConfiguration;
import com.thomasgreg.ecommerce.infrastructure.externalservices.security.services.CurrentUserServiceImpl;
import com.thomasgreg.ecommerce.infrastructure.externalservices.security.services.JwtServiceImpl;
import com.thomasgreg.ecommerce.infrastructure.persistence.audit.interfaces.repositories.AuditLogJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.audit.mappers.AuditLogMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.audit.repositories.AuditLogRepositoryImpl;
import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.interfaces.repositories.CategoryJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.interfaces.repositories.ProductJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.mappers.CategoryMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.mappers.ProductMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.repositories.CategoryRepositoryImpl;
import com.thomasgreg.ecommerce.infrastructure.persistence.catalog.repositories.ProductRepositoryImpl;
import com.thomasgreg.ecommerce.infrastructure.persistence.common.repositories.UnitOfWorkImpl;
import com.thomasgreg.ecommerce.infrastructure.persistence.inventory.interfaces.repositories.InventoryJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.inventory.interfaces.repositories.InventoryMovementJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.inventory.mappers.InventoryMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.inventory.mappers.InventoryMovementMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.inventory.repositories.InventoryMovementRepositoryImpl;
import com.thomasgreg.ecommerce.infrastructure.persistence.inventory.repositories.InventoryRepositoryImpl;
import com.thomasgreg.ecommerce.infrastructure.persistence.master.interfaces.repositories.DocumentTypeJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.master.interfaces.repositories.SystemParameterJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.master.mappers.DocumentTypeMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.master.mappers.SystemParameterMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.master.repositories.DocumentTypeRepositoryImpl;
import com.thomasgreg.ecommerce.infrastructure.persistence.master.repositories.SystemParameterRepositoryImpl;
import com.thomasgreg.ecommerce.infrastructure.persistence.promotions.interfaces.repositories.DiscountPeriodJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.promotions.interfaces.repositories.DiscountTypeJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.promotions.mappers.DiscountPeriodMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.promotions.mappers.DiscountTypeMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.promotions.repositories.DiscountPeriodRepositoryImpl;
import com.thomasgreg.ecommerce.infrastructure.persistence.promotions.repositories.DiscountTypeRepositoryImpl;
import com.thomasgreg.ecommerce.infrastructure.persistence.reports.repositories.ReportRepositoryImpl;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.interfaces.repositories.CustomerJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.interfaces.repositories.OrderJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.mappers.CustomerMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.mappers.OrderMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.repositories.CustomerRepositoryImpl;
import com.thomasgreg.ecommerce.infrastructure.persistence.sales.repositories.OrderRepositoryImpl;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.interfaces.repositories.RoleJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.interfaces.repositories.UserJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.interfaces.repositories.UserRoleJpaRepository;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.mappers.RoleMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.mappers.UserMapper;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.repositories.RoleRepositoryImpl;
import com.thomasgreg.ecommerce.infrastructure.persistence.security.repositories.UserRepositoryImpl;
import com.thomasgreg.ecommerce.domain.audit.interfaces.services.AuditService;
import com.thomasgreg.ecommerce.infrastructure.externalservices.audit.services.AuditServiceImpl;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration("infrastructureDependencyContainer")
@EnableConfigurationProperties(JwtConfiguration.class)
public class DependencyContainer {

    @Bean
    public JPAQueryFactory jpaQueryFactory(EntityManager entityManager) {
        return new JPAQueryFactory(entityManager);
    }

    @Bean
    public JwtService jwtService(JwtConfiguration jwtConfiguration) {
        return new JwtServiceImpl(jwtConfiguration);
    }

    @Bean
    public UnitOfWork unitOfWork(PlatformTransactionManager transactionManager) {
        return new UnitOfWorkImpl(transactionManager);
    }

    @Bean
    public UserRepository userRepository(UserJpaRepository userJpaRepository,
                                         UserRoleJpaRepository userRoleJpaRepository,
                                         UserMapper userMapper,
                                         JPAQueryFactory jpaQueryFactory) {
        return new UserRepositoryImpl(userJpaRepository, userRoleJpaRepository, userMapper, jpaQueryFactory);
    }

    @Bean
    public RoleRepository roleRepository(RoleJpaRepository roleJpaRepository, RoleMapper roleMapper,
                                         JPAQueryFactory jpaQueryFactory) {
        return new RoleRepositoryImpl(roleJpaRepository, roleMapper, jpaQueryFactory);
    }

    @Bean
    public AuditLogRepository auditLogRepository(AuditLogJpaRepository auditLogJpaRepository,
                                                 AuditLogMapper auditLogMapper,
                                                 JPAQueryFactory jpaQueryFactory) {
        return new AuditLogRepositoryImpl(auditLogJpaRepository, auditLogMapper, jpaQueryFactory);
    }

    @Bean
    public DocumentTypeRepository documentTypeRepository(DocumentTypeJpaRepository documentTypeJpaRepository,
                                                         DocumentTypeMapper documentTypeMapper,
                                                         JPAQueryFactory jpaQueryFactory) {
        return new DocumentTypeRepositoryImpl(documentTypeJpaRepository, documentTypeMapper, jpaQueryFactory);
    }

    @Bean
    public SystemParameterRepository systemParameterRepository(SystemParameterJpaRepository systemParameterJpaRepository,
                                                               SystemParameterMapper systemParameterMapper,
                                                               JPAQueryFactory jpaQueryFactory) {
        return new SystemParameterRepositoryImpl(systemParameterJpaRepository, systemParameterMapper, jpaQueryFactory);
    }

    @Bean
    public DiscountTypeRepository discountTypeRepository(DiscountTypeJpaRepository discountTypeJpaRepository,
                                                         DiscountTypeMapper discountTypeMapper,
                                                         JPAQueryFactory jpaQueryFactory) {
        return new DiscountTypeRepositoryImpl(discountTypeJpaRepository, discountTypeMapper, jpaQueryFactory);
    }

    @Bean
    public DiscountPeriodRepository discountPeriodRepository(DiscountPeriodJpaRepository discountPeriodJpaRepository,
                                                             DiscountPeriodMapper discountPeriodMapper,
                                                             JPAQueryFactory jpaQueryFactory) {
        return new DiscountPeriodRepositoryImpl(discountPeriodJpaRepository, discountPeriodMapper, jpaQueryFactory);
    }

    @Bean
    public CategoryRepository categoryRepository(CategoryJpaRepository categoryJpaRepository,
                                                 CategoryMapper categoryMapper,
                                                 JPAQueryFactory jpaQueryFactory) {
        return new CategoryRepositoryImpl(categoryJpaRepository, categoryMapper, jpaQueryFactory);
    }

    @Bean
    public ProductRepository productRepository(ProductJpaRepository productJpaRepository,
                                               ProductMapper productMapper,
                                               JPAQueryFactory jpaQueryFactory) {
        return new ProductRepositoryImpl(productJpaRepository, productMapper, jpaQueryFactory);
    }

    @Bean
    public CustomerRepository customerRepository(CustomerJpaRepository customerJpaRepository,
                                                 CustomerMapper customerMapper,
                                                 JPAQueryFactory jpaQueryFactory) {
        return new CustomerRepositoryImpl(customerJpaRepository, customerMapper, jpaQueryFactory);
    }

    @Bean
    public OrderRepository orderRepository(OrderJpaRepository orderJpaRepository, OrderMapper orderMapper,
                                           JPAQueryFactory jpaQueryFactory) {
        return new OrderRepositoryImpl(orderJpaRepository, orderMapper, jpaQueryFactory);
    }

    @Bean
    public InventoryRepository inventoryRepository(InventoryJpaRepository inventoryJpaRepository,
                                                   InventoryMapper inventoryMapper,
                                                   JPAQueryFactory jpaQueryFactory) {
        return new InventoryRepositoryImpl(inventoryJpaRepository, inventoryMapper, jpaQueryFactory);
    }

    @Bean
    public InventoryMovementRepository inventoryMovementRepository(InventoryMovementJpaRepository inventoryMovementJpaRepository,
                                                                   InventoryMovementMapper inventoryMovementMapper,
                                                                   JPAQueryFactory jpaQueryFactory) {
        return new InventoryMovementRepositoryImpl(inventoryMovementJpaRepository, inventoryMovementMapper, jpaQueryFactory);
    }

    @Bean
    public ReportRepository reportRepository(JPAQueryFactory jpaQueryFactory) {
        return new ReportRepositoryImpl(jpaQueryFactory);
    }

    @Bean
    public CurrentUserService currentUserService() {
        return new CurrentUserServiceImpl();
    }

    @Bean
    public AuditService auditService(AuditLogRepository auditLogRepository, CurrentUserService currentUserService) {
        return new AuditServiceImpl(auditLogRepository, currentUserService);
    }
}
