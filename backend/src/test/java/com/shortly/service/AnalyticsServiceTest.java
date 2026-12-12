package com.shortly.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.shortly.dto.AnalyticsResponse;
import com.shortly.entity.ClickEvent;
import com.shortly.entity.UrlMapping;
import com.shortly.repository.ClickEventRepository;
import com.shortly.repository.UrlRepository;

@ExtendWith(MockitoExtension.class)
class AnalyticsServiceTest {

    @Mock
    private UrlRepository urlRepository;

    @Mock
    private ClickEventRepository clickEventRepository;

    @Test
    void returnsMappingClickAnalytics() {
        LocalDateTime created = LocalDateTime.now().minusMinutes(10);
        LocalDateTime clicked = LocalDateTime.now();
        UrlMapping mapping = new UrlMapping();
        mapping.setShortCode("abc123");
        mapping.setCreatedAt(created);
        mapping.setClickCount(1L);
        ClickEvent event = new ClickEvent();
        event.setShortCode("abc123");
        event.setClickedAt(clicked);

        when(urlRepository.findByShortCode("abc123")).thenReturn(Optional.of(mapping));
        when(clickEventRepository.findTop20ByShortCodeOrderByClickedAtDesc("abc123"))
                .thenReturn(List.of(event));

        AnalyticsResponse response = new AnalyticsService(
                urlRepository, clickEventRepository
        ).getAnalytics("abc123");

        assertEquals("abc123", response.shortCode());
        assertEquals(1L, response.clickCount());
        assertEquals(List.of(clicked), response.recentClicks());
    }
}
