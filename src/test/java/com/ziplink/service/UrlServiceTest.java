package com.ziplink.service;

import com.ziplink.dto.ShortenRequest;
import com.ziplink.dto.UrlResponse;
import com.ziplink.entity.Url;
import com.ziplink.exception.AliasAlreadyExistsException;
import com.ziplink.exception.UrlExpiredException;
import com.ziplink.exception.UrlNotFoundException;
import com.ziplink.repository.UrlRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UrlServiceTest {

    private static final String BASE_URL = "http://localhost:8080";

    @Mock
    private UrlRepository urlRepository;

    private UrlService urlService;

    @BeforeEach
    void setUp() {
        urlService = new UrlService(urlRepository, BASE_URL);
    }

    @Test
    void shortenGeneratesSixCharacterCode() {
        when(urlRepository.existsByShortCode(anyString())).thenReturn(false);
        when(urlRepository.save(any(Url.class))).thenAnswer(inv -> inv.getArgument(0));

        UrlResponse response = urlService.shorten(new ShortenRequest("https://example.com", null, null));

        assertThat(response.shortCode()).matches("[A-Za-z0-9]{6}");
        assertThat(response.shortUrl()).isEqualTo(BASE_URL + "/" + response.shortCode());
        assertThat(response.originalUrl()).isEqualTo("https://example.com");
        assertThat(response.expiresAt()).isNull();
    }

    @Test
    void shortenRetriesWhenCodeAlreadyExists() {
        when(urlRepository.existsByShortCode(anyString())).thenReturn(true, false);
        when(urlRepository.save(any(Url.class))).thenAnswer(inv -> inv.getArgument(0));

        urlService.shorten(new ShortenRequest("https://example.com", null, null));

        verify(urlRepository, times(2)).existsByShortCode(anyString());
    }

    @Test
    void shortenUsesCustomAlias() {
        when(urlRepository.existsByShortCode("my-link")).thenReturn(false);
        when(urlRepository.save(any(Url.class))).thenAnswer(inv -> inv.getArgument(0));

        UrlResponse response = urlService.shorten(new ShortenRequest("https://example.com", "my-link", null));

        assertThat(response.shortCode()).isEqualTo("my-link");
    }

    @Test
    void shortenFailsWhenAliasTaken() {
        when(urlRepository.existsByShortCode("my-link")).thenReturn(true);

        assertThatThrownBy(() -> urlService.shorten(new ShortenRequest("https://example.com", "my-link", null)))
                .isInstanceOf(AliasAlreadyExistsException.class);
        verify(urlRepository, never()).save(any());
    }

    @Test
    void shortenSetsExpiry() {
        when(urlRepository.existsByShortCode(anyString())).thenReturn(false);
        when(urlRepository.save(any(Url.class))).thenAnswer(inv -> inv.getArgument(0));

        UrlResponse response = urlService.shorten(new ShortenRequest("https://example.com", null, 7));

        assertThat(response.expiresAt()).isAfter(LocalDateTime.now().plusDays(6));
    }

    @Test
    void getOriginalUrlIncrementsClickCount() {
        when(urlRepository.findByShortCode("abc123"))
                .thenReturn(Optional.of(new Url("https://example.com", "abc123", null)));

        String result = urlService.getOriginalUrl("abc123");

        assertThat(result).isEqualTo("https://example.com");
        verify(urlRepository).incrementClickCount("abc123");
    }

    @Test
    void getOriginalUrlFailsWhenNotFound() {
        when(urlRepository.findByShortCode("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> urlService.getOriginalUrl("missing"))
                .isInstanceOf(UrlNotFoundException.class);
    }

    @Test
    void getOriginalUrlFailsWhenExpired() {
        Url expired = new Url("https://example.com", "abc123", LocalDateTime.now().minusDays(1));
        when(urlRepository.findByShortCode("abc123")).thenReturn(Optional.of(expired));

        assertThatThrownBy(() -> urlService.getOriginalUrl("abc123"))
                .isInstanceOf(UrlExpiredException.class);
        verify(urlRepository, never()).incrementClickCount(anyString());
    }

    @Test
    void getAllReturnsEveryUrl() {
        when(urlRepository.findAll()).thenReturn(List.of(
                new Url("https://a.com", "aaa111", null),
                new Url("https://b.com", "bbb222", null)));

        assertThat(urlService.getAll()).hasSize(2);
    }

    @Test
    void deleteRemovesUrl() {
        Url url = new Url("https://example.com", "abc123", null);
        when(urlRepository.findByShortCode("abc123")).thenReturn(Optional.of(url));

        urlService.delete("abc123");

        verify(urlRepository).delete(url);
    }
}
