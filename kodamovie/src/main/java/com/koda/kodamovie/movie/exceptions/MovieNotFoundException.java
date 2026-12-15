package com.koda.kodamovie.movie.exceptions;

import com.koda.kodamovie.ticket.exceptions.ResourceNotFoundException;

public class MovieNotFoundException extends ResourceNotFoundException {

    public MovieNotFoundException(long id) {
        super("Movie with ID: " + id + " was not found");
    }

}
