package com.cuccorese.galaxy.util.errors;

import java.io.IOException;

import org.springframework.http.HttpStatus;

import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.SerializationContext;

/**
 * Serialize {@link HttpStatus} using value instead of name.
 *
 * @author Ezequiel
 *
 */
public class HttpStatusCodeSerializer extends ValueSerializer<HttpStatus> {

    @Override
    public void serialize(HttpStatus value, JsonGenerator generator, SerializationContext ctxt) {
        generator.writeNumber(value.value());
    }
}
