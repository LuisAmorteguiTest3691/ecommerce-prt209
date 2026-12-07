package com.thomasgreg.ecommerce.application.sales.services.customer;

import com.thomasgreg.ecommerce.application.sales.dtos.request.customer.CustomerRequest;
import com.thomasgreg.ecommerce.application.sales.dtos.response.customer.CustomerResponse;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.master.entities.DocumentType;
import com.thomasgreg.ecommerce.domain.master.interfaces.repositories.DocumentTypeRepository;
import com.thomasgreg.ecommerce.domain.sales.entities.Customer;
import com.thomasgreg.ecommerce.domain.sales.interfaces.repositories.CustomerRepository;
import com.thomasgreg.ecommerce.domain.security.interfaces.services.CurrentUserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static com.thomasgreg.ecommerce.application.support.TestData.customer;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateMyCustomerServiceImplTest {

    private static final int USER_ID = 5;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private DocumentTypeRepository documentTypeRepository;

    @Mock
    private CurrentUserService currentUserService;

    private CreateMyCustomerServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new CreateMyCustomerServiceImpl(customerRepository, documentTypeRepository, currentUserService);
        when(currentUserService.getUserId()).thenReturn(USER_ID);
    }

    @Test
    void create_savesTheProfileLinkedToTheCurrentUser() {
        when(customerRepository.findByUserId(USER_ID)).thenReturn(Optional.empty());
        when(documentTypeRepository.getById(1)).thenReturn(Optional.of(documentType(1)));
        when(customerRepository.existsByDocument(1, "123456")).thenReturn(false);
        when(customerRepository.add(any(Customer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ResponseBase<CustomerResponse> response = service.create(request(" 123456 "));

        assertThat(response.getStatusCode()).isEqualTo(201);
        ArgumentCaptor<Customer> captor = ArgumentCaptor.forClass(Customer.class);
        verify(customerRepository).add(captor.capture());
        assertThat(captor.getValue().getUserId()).isEqualTo(USER_ID);
        assertThat(captor.getValue().getDocumentNumber()).isEqualTo("123456");
        assertThat(captor.getValue().getFirstName()).isEqualTo("Ana");
    }

    @Test
    void create_whenProfileAlreadyExists_returns400() {
        when(customerRepository.findByUserId(USER_ID)).thenReturn(Optional.of(customer(10, USER_ID)));

        ResponseBase<CustomerResponse> response = service.create(request("123456"));

        assertThat(response.getStatusCode()).isEqualTo(400);
        assertThat(response.getMessage()).isEqualTo("Ya registraste tus datos de cliente");
        verify(customerRepository, never()).add(any());
    }

    @Test
    void create_whenDocumentTypeIsInactive_returns400() {
        DocumentType documentType = documentType(1);
        documentType.deactivate();
        when(customerRepository.findByUserId(USER_ID)).thenReturn(Optional.empty());
        when(documentTypeRepository.getById(1)).thenReturn(Optional.of(documentType));

        ResponseBase<CustomerResponse> response = service.create(request("123456"));

        assertThat(response.getStatusCode()).isEqualTo(400);
        assertThat(response.getMessage()).isEqualTo("El tipo de documento no es válido");
    }

    @Test
    void create_whenDocumentIsAlreadyRegistered_returns400() {
        when(customerRepository.findByUserId(USER_ID)).thenReturn(Optional.empty());
        when(documentTypeRepository.getById(1)).thenReturn(Optional.of(documentType(1)));
        when(customerRepository.existsByDocument(1, "123456")).thenReturn(true);

        ResponseBase<CustomerResponse> response = service.create(request("123456"));

        assertThat(response.getStatusCode()).isEqualTo(400);
        assertThat(response.getMessage()).isEqualTo("Ya existe un cliente con ese documento");
    }

    private CustomerRequest request(String documentNumber) {
        return new CustomerRequest(1, documentNumber, " Ana ", "Pérez", "3001234567", "Calle 1");
    }

    private DocumentType documentType(Integer id) {
        DocumentType documentType = new DocumentType();
        documentType.setId(id);
        documentType.setCode("CC");
        documentType.setName("Cédula de ciudadanía");
        return documentType;
    }
}
