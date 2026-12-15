package com.koda.kodamovie.movie.exceptions;

public class InvalidMovieRequestException extends RuntimeException {

    public InvalidMovieRequestException(String message) {
        super(message);
    }
}
