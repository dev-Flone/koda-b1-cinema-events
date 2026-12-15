package com.koda.kodamovie.category.dtos.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCategoryRequest(

                @NotBlank(message = "Category name required") @Size(max = 100, message = "Category name cannot exceed 100 Characters") String name

) {

}
