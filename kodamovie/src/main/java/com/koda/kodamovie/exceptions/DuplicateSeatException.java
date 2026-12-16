package com.koda.kodamovie.exceptions;

public class DuplicateSeatException extends RuntimeException {

    public DuplicateSeatException(String message) {
        super(message);
    }

    public DuplicateSeatException(String message, Throwable cause) {
        super(message, cause);
    }
}
