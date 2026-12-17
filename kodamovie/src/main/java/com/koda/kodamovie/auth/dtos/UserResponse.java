package com.koda.kodamovie.auth.dtos;

import java.util.Set;
import java.util.stream.Collectors;

import com.koda.kodamovie.auth.models.Role;
import com.koda.kodamovie.auth.models.User;

public record UserResponse(
        Long id,
        String name,
        String email,
        Set<String> roles) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRoles().stream().map(Role::getName).collect(Collectors.toSet()));
    }
}
