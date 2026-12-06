package com.thomasgreg.ecommerce.domain.repositories.audit;

import com.thomasgreg.ecommerce.domain.entities.audit.AuditLog;
import com.thomasgreg.ecommerce.domain.models.PagedResult;

public interface AuditLogRepository {

    AuditLog add(AuditLog auditLog);

    PagedResult<AuditLog> search(String entityName, Integer userId, int page, int size);
}