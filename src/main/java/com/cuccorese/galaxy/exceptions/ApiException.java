package com.cuccorese.galaxy.exceptions;

import com.cuccorese.galaxy.util.errors.ApiError;

/**
 * Api exception for cath all errors for the front client.
 *
 * @author Ezequiel Cuccorese <ezequiel.cuccorese@gmail.com>
 *
 */
public class ApiException extends Exception {

    private static final long serialVersionUID = 1104306672939965560L;

    private final ApiError errorType;

    private final String description;

    public ApiException(ApiError apiError, Throwable cause) {
        super(buildErrorMessage(apiError), cause);
        this.errorType = apiError;
        this.description = apiError.getDescription();
    }

    private static String buildErrorMessage(ApiError error) {
        return new StringBuilder().append(error.getErrorType()).append(" : ").append(error.getDescription()).toString();
    }

    /**
     * @return the errorType
     */
    public ApiError getErrorType() {
        return errorType;
    }

    /**
     * @return the description
     */
    public String getDescription() {
        return description;
    }
}
