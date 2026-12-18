package com.myblog.dto;

import com.myblog.model.CommentRow;

import java.time.LocalDateTime;

public record CommentDto(
        Integer id,
        Integer blogId,
        Integer userId,
        String userName,
        String body,
        LocalDateTime createdAt) {

    public static CommentDto from(CommentRow row) {
        return new CommentDto(
                row.getId(),
                row.getBlogId(),
                row.getUserId(),
                row.getUserName(),
                row.getBody(),
                row.getCreatedAt());
    }
}
