package com.koda.kodamovie.studio.dtos;

public record StudioResponse(

        Long id,
        String name,
        Integer capacity,
        Long cinemaId,
        String cinemaName) {

}
