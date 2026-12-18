package com.myblog.web.ui.view;

public record BlogCardVm(
        int id,
        String title,
        String shortDescription,
        String authorName,
        String categoryName,
        String dateLabel) {
}
