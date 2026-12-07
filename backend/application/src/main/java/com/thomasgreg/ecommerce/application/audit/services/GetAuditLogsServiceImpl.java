package com.thomasgreg.ecommerce.application.audit.services;

import com.thomasgreg.ecommerce.application.audit.dtos.request.AuditLogSearchRequest;
import com.thomasgreg.ecommerce.application.audit.dtos.response.AuditLogResponse;
import com.thomasgreg.ecommerce.application.audit.interfaces.services.GetAuditLogsService;
import com.thomasgreg.ecommerce.application.common.dtos.response.PagedResponse;
import com.thomasgreg.ecommerce.domain.audit.interfaces.repositories.AuditLogRepository;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;

public class GetAuditLogsServiceImpl implements GetAuditLogsService {

    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;

    private final AuditLogRepository auditLogRepository;

    public GetAuditLogsServiceImpl(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Override
    public ResponseBase<PagedResponse<AuditLogResponse>> search(AuditLogSearchRequest request) {
        int page = request.page() == null || request.page() < 0 ? 0 : request.page();
        int size = request.size() == null || request.size() <= 0 ? DEFAULT_PAGE_SIZE : Math.min(request.size(), MAX_PAGE_SIZE);

        return ResponseBase.ok(PagedResponse.from(
                auditLogRepository.search(request.entityName(), request.userId(), page, size),
                AuditLogResponse::from));
    }
}
