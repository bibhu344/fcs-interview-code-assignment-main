package com.fulfilment.application.monolith.fulfilments;

public class FulfilmentValidationException
        extends RuntimeException {

    public FulfilmentValidationException(String message) {
        super(message);
    }
}