package com.fulfilment.application.monolith.fulfilments;

public class FulfilmentNotFoundException
        extends RuntimeException {

    public FulfilmentNotFoundException(String message) {
        super(message);
    }
}