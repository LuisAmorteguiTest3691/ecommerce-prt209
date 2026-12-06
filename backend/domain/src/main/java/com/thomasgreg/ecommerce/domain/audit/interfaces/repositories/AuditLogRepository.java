package com.thomasgreg.ecommerce.domain.audit.interfaces.repositories;

import com.thomasgreg.ecommerce.domain.audit.entities.AuditLog;
import com.thomasgreg.ecommerce.domain.common.models.PagedResult;

public interface AuditLogRepository {

    AuditLog add(AuditLog auditLog);

    PagedResult<AuditLog> search(String entityName, Integer userId, int page, int size);
}
