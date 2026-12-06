package com.thomasgreg.ecommerce.domain.audit.repositories;

import com.thomasgreg.ecommerce.domain.audit.entities.AuditLog;
import com.thomasgreg.ecommerce.domain.common.models.PagedResult;

/**
 * No hereda de BaseRepository: la auditoría solo se inserta y se consulta, nunca se edita ni se borra.
 */
public interface AuditLogRepository {

    AuditLog add(AuditLog auditLog);

    PagedResult<AuditLog> search(String entityName, Integer userId, int page, int size);
}
