package com.koda.kodamovie.exceptions;

import org.springframework.http.HttpStatus;

import lombok.Getter;

@Getter
public class AttachmentException extends RuntimeException {

    private final HttpStatus status;

    public AttachmentException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }
}
