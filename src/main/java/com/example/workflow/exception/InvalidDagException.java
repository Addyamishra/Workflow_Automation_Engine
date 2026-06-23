package com.example.workflow.exception;

public class InvalidDagException extends RuntimeException {

    public InvalidDagException(String message) {
        super(message);
    }
}
