package com.koda.kodamovie.exceptions;

import org.springframework.http.HttpStatus;

public class AttachmentException extends RuntimeException {
    public AttachmentException(HttpStatus status, String message) {
        super(message);
    }
}
