package com.cuccorese.galaxy.config;

import com.cuccorese.galaxy.exceptions.ApiException;
import com.cuccorese.galaxy.exceptions.DayNotFoundException;
import com.cuccorese.galaxy.util.errors.GeneralErrors;
import com.cuccorese.galaxy.util.errors.RestError;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {

    @Mock
    private Messages messages;

    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private GlobalExceptionHandler exceptionHandler;

    @BeforeEach
    void setUp() {
        when(messages.get(anyString())).thenAnswer(i -> i.getArgument(0));
        when(request.getRequestURI()).thenReturn("/api/test");
        when(request.getPathInfo()).thenReturn("/api/test");
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    static class CustomAnnotatedApiException extends ApiException {
        public CustomAnnotatedApiException() {
            super(GeneralErrors.NOTFOUND_DAY, null);
        }
    }

    @Test
    void testHandleApiError_WithResponseStatusAnnotation() {
        CustomAnnotatedApiException ex = new CustomAnnotatedApiException();
        ResponseEntity<RestError> response = exceptionHandler.handleApiError(ex, request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void testHandleApiError_WithoutResponseStatusAnnotation() {
        DayNotFoundException ex = new DayNotFoundException();
        ResponseEntity<RestError> response = exceptionHandler.handleApiError(ex, request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void testHandleInvalidMessage() {
        HttpMessageNotReadableException ex = new HttpMessageNotReadableException("Invalid JSON", (org.springframework.http.HttpInputMessage) null);
        ResponseEntity<RestError> response = exceptionHandler.handleInvalidMessage(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void testHandleMediaTypeNotSupported() {
        HttpMediaTypeNotSupportedException ex = new HttpMediaTypeNotSupportedException("Unsupported media type");
        ResponseEntity<RestError> response = exceptionHandler.handleMediaTypeNotSupported(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void testHandleMethodNotSupported() {
        HttpRequestMethodNotSupportedException ex = new HttpRequestMethodNotSupportedException("POST");
        ResponseEntity<RestError> response = exceptionHandler.handleMethodNotSupported(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void testHandleBindingException() {
        BindException ex = new BindException(new org.springframework.validation.BeanPropertyBindingResult(new Object(), "target"));
        ResponseEntity<RestError> response = exceptionHandler.handleBindingException(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void testHandleArgumentNotValidException() throws NoSuchMethodException {
        Method method = GlobalExceptionHandlerTest.class.getDeclaredMethod("testHandleArgumentNotValidException");
        MethodParameter parameter = new MethodParameter(method, -1);
        BindingResult bindingResult = mock(BindingResult.class);
        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(parameter, bindingResult);
        ResponseEntity<RestError> response = exceptionHandler.handleArgumentNotValidException(ex, request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void testHandleNoHandlerFoundException() {
        NoHandlerFoundException ex = new NoHandlerFoundException("GET", "/api/invalid", null);
        ResponseEntity<RestError> response = exceptionHandler.handle(ex, request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void testHandleNoHandlerFoundException_NullMessage() {
        NoHandlerFoundException ex = new NoHandlerFoundException("GET", "/api/invalid", null) {
            @Override
            public String getMessage() {
                return null;
            }
        };
        ResponseEntity<RestError> response = exceptionHandler.handle(ex, request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void testHandleGeneralError_WithExceptionMessage() {
        Exception ex = new Exception("General Failure");
        ResponseEntity<RestError> response = exceptionHandler.handleGeneralError(ex, request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void testHandleGeneralError_WithNullMessage() {
        Exception ex = new Exception((String) null);
        ResponseEntity<RestError> response = exceptionHandler.handleGeneralError(ex, request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
    }
}
