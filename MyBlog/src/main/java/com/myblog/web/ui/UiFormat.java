package com.myblog.web.ui;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Formatting helpers shared by the server rendered pages. */
public final class UiFormat {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH);

    private UiFormat() {
    }

    public static String date(LocalDateTime value) {
        return value == null ? "" : DATE_FORMAT.format(value);
    }

    public static String timeAgo(LocalDateTime value) {
        if (value == null) {
            return "";
        }
        long seconds = Duration.between(value, LocalDateTime.now()).getSeconds();
        if (seconds < 60) {
            return "just now";
        }
        long minutes = seconds / 60;
        if (minutes < 60) {
            return plural(minutes, "minute");
        }
        long hours = minutes / 60;
        if (hours < 24) {
            return plural(hours, "hour");
        }
        long days = hours / 24;
        if (days < 30) {
            return plural(days, "day");
        }
        long months = days / 30;
        if (months < 12) {
            return plural(months, "month");
        }
        return plural(months / 12, "year");
    }

    /** Cuts text to about maxLength characters and ends it with an ellipsis. */
    public static String shortText(String text, int maxLength) {
        if (text == null) {
            return "";
        }
        String trimmed = text.trim();
        if (trimmed.length() <= maxLength) {
            return trimmed;
        }
        return trimmed.substring(0, maxLength - 1).stripTrailing() + "\u2026";
    }

    public static String blogCountLabel(int count) {
        return count + (count == 1 ? " post" : " posts");
    }

    private static String plural(long amount, String unit) {
        return amount + " " + unit + (amount == 1 ? " ago" : "s ago");
    }
}
