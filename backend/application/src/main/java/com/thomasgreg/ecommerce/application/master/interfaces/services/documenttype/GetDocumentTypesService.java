package com.thomasgreg.ecommerce.application.master.interfaces.services.documenttype;

import com.thomasgreg.ecommerce.application.master.dtos.response.documenttype.DocumentTypeResponse;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;

import java.util.List;

public interface GetDocumentTypesService {

    ResponseBase<List<DocumentTypeResponse>> getAll();
}