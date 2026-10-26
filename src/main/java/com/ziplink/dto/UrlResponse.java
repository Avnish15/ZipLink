package com.ziplink.dto;

public record UrlResponse(String shortCode, String shortUrl, String originalUrl, long clickCount) {
}
