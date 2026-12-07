package com.thomasgreg.ecommerce.api.filters;

import com.thomasgreg.ecommerce.domain.common.entities.ResponseBase;
import com.thomasgreg.ecommerce.domain.common.exceptions.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionFilter {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionFilter.class);

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ResponseBase<Object>> handleBusiness(BusinessException exception) {
        return buildResponse(exception.getMessage(), 400);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ResponseBase<Object>> handleUnreadableBody(HttpMessageNotReadableException exception) {
        return buildResponse("El cuerpo de la petición no tiene un formato JSON válido", 400);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ResponseBase<Object>> handleTypeMismatch(MethodArgumentTypeMismatchException exception) {
        return buildResponse("El valor del parámetro '" + exception.getName() + "' no es válido", 400);
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<ResponseBase<Object>> handleBind(BindException exception) {
        String field = exception.getFieldError() != null ? exception.getFieldError().getField() : "";
        return buildResponse("El valor del parámetro '" + field + "' no es válido", 400);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ResponseBase<Object>> handleUnexpected(Exception exception) {
        if (exception instanceof ErrorResponse errorResponse) {
            return buildResponse(errorResponse.getBody().getDetail(), errorResponse.getStatusCode().value());
        }

        log.error("Error no controlado", exception);
        return buildResponse("Ocurrió un error inesperado, intenta nuevamente", 500);
    }

    private ResponseEntity<ResponseBase<Object>> buildResponse(String message, int statusCode) {
        return ResponseEntity.status(statusCode).body(ResponseBase.fail(message, statusCode));
    }
}
