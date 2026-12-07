package com.thomasgreg.ecommerce.api.controllers.audit;

import com.thomasgreg.ecommerce.application.audit.dtos.request.AuditLogSearchRequest;
import com.thomasgreg.ecommerce.application.audit.dtos.response.AuditLogResponse;
import com.thomasgreg.ecommerce.application.audit.interfaces.services.GetAuditLogsService;
import com.thomasgreg.ecommerce.application.common.dtos.response.PagedResponse;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/audit/logs")
@Tag(name = "Auditoría")
public class GetAuditLogsController {

    private final GetAuditLogsService getAuditLogsService;

    public GetAuditLogsController(GetAuditLogsService getAuditLogsService) {
        this.getAuditLogsService = getAuditLogsService;
    }

    @GetMapping
    public ResponseEntity<ResponseBase<PagedResponse<AuditLogResponse>>> search(
            @ParameterObject @ModelAttribute AuditLogSearchRequest request) {
        ResponseBase<PagedResponse<AuditLogResponse>> response = getAuditLogsService.search(request);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}
