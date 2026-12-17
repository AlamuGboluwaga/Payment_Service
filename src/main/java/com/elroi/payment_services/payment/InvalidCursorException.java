package com.elroi.payment_services.payment;

public class InvalidCursorException extends RuntimeException {

    public InvalidCursorException() {
        super("Cursor must be a valid payment cursor");
    }
}
