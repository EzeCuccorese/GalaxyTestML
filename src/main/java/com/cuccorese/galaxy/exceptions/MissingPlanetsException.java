package com.cuccorese.galaxy.exceptions;

import com.cuccorese.galaxy.util.errors.GeneralErrors;

/**
 * Throws the exception when missing planets in the galaxy
 *
 * @author Ezequiel Cuccorese
 *
 */
public class MissingPlanetsException extends ApiException {

    private static final long serialVersionUID = 8765473371326441297L;

    public MissingPlanetsException() {
        super(GeneralErrors.MISSING_PLANETS, null);
    }
}
