package com.ziplink.service;

import com.ziplink.dto.ShortenRequest;
import com.ziplink.dto.UrlResponse;
import com.ziplink.entity.Url;
import com.ziplink.exception.AliasAlreadyExistsException;
import com.ziplink.exception.UrlExpiredException;
import com.ziplink.exception.UrlNotFoundException;
import com.ziplink.repository.UrlRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class UrlService {

    private static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final int CODE_LENGTH = 6;

    private final UrlRepository urlRepository;
    private final String baseUrl;
    private final SecureRandom random = new SecureRandom();

    public UrlService(UrlRepository urlRepository, @Value("${app.base-url}") String baseUrl) {
        this.urlRepository = urlRepository;
        this.baseUrl = baseUrl;
    }

    public UrlResponse shorten(ShortenRequest request) {
        String code = resolveCode(request.customAlias());
        LocalDateTime expiresAt = request.expiresInDays() == null
                ? null
                : LocalDateTime.now().plusDays(request.expiresInDays());
        Url saved = urlRepository.save(new Url(request.url(), code, expiresAt));
        return toResponse(saved);
    }

    @Transactional
    public String getOriginalUrl(String shortCode) {
        Url url = findByCode(shortCode);
        if (url.isExpired()) {
            throw new UrlExpiredException(shortCode);
        }
        urlRepository.incrementClickCount(shortCode);
        return url.getOriginalUrl();
    }

    public List<UrlResponse> getAll() {
        return urlRepository.findAll().stream().map(this::toResponse).toList();
    }

    public UrlResponse getStats(String shortCode) {
        return toResponse(findByCode(shortCode));
    }

    @Transactional
    public void delete(String shortCode) {
        urlRepository.delete(findByCode(shortCode));
    }

    private Url findByCode(String shortCode) {
        return urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException(shortCode));
    }

    private String resolveCode(String customAlias) {
        if (customAlias == null || customAlias.isBlank()) {
            return generateUniqueCode();
        }
        if (urlRepository.existsByShortCode(customAlias)) {
            throw new AliasAlreadyExistsException(customAlias);
        }
        return customAlias;
    }

    private String generateUniqueCode() {
        String code;
        do {
            code = randomCode();
        } while (urlRepository.existsByShortCode(code));
        return code;
    }

    private String randomCode() {
        StringBuilder sb = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            sb.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        return sb.toString();
    }

    private UrlResponse toResponse(Url url) {
        return new UrlResponse(
                url.getShortCode(),
                baseUrl + "/" + url.getShortCode(),
                url.getOriginalUrl(),
                url.getClickCount(),
                url.getCreatedAt(),
                url.getExpiresAt());
    }
}
