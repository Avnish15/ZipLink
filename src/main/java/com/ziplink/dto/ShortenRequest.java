package com.ziplink.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import org.hibernate.validator.constraints.URL;

public record ShortenRequest(
        @NotBlank(message = "URL is required")
        @URL(message = "URL must be valid")
        String url,

        @Pattern(regexp = "^[a-zA-Z0-9_-]{3,30}$", message = "Alias must be 3-30 letters, digits, '-' or '_'")
        String customAlias,

        @Positive(message = "Expiry days must be positive")
        Integer expiresInDays) {
}
