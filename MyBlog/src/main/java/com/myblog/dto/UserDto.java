package com.myblog.dto;

import com.myblog.model.UserRow;

public record UserDto(
        Integer id,
        String name,
        String email,
        Integer statusId,
        String statusName,
        int blogCount) {

    public static UserDto from(UserRow row) {
        return new UserDto(
                row.getId(),
                row.getName(),
                row.getEmail(),
                row.getStatusId(),
                row.getStatusName(),
                row.getBlogCount() == null ? 0 : row.getBlogCount());
    }
}
