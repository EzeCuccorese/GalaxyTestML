package com.cuccorese.galaxy.config;

import java.util.Calendar;

import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.NoHandlerFoundException;

import com.cuccorese.galaxy.exceptions.ApiException;
import com.cuccorese.galaxy.util.errors.ErrorType;
import com.cuccorese.galaxy.util.errors.GeneralErrors;
import com.cuccorese.galaxy.util.errors.RestError;

/**
 * Provide centralized exception handling across all Controller.
 *
 * @author Ezequiel Cuccorese <ezequiel.cuccorese@gmail.com>
 *
 */
@ResponseBody
@ControllerAdvice
public class GlobalExceptionHandler {

    private final static Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(value = ApiException.class)
    protected ResponseEntity<RestError> handleApiError(ApiException ex, HttpServletRequest request) {

        logger.error("An API error has ocurred on {}", request.getRequestURI(), ex);

        ResponseStatus responseStatus = AnnotationUtils.findAnnotation(ex.getClass(), ResponseStatus.class);

        HttpStatus status = null;
        if (responseStatus != null) {
            status = responseStatus.value();
        } else {
            logger.error("No response status was specified in the exception");
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        RestError error = new RestError(status, ex.getErrorType().getErrorType(), ex.getDescription(),
                ex.getErrorType().getDescription(), Calendar.getInstance().getTime(), request.getPathInfo());

        return new ResponseEntity<RestError>(error, status);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    protected ResponseEntity<RestError> handleInvalidMessage(HttpMessageNotReadableException ex,
            HttpServletRequest request) {
        logger.error("An invalid message was detected for {}", request.getRequestURI(), ex);

        RestError error = new RestError(HttpStatus.BAD_REQUEST, ErrorType.GENERAL_ERROR, ex.getMessage(),
                "An invalid message was received", Calendar.getInstance().getTime(), request.getPathInfo());

        return new ResponseEntity<RestError>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = HttpMediaTypeNotSupportedException.class)
    protected ResponseEntity<RestError> handleMediaTypeNotSupported(HttpMediaTypeNotSupportedException ex,
            HttpServletRequest request) {
        logger.error("An message with a unsupported media type was received on {}", request.getRequestURI(), ex);
        RestError error = new RestError(HttpStatus.BAD_REQUEST, ErrorType.GENERAL_ERROR, ex.getMessage(),
                "The media type received is not supported", Calendar.getInstance().getTime(), request.getPathInfo());

        return new ResponseEntity<RestError>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = HttpRequestMethodNotSupportedException.class)
    protected ResponseEntity<RestError> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex,
            HttpServletRequest request) {
        logger.error("An unsupported method was received on {}", request.getRequestURI(), ex);
        RestError error = new RestError(HttpStatus.BAD_REQUEST, ErrorType.GENERAL_ERROR, ex.getMessage(),
                "Method not supported", Calendar.getInstance().getTime(), request.getPathInfo());

        return new ResponseEntity<RestError>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = BindException.class)
    protected ResponseEntity<RestError> handleBindingException(BindException ex, HttpServletRequest request) {
        logger.error("An binding error has occured on {}", request.getRequestURI(), ex);
        RestError error = new RestError(HttpStatus.BAD_REQUEST, ErrorType.GENERAL_ERROR, ex.getMessage(),
                "One of the values provided is not supported or has an invalid format",
                Calendar.getInstance().getTime(), request.getPathInfo());
        return new ResponseEntity<RestError>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = MethodArgumentNotValidException.class)
    protected ResponseEntity<RestError> handleArgumentNotValidException(MethodArgumentNotValidException ex,
            HttpServletRequest request) {
        logger.error("A rest argument is not valid {}", request.getRequestURI(), ex);
        RestError error = new RestError(HttpStatus.BAD_REQUEST, ErrorType.GENERAL_ERROR, ex.getMessage(),
                GeneralErrors.ARGUMENTOS_INVALIDOS.getDescription(), Calendar.getInstance().getTime(),
                request.getPathInfo());
        return new ResponseEntity<RestError>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<RestError> handle(Exception ex, HttpServletRequest request) {
        logger.error("An error has ocurred on {}", request.getRequestURI(), ex);
        RestError error = new RestError(HttpStatus.INTERNAL_SERVER_ERROR, ErrorType.GENERAL_ERROR,
                ex.getMessage() != null ? ex.getMessage() : "An unexpected error has ocurred",
                GeneralErrors.ARGUMENTOS_INVALIDOS.getDescription(), Calendar.getInstance().getTime(),
                request.getPathInfo());

        return new ResponseEntity<RestError>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(value = Exception.class)
    protected ResponseEntity<RestError> handleGeneralError(Exception ex, HttpServletRequest request) {
        logger.error("An error has ocurred on {}", request.getRequestURI(), ex);
        RestError error = new RestError(HttpStatus.INTERNAL_SERVER_ERROR, ErrorType.GENERAL_ERROR,
                ex.getMessage() != null ? ex.getMessage() : "An unexpected error has ocurred",
                GeneralErrors.ARGUMENTOS_INVALIDOS.getDescription(), Calendar.getInstance().getTime(),
                request.getPathInfo());

        return new ResponseEntity<RestError>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }

}
