package com.shortly.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.shortly.dto.AnalyticsResponse;
import com.shortly.entity.UrlMapping;
import com.shortly.exception.UrlNotFoundException;
import com.shortly.repository.ClickEventRepository;
import com.shortly.repository.UrlRepository;

@Service
public class AnalyticsService {

    private final UrlRepository urlRepository;
    private final ClickEventRepository clickEventRepository;

    public AnalyticsService(UrlRepository urlRepository, ClickEventRepository clickEventRepository) {
        this.urlRepository = urlRepository;
        this.clickEventRepository = clickEventRepository;
    }

    public AnalyticsResponse getAnalytics(String shortCode) {
        UrlMapping mapping = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException("Short URL not found"));
        List<java.time.LocalDateTime> recentClicks = clickEventRepository
                .findTop20ByShortCodeOrderByClickedAtDesc(shortCode)
                .stream()
                .map(event -> event.getClickedAt())
                .toList();
        return new AnalyticsResponse(
                shortCode,
                mapping.getClickCount(),
                mapping.getCreatedAt(),
                mapping.getExpiresAt(),
                recentClicks
        );
    }
}
