
package com.shortly.controller;

import java.net.URI;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.shortly.dto.ShortenRequest;
import com.shortly.dto.ShortenResponse;
import com.shortly.exception.UrlNotFoundException;
import com.shortly.repository.UrlRepository;
import com.shortly.entity.UrlMapping;
import com.shortly.service.UrlService;
import com.shortly.service.QrCodeService;
import com.shortly.service.AnalyticsService;
import com.shortly.dto.AnalyticsResponse;
import java.time.LocalDateTime;

import jakarta.validation.Valid;

@RestController

public class UrlController {

    private final UrlService urlService;
    private final QrCodeService qrCodeService;
    private final UrlRepository urlRepository;
    private final AnalyticsService analyticsService;

    @Autowired
    public UrlController(UrlService urlService, QrCodeService qrCodeService,
                          UrlRepository urlRepository, AnalyticsService analyticsService) {
        this.urlService = urlService;
        this.qrCodeService = qrCodeService;
        this.urlRepository = urlRepository;
        this.analyticsService = analyticsService;
    }

    @PostMapping("/api/v1/url/shorten")
    @ResponseStatus(HttpStatus.CREATED)
    public ShortenResponse shortenUrl(@Valid @RequestBody ShortenRequest request) {
        return urlService.shortenUrl(request);
    }


    @GetMapping("/{shortCode:[a-zA-Z0-9_-]{3,20}}")
    public ResponseEntity<Void> redirect(@PathVariable String shortCode) {

        String originalUrl = urlService.getOriginalUrl(shortCode);

        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(originalUrl))
                .build();
    }

    @GetMapping(value = "/api/v1/url/qr/{shortCode:[a-zA-Z0-9_-]{3,20}}",
            produces = "image/png")
    public ResponseEntity<byte[]> qrCode(@PathVariable String shortCode) {
        if (qrCodeService == null) {
            throw new IllegalStateException("QR code service is not configured");
        }
        if (urlRepository != null) {
            UrlMapping mapping = urlRepository.findByShortCode(shortCode)
                    .orElseThrow(() -> new UrlNotFoundException("Short URL not found"));
            if (mapping.getExpiresAt() != null
                    && mapping.getExpiresAt().isBefore(LocalDateTime.now())) {
                throw new UrlNotFoundException("Short URL has expired");
            }
        }
        return ResponseEntity.ok(
                qrCodeService.generate(urlService.getShortUrl(shortCode), 300, 300)
        );
    }

    @GetMapping("/api/v1/url/{shortCode:[a-zA-Z0-9_-]{3,20}}/analytics")
    public AnalyticsResponse analytics(@PathVariable String shortCode) {
        return analyticsService.getAnalytics(shortCode);
    }

}
