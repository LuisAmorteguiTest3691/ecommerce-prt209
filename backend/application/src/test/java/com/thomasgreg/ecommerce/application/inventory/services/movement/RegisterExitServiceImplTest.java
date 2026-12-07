package com.thomasgreg.ecommerce.application.inventory.services.movement;

import com.thomasgreg.ecommerce.application.inventory.dtos.request.movement.InventoryMovementRequest;
import com.thomasgreg.ecommerce.application.inventory.dtos.response.inventory.InventoryResponse;
import com.thomasgreg.ecommerce.application.support.ImmediateUnitOfWork;
import com.thomasgreg.ecommerce.domain.catalog.interfaces.repositories.ProductRepository;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.common.exceptions.BusinessException;
import com.thomasgreg.ecommerce.domain.inventory.entities.InventoryMovement;
import com.thomasgreg.ecommerce.domain.inventory.entities.MovementType;
import com.thomasgreg.ecommerce.domain.inventory.interfaces.repositories.InventoryMovementRepository;
import com.thomasgreg.ecommerce.domain.inventory.interfaces.repositories.InventoryRepository;
import com.thomasgreg.ecommerce.domain.security.interfaces.services.CurrentUserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static com.thomasgreg.ecommerce.application.support.TestData.inventory;
import static com.thomasgreg.ecommerce.application.support.TestData.product;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegisterExitServiceImplTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private InventoryMovementRepository inventoryMovementRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CurrentUserService currentUserService;

    private RegisterExitServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new RegisterExitServiceImpl(inventoryRepository, inventoryMovementRepository, productRepository,
                new ImmediateUnitOfWork(), currentUserService);
    }

    @Test
    void register_decreasesStockAndSavesAnOutMovement() {
        when(productRepository.getById(1)).thenReturn(Optional.of(product(1, "Mouse", "50.00")));
        when(inventoryRepository.findByProductId(1)).thenReturn(Optional.of(inventory(1, 1, 10)));
        when(currentUserService.getUserName()).thenReturn("admin");

        ResponseBase<InventoryResponse> response = service.register(new InventoryMovementRequest(1, 4, "Daño"));

        assertThat(response.getStatusCode()).isEqualTo(200);
        assertThat(response.getResponse().quantity()).isEqualTo(6);
        ArgumentCaptor<InventoryMovement> movement = ArgumentCaptor.forClass(InventoryMovement.class);
        verify(inventoryMovementRepository).add(movement.capture());
        assertThat(movement.getValue().getMovementTypeId()).isEqualTo(MovementType.OUT);
        assertThat(movement.getValue().getCreatedBy()).isEqualTo("admin");
    }

    @Test
    void register_whenStockIsInsufficient_throwsBusinessException() {
        when(productRepository.getById(1)).thenReturn(Optional.of(product(1, "Mouse", "50.00")));
        when(inventoryRepository.findByProductId(1)).thenReturn(Optional.of(inventory(1, 1, 2)));

        assertThatThrownBy(() -> service.register(new InventoryMovementRequest(1, 5, "Daño")))
                .isInstanceOf(BusinessException.class);

        verify(inventoryMovementRepository, never()).add(any());
    }

    @Test
    void register_whenProductDoesNotExist_returns404() {
        when(productRepository.getById(1)).thenReturn(Optional.empty());

        ResponseBase<InventoryResponse> response = service.register(new InventoryMovementRequest(1, 5, "Daño"));

        assertThat(response.getStatusCode()).isEqualTo(404);
    }
}
