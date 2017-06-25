package com.cuccorese.galaxy.util.errors;

/**
 * This enum describe the errors for applications exceptions. The nomenclature
 * is the first letter of each word and a number that continue with the
 * numbering.
 *
 * @author Ezequiel Cuccorese
 *
 */
public enum GeneralErrors implements ApiError {

    // Described a general errors
    ERROR_INESPERADO(ErrorType.GENERAL_ERROR, "Ocurrio un error inesperado"),
    ARGUMENTOS_INVALIDOS(ErrorType.GENERAL_ERROR, "Los argumentos del metodo no son validos."),
    // Described a business errors
    FULL_GALAXY(ErrorType.BUSINESS_ERROR, "En la galaxy suno entran 3 planets y esta llena."),
    MISSING_PLANETS(ErrorType.BUSINESS_ERROR, "En la galaxy suno entran 3 planets y esta llena.");

    private ErrorType tipoError;

    private String descripcion;

    private GeneralErrors(ErrorType tipoError, String descripcion) {
        this.tipoError = tipoError;
        this.descripcion = descripcion;
    }

    @Override
    public String getDescription() {
        return descripcion;
    }

    @Override
    public ErrorType getErrorType() {
        return tipoError;
    }

}
