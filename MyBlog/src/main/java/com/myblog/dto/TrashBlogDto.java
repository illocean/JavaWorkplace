package com.myblog.dto;

import com.myblog.model.BlogRow;

import java.time.LocalDateTime;

public record TrashBlogDto(Integer id, String title, Integer authorId, String authorName, LocalDateTime deletedAt) {

    public static TrashBlogDto from(BlogRow row) {
        return new TrashBlogDto(row.getId(), row.getTitle(), row.getUserId(), row.getAuthorName(), row.getDeletedAt());
    }
}
