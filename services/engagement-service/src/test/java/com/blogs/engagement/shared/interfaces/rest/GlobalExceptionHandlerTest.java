package com.blogs.engagement.shared.interfaces.rest;

import com.blogs.common.web.ApiResponse;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.lang.reflect.Method;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handlesBadRequestAccessDeniedValidationAndGenericExceptions() throws Exception {
        ResponseEntity<ApiResponse<Void>> bad = handler.handleBadRequest(new IllegalArgumentException("bad input"));
        assertThat(bad.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(bad.getBody().message()).isEqualTo("bad input");

        ResponseEntity<ApiResponse<Void>> forbidden = handler.handleAccessDenied(new AccessDeniedException("denied"));
        assertThat(forbidden.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(forbidden.getBody().message()).isEqualTo("denied");

        ResponseEntity<ApiResponse<Void>> generic = handler.handleGeneric(new RuntimeException("boom"));
        assertThat(generic.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(generic.getBody().message()).isEqualTo("boom");

        Method dummy = GlobalExceptionHandlerTest.class.getDeclaredMethod("handlesBadRequestAccessDeniedValidationAndGenericExceptions");
        BeanPropertyBindingResult binding = new BeanPropertyBindingResult(new Object(), "req");
        binding.addError(new FieldError("req", "email", "must not be blank"));
        MethodArgumentNotValidException validationEx = new MethodArgumentNotValidException(new MethodParameter(dummy, -1), binding);
        ResponseEntity<ApiResponse<Void>> validation = handler.handleValidation(validationEx);
        assertThat(validation.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(validation.getBody().message()).contains("email: must not be blank");
    }
}
