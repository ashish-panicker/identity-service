package com.example.identity.dto.response;


import java.time.LocalDateTime;

public record ApiResponse<T>(
        boolean success,
        T data,
        LocalDateTime timestamp
) {
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, data, LocalDateTime.now());
    }
}
