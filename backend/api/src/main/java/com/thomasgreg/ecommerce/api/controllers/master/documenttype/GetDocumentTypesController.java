package com.thomasgreg.ecommerce.api.controllers.master.documenttype;

import com.thomasgreg.ecommerce.application.master.dtos.response.documenttype.DocumentTypeResponse;
import com.thomasgreg.ecommerce.application.master.interfaces.services.documenttype.GetDocumentTypesService;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/master/document-types")
@Tag(name = "Datos maestros")
public class GetDocumentTypesController {

    private final GetDocumentTypesService getDocumentTypesService;

    public GetDocumentTypesController(GetDocumentTypesService getDocumentTypesService) {
        this.getDocumentTypesService = getDocumentTypesService;
    }

    @GetMapping
    public ResponseEntity<ResponseBase<List<DocumentTypeResponse>>> getAll() {
        ResponseBase<List<DocumentTypeResponse>> response = getDocumentTypesService.getAll();
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}