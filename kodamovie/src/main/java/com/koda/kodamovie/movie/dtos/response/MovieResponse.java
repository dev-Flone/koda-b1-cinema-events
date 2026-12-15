package com.koda.kodamovie.movie.dtos.response;

import java.util.List;

import com.koda.kodamovie.category.models.Category;
import com.koda.kodamovie.movie.model.Movie;

public record MovieResponse(

        Long id,
        String name,
        List<String> categories) {

    public static MovieResponse from(Movie movie) {

        return new MovieResponse(
                movie.getId(),
                movie.getName(),
                movie.getCategories()
                        .stream()
                        .map(Category::getName)
                        .toList());
    }

}
