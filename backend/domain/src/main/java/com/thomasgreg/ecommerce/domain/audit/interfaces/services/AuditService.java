package com.thomasgreg.ecommerce.domain.audit.interfaces.services;

import java.util.Map;

public interface AuditService {

    void register(short auditActionId, String entityName, Object entityId, Map<String, Object> newValues);

    void register(Integer userId, short auditActionId, String entityName, Object entityId, Map<String, Object> newValues);
}
