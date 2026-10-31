package com.ziplink.dto;

public record ShortenRequest(String url, String customAlias, Integer expiresInDays) {
}
