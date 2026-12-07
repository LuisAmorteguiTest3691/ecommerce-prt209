package com.thomasgreg.ecommerce.application.master.services.documenttype;

import com.thomasgreg.ecommerce.application.master.dtos.response.documenttype.DocumentTypeResponse;
import com.thomasgreg.ecommerce.application.master.interfaces.services.documenttype.GetDocumentTypesService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.master.entities.DocumentType;
import com.thomasgreg.ecommerce.domain.master.interfaces.repositories.DocumentTypeRepository;

import java.util.Comparator;
import java.util.List;

public class GetDocumentTypesServiceImpl implements GetDocumentTypesService {

    private final DocumentTypeRepository documentTypeRepository;

    public GetDocumentTypesServiceImpl(DocumentTypeRepository documentTypeRepository) {
        this.documentTypeRepository = documentTypeRepository;
    }

    @Override
    public ResponseBase<List<DocumentTypeResponse>> getAll() {
        List<DocumentTypeResponse> documentTypes = documentTypeRepository.getAll().stream()
                .filter(DocumentType::isActive)
                .sorted(Comparator.comparing(DocumentType::getName))
                .map(DocumentTypeResponse::from)
                .toList();

        return ResponseBase.ok(documentTypes);
    }
}