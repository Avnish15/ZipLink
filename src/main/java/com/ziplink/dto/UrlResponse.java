package com.ziplink.dto;

import java.time.LocalDateTime;

public record UrlResponse(
        String shortCode,
        String shortUrl,
        String originalUrl,
        long clickCount,
        LocalDateTime createdAt,
        LocalDateTime expiresAt) {
}
