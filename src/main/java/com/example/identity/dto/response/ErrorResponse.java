package com.example.identity.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public record ErrorResponse(
        boolean success,
        String errorCode,
        String message,
        List<String> details,
        LocalDateTime timestamp
) {
    public static ErrorResponse of(
            String errorCode,
            String message,
            List<String> details
    ) {
        return new ErrorResponse(
                false,
                errorCode,
                message,
                details,
                LocalDateTime.now()
        );
    }
}