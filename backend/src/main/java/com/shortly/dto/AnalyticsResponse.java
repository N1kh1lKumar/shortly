package com.shortly.dto;

import java.time.LocalDateTime;
import java.util.List;

public record AnalyticsResponse(
        String shortCode,
        Long clickCount,
        LocalDateTime createdAt,
        LocalDateTime expiresAt,
        List<LocalDateTime> recentClicks
) {}
