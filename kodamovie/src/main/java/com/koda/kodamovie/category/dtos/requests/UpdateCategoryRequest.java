package com.koda.kodamovie.category.dtos.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateCategoryRequest(

        @NotBlank(message = "Category name is required") @Size(max = 100, message = "Category name cannot exceed 100 characters") String name

) {

}
