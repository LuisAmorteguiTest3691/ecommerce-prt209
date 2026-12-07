package com.thomasgreg.ecommerce.api.validation.common;

import am.ik.yavi.core.ConstraintViolation;
import am.ik.yavi.core.Validator;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public abstract class AbstractValidator<T> {

    private final Class<T> type;
    private final Validator<T> validator;

    protected AbstractValidator(Class<T> type, Validator<T> validator) {
        this.type = type;
        this.validator = validator;
    }

    public boolean supports(Object request) {
        return type.isInstance(request);
    }

    public Map<String, List<String>> validate(Object request) {
        return validator.validate(type.cast(request)).stream()
                .collect(Collectors.groupingBy(
                        ConstraintViolation::name,
                        LinkedHashMap::new,
                        Collectors.mapping(ConstraintViolation::message, Collectors.toList())));
    }
}