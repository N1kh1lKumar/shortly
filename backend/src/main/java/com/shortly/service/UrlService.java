package com.shortly.service;

import com.shortly.dto.ShortenRequest;
import com.shortly.dto.ShortenResponse;
import com.shortly.entity.UrlMapping;
import com.shortly.exception.UrlNotFoundException;
import com.shortly.repository.UrlRepository;
import com.shortly.entity.ClickEvent;
import com.shortly.repository.ClickEventRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class UrlService {

    private static final String CHARACTERS =
            "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int SHORT_CODE_LENGTH = 6;

    private final UrlRepository urlRepository;
    private final ShortCodeGenerator shortCodeGenerator;
    private final SecureRandom random = new SecureRandom();
    private final String shortUrlBase;
    private final ClickEventRepository clickEventRepository;

    public UrlService(
            UrlRepository urlRepository,
            ShortCodeGenerator shortCodeGenerator,
            String shortUrlBase
    ) {
        this(urlRepository, shortCodeGenerator, shortUrlBase, null);
    }

    @Autowired
    public UrlService(
            UrlRepository urlRepository,
            ShortCodeGenerator shortCodeGenerator,
            @Value("${app.short-url-base:http://localhost:8080}") String shortUrlBase,
            ClickEventRepository clickEventRepository
    ) {
        this.urlRepository = urlRepository;
        this.shortCodeGenerator = shortCodeGenerator;
        this.shortUrlBase = shortUrlBase.replaceAll("/+$", "");
        this.clickEventRepository = clickEventRepository;
    }

    @Transactional
    public ShortenResponse shortenUrl(ShortenRequest request) {
        if (request == null || request.longUrl() == null || request.longUrl().isBlank()) {
            throw new IllegalArgumentException("URL must not be blank");
        }

        String longUrl = request.longUrl().trim();
        URI uri;

        try {
            uri = URI.create(longUrl);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Please enter a valid URL");
        }

        String scheme = uri.getScheme();
        if (scheme == null
                || !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))
                || uri.getHost() == null) {
            throw new IllegalArgumentException("URL must be a valid HTTP or HTTPS URL");
        }

        Optional<UrlMapping> existing = urlRepository.findByLongUrl(longUrl);
        if (existing.isPresent()) {
            if (request.customCode() != null
                    && !request.customCode().equals(existing.get().getShortCode())) {
                throw new IllegalArgumentException("This URL is already shortened with a different code");
            }
            String shortUrl = shortUrlBase + "/" + existing.get().getShortCode();
            return new ShortenResponse(shortUrl, shortUrlBase + "/api/v1/url/qr/" + existing.get().getShortCode());
        }

        String shortCode = validateOrGenerateCode(request.customCode());
        LocalDateTime expiresAt = validateExpiresAt(request.expiresAt());

        UrlMapping mapping = new UrlMapping();
        mapping.setLongUrl(longUrl);
        mapping.setShortCode(shortCode);
        mapping.setExpiresAt(expiresAt);

        UrlMapping saved = urlRepository.save(mapping);
        String shortUrl = shortUrlBase + "/" + saved.getShortCode();
        return new ShortenResponse(shortUrl, shortUrlBase + "/api/v1/url/qr/" + saved.getShortCode());
    }

    @Transactional
    public String getOriginalUrl(String shortCode) {
        UrlMapping mapping = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException("Short URL not found"));

        if (mapping.getExpiresAt() != null && mapping.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new UrlNotFoundException("Short URL has expired");
        }

        urlRepository.incrementClickCount(shortCode);
        if (clickEventRepository != null) {
            ClickEvent event = new ClickEvent();
            event.setShortCode(shortCode);
            event.setClickedAt(LocalDateTime.now());
            clickEventRepository.save(event);
        }
        return mapping.getLongUrl();
    }

    public String getShortUrl(String shortCode) {
        return shortUrlBase + "/" + shortCode;
    }

    private LocalDateTime validateExpiresAt(LocalDateTime expiresAt) {
        if (expiresAt != null && !expiresAt.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Expiration must be in the future");
        }
        return expiresAt;
    }

    private String validateOrGenerateCode(String customCode) {
        if (customCode != null && !customCode.isBlank()) {
            String code = customCode.trim();
            if (code.length() < 3 || code.length() > 20
                    || !code.matches("[A-Za-z0-9_-]+")) {
                throw new IllegalArgumentException(
                        "Custom code must be 3-20 characters and contain only letters, numbers, hyphens, and underscores"
                );
            }
            if (urlRepository.existsByShortCode(code)) {
                throw new IllegalArgumentException("Custom short code is already in use");
            }
            return code;
        }

        for (int attempt = 0; attempt < 10; attempt++) {
            String code = shortCodeGenerator.generate(SHORT_CODE_LENGTH, CHARACTERS, random);
            if (!urlRepository.existsByShortCode(code)) {
                return code;
            }
        }
        throw new IllegalStateException("Unable to generate a unique short code");
    }
}
