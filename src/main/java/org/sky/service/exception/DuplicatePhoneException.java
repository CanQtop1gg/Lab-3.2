package org.sky.service.exception;

public class DuplicatePhoneException extends Exception {
    public DuplicatePhoneException(String message) {
        super(message);
    }
}