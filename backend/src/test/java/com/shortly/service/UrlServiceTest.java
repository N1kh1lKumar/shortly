package com.shortly.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;

import java.util.Optional;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.shortly.dto.ShortenRequest;
import com.shortly.dto.ShortenResponse;
import com.shortly.entity.UrlMapping;
import com.shortly.exception.UrlNotFoundException;
import com.shortly.repository.UrlRepository;

@ExtendWith(MockitoExtension.class)
class UrlServiceTest {

    @Mock
    private UrlRepository repository;

    @Mock
    private ShortCodeGenerator generator;

    private UrlService service;

    @BeforeEach
    void setUp() {
        service = new UrlService(repository, generator, "https://shortly.test/");
    }

    @Test
    void shortensAndSavesNewUrl() {
        ShortenRequest request = new ShortenRequest("https://example.com/path");
        UrlMapping saved = mapping("abc123", request.longUrl());
        when(repository.findByLongUrl(request.longUrl())).thenReturn(Optional.empty());
        when(generator.generate(anyInt(), anyString(), any())).thenReturn("abc123");
        when(repository.existsByShortCode("abc123")).thenReturn(false);
        when(repository.save(any(UrlMapping.class))).thenReturn(saved);

        ShortenResponse response = service.shortenUrl(request);

        assertEquals("https://shortly.test/abc123", response.shortUrl());
        verify(repository).save(any(UrlMapping.class));
    }

    @Test
    void reusesExistingShortUrl() {
        UrlMapping existing = mapping("abc123", "https://example.com");
        when(repository.findByLongUrl("https://example.com")).thenReturn(Optional.of(existing));

        ShortenResponse response = service.shortenUrl(new ShortenRequest("https://example.com"));

        assertEquals("https://shortly.test/abc123", response.shortUrl());
        verify(repository, never()).save(any(UrlMapping.class));
    }

    @Test
    void createsUrlWithCustomCode() {
        ShortenRequest request = new ShortenRequest("https://example.com", "my-link");
        UrlMapping saved = mapping("my-link", request.longUrl());
        when(repository.findByLongUrl(request.longUrl())).thenReturn(Optional.empty());
        when(repository.existsByShortCode("my-link")).thenReturn(false);
        when(repository.save(any(UrlMapping.class))).thenReturn(saved);

        ShortenResponse response = service.shortenUrl(request);

        assertEquals("https://shortly.test/my-link", response.shortUrl());
        verify(repository, times(1)).save(any(UrlMapping.class));
    }

    @Test
    void rejectsUnavailableCustomCode() {
        ShortenRequest request = new ShortenRequest("https://example.com", "taken");
        when(repository.findByLongUrl(request.longUrl())).thenReturn(Optional.empty());
        when(repository.existsByShortCode("taken")).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> service.shortenUrl(request));
    }

    @Test
    void rejectsInvalidCustomCodeFormat() {
        ShortenRequest request = new ShortenRequest("https://example.com", "bad code");
        when(repository.findByLongUrl(request.longUrl())).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> service.shortenUrl(request));
    }

    @Test
    void rejectsBlankAndUnsupportedUrls() {
        assertThrows(IllegalArgumentException.class,
                () -> service.shortenUrl(new ShortenRequest("  ")));
        assertThrows(IllegalArgumentException.class,
                () -> service.shortenUrl(new ShortenRequest("ftp://example.com")));
        assertThrows(IllegalArgumentException.class,
                () -> service.shortenUrl(new ShortenRequest("not-a-url")));
    }

    @Test
    void incrementsClickCountAndReturnsOriginalUrl() {
        UrlMapping mapping = mapping("abc123", "https://example.com");

        when(repository.findByShortCode("abc123")).thenReturn(Optional.of(mapping));
        when(repository.incrementClickCount("abc123")).thenReturn(1);

        assertEquals("https://example.com", service.getOriginalUrl("abc123"));
        verify(repository).incrementClickCount("abc123");
    }

    @Test
    void failsForUnknownShortCode() {
        when(repository.findByShortCode("missing")).thenReturn(Optional.empty());

        assertThrows(UrlNotFoundException.class,
                () -> service.getOriginalUrl("missing"));
    }

    @Test
    void rejectsPastExpiration() {
        ShortenRequest request = new ShortenRequest(
                "https://example.com",
                null,
                LocalDateTime.now().minusMinutes(1)
        );
        when(repository.findByLongUrl(request.longUrl())).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> service.shortenUrl(request));
    }

    @Test
    void storesFutureExpiration() {
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(1);
        ShortenRequest request = new ShortenRequest(
                "https://example.com",
                "expires",
                expiresAt
        );
        UrlMapping saved = mapping("expires", request.longUrl());
        saved.setExpiresAt(expiresAt);
        when(repository.findByLongUrl(request.longUrl())).thenReturn(Optional.empty());
        when(repository.existsByShortCode("expires")).thenReturn(false);
        when(repository.save(any(UrlMapping.class))).thenReturn(saved);

        service.shortenUrl(request);

        verify(repository).save(org.mockito.ArgumentMatchers.argThat(
                mapping -> expiresAt.equals(mapping.getExpiresAt())
        ));
    }

    @Test
    void rejectsExpiredRedirect() {
        UrlMapping mapping = mapping("expired", "https://example.com");
        mapping.setExpiresAt(LocalDateTime.now().minusMinutes(1));
        when(repository.findByShortCode("expired")).thenReturn(Optional.of(mapping));

        assertThrows(UrlNotFoundException.class,
                () -> service.getOriginalUrl("expired"));
        verify(repository, never()).incrementClickCount("expired");
    }

    private UrlMapping mapping(String code, String longUrl) {
        UrlMapping mapping = new UrlMapping();
        mapping.setShortCode(code);
        mapping.setLongUrl(longUrl);
        mapping.setClickCount(0L);
        return mapping;
    }
}
