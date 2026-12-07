package com.thomasgreg.ecommerce.application.audit.interfaces.services;

import com.thomasgreg.ecommerce.application.audit.dtos.request.AuditLogSearchRequest;
import com.thomasgreg.ecommerce.application.audit.dtos.response.AuditLogResponse;
import com.thomasgreg.ecommerce.application.common.dtos.response.PagedResponse;
import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;

public interface GetAuditLogsService {

    ResponseBase<PagedResponse<AuditLogResponse>> search(AuditLogSearchRequest request);
}
