package com.myblog.dto;

import com.myblog.model.UserRow;

import java.time.LocalDateTime;

public record TrashUserDto(Integer id, String name, String email, LocalDateTime deletedAt) {

    public static TrashUserDto from(UserRow row) {
        return new TrashUserDto(row.getId(), row.getName(), row.getEmail(), row.getDeletedAt());
    }
}
