package com.thomasgreg.ecommerce.application.master.dtos.response.documenttype;

import com.thomasgreg.ecommerce.domain.master.entities.DocumentType;

public record DocumentTypeResponse(Integer id, String code, String name) {

    public static DocumentTypeResponse from(DocumentType documentType) {
        return new DocumentTypeResponse(documentType.getId(), documentType.getCode(), documentType.getName());
    }
}