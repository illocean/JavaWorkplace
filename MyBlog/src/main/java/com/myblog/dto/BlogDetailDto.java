package com.myblog.dto;

import java.time.LocalDateTime;
import java.util.List;

public record BlogDetailDto(
        Integer id,
        String title,
        String description,
        String body,
        Integer authorId,
        String authorName,
        Integer categoryId,
        String categoryName,
        List<TagDto> tags,
        LocalDateTime createdAt) {
}
