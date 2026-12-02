package com.orderfulfillment.exception;

/** The request is well-formed JSON but asks for something that can never be valid (HTTP 400). */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
