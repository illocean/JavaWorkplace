package com.myblog.web.api;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;

/** Error payload: a message and (for invalid input) a message per field. */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ApiErrorResponse(String message, Map<String, String> errors) {

    public ApiErrorResponse(String message) {
        this(message, null);
    }
}
