package com.thomasgreg.ecommerce.api.validation.common;

import java.util.List;
import java.util.Map;

public class RequestValidationException extends RuntimeException {

    private final Map<String, List<String>> errors;

    public RequestValidationException(Map<String, List<String>> errors) {
        super("Uno o más campos presentan error.");
        this.errors = errors;
    }

    public Map<String, List<String>> getErrors() {
        return errors;
    }
}