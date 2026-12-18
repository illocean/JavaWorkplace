package com.myblog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record BlogRequest(
        @NotNull(message = "Author is required")
        Integer userId,

        Integer categoryId,

        @NotBlank(message = "Title is required")
        @Size(max = 255, message = "Title must be at most 255 characters")
        String title,

        @Size(max = 255, message = "Description must be at most 255 characters")
        String description,

        @NotBlank(message = "Body is required")
        String body,

        List<Integer> tagIds) {
}
