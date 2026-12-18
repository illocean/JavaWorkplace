package com.myblog.dto;

import com.myblog.model.BlogRow;

import java.time.LocalDateTime;

public record BlogListItemDto(
        Integer id,
        String title,
        String description,
        Integer authorId,
        String authorName,
        Integer categoryId,
        String categoryName,
        LocalDateTime createdAt) {

    public static BlogListItemDto from(BlogRow row) {
        return new BlogListItemDto(
                row.getId(),
                row.getTitle(),
                row.getDescription(),
                row.getUserId(),
                row.getAuthorName(),
                row.getCategoryId(),
                row.getCategoryName(),
                row.getCreatedAt());
    }
}
