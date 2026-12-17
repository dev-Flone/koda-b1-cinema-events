package com.koda.kodamovie.auth.dtos;

public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        UserResponse user) {

}
