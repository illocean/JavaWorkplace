package com.myblog.dto;

import java.util.List;

public record PageResponse<T>(List<T> items, int page, int totalPages, long totalItems) {

    public static <T> PageResponse<T> of(List<T> items, int page, long totalItems, int pageSize) {
        int totalPages = totalItems <= 0 ? 0 : (int) ((totalItems + pageSize - 1) / pageSize);
        return new PageResponse<>(items, page, totalPages, totalItems);
    }
}
