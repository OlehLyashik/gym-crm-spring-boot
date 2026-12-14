package com.epam.gym.exception;

import com.epam.gym.dto.response.ErrorResponse;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    private static void assertResponse(HttpStatus status, String message, ResponseEntity<ErrorResponse> response) {
        assertEquals(status, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(message, response.getBody().message());
    }

    @Test
    void domainExceptions_shouldMapToStatuses() {
        assertResponse(HttpStatus.UNAUTHORIZED, "a", handler.handleAuthentication(new AuthenticationException("a")));
        assertResponse(HttpStatus.FORBIDDEN, "b", handler.handleAccessDenied(new AccessDeniedException("b")));
        assertResponse(HttpStatus.NOT_FOUND, "c", handler.handleNotFound(new EntityNotFoundException("c")));
        assertResponse(HttpStatus.BAD_REQUEST, "d", handler.handleBusinessValidation(new ValidationException("d")));
    }

    @Test
    void invalidBody_shouldListFieldMessages() {
        BeanPropertyBindingResult result = new BeanPropertyBindingResult(new Object(), "request");
        result.addError(new FieldError("request", "name", "Name is required"));
        MethodArgumentNotValidException ex =
                new MethodArgumentNotValidException(mock(MethodParameter.class), result);

        assertResponse(HttpStatus.BAD_REQUEST, "Name is required", handler.handleMethodArgumentNotValid(ex));
    }

    @Test
    void webExceptions_shouldMapToStatuses() {
        assertResponse(HttpStatus.BAD_REQUEST, "Malformed request or invalid parameter",
                handler.handleBadRequest(new IllegalArgumentException()));
        assertResponse(HttpStatus.METHOD_NOT_ALLOWED, "HTTP method not supported",
                handler.handleMethodNotSupported(new HttpRequestMethodNotSupportedException("DELETE")));
        assertResponse(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Unsupported media type",
                handler.handleMediaTypeNotSupported(new HttpMediaTypeNotSupportedException("text")));
        assertResponse(HttpStatus.NOT_FOUND, "Resource not found",
                handler.handleNoResource(new NoResourceFoundException(HttpMethod.GET, "missing")));
        assertResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error",
                handler.handleGeneric(new RuntimeException("boom")));
    }
}
