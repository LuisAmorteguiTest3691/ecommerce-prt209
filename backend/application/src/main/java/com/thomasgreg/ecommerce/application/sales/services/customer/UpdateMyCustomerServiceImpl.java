package com.thomasgreg.ecommerce.application.sales.services.customer;

import com.thomasgreg.ecommerce.application.sales.dtos.request.customer.CustomerRequest;
import com.thomasgreg.ecommerce.application.sales.dtos.response.customer.CustomerResponse;
import com.thomasgreg.ecommerce.application.sales.interfaces.services.customer.UpdateMyCustomerService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.master.entities.DocumentType;
import com.thomasgreg.ecommerce.domain.master.interfaces.repositories.DocumentTypeRepository;
import com.thomasgreg.ecommerce.domain.sales.entities.Customer;
import com.thomasgreg.ecommerce.domain.sales.interfaces.repositories.CustomerRepository;
import com.thomasgreg.ecommerce.domain.security.interfaces.services.CurrentUserService;

import java.util.Optional;

public class UpdateMyCustomerServiceImpl implements UpdateMyCustomerService {

    private final CustomerRepository customerRepository;
    private final DocumentTypeRepository documentTypeRepository;
    private final CurrentUserService currentUserService;

    public UpdateMyCustomerServiceImpl(CustomerRepository customerRepository,
                                       DocumentTypeRepository documentTypeRepository,
                                       CurrentUserService currentUserService) {
        this.customerRepository = customerRepository;
        this.documentTypeRepository = documentTypeRepository;
        this.currentUserService = currentUserService;
    }

    @Override
    public ResponseBase<CustomerResponse> update(CustomerRequest request) {
        Integer userId = currentUserService.getUserId();
        if (userId == null) {
            return ResponseBase.fail("No fue posible identificar al usuario", 401);
        }

        Optional<Customer> found = customerRepository.findByUserId(userId);
        if (found.isEmpty()) {
            return ResponseBase.fail("Aún no has registrado tus datos de cliente", 404);
        }

        Optional<DocumentType> documentType = documentTypeRepository.getById(request.documentTypeId());
        if (documentType.isEmpty() || !documentType.get().isActive()) {
            return ResponseBase.fail("El tipo de documento no es válido", 400);
        }

        Customer customer = found.get();
        String documentNumber = request.documentNumber().trim();
        boolean documentChanged = !request.documentTypeId().equals(customer.getDocumentTypeId())
                || !documentNumber.equals(customer.getDocumentNumber());

        if (documentChanged && customerRepository.existsByDocument(request.documentTypeId(), documentNumber)) {
            return ResponseBase.fail("Ya existe un cliente con ese documento", 400);
        }

        customer.setDocumentTypeId(request.documentTypeId());
        customer.setDocumentNumber(documentNumber);
        customer.setFirstName(request.firstName().trim());
        customer.setLastName(request.lastName().trim());
        customer.setPhone(request.phone());
        customer.setAddress(request.address());

        customerRepository.update(customer);

        return ResponseBase.ok(CustomerResponse.from(customer), "Datos de cliente actualizados exitosamente");
    }
}