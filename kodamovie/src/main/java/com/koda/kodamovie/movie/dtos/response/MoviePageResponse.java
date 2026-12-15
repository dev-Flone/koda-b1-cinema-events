package com.koda.kodamovie.movie.dtos.response;

import java.util.List;

public record MoviePageResponse(

        List<MovieResponse> items,
        Long nextCursor) {

}
