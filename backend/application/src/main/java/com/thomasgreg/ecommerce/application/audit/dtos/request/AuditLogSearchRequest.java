package com.thomasgreg.ecommerce.application.audit.dtos.request;

public record AuditLogSearchRequest(String entityName, Integer userId, Integer page, Integer size) {
}
