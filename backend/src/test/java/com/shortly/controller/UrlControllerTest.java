package com.shortly.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.shortly.dto.ShortenRequest;
import com.shortly.dto.ShortenResponse;
import com.shortly.exception.GlobalExceptionHandler;
import com.shortly.exception.UrlNotFoundException;
import com.shortly.service.UrlService;
import com.shortly.service.QrCodeService;
import com.shortly.repository.UrlRepository;
import com.shortly.entity.UrlMapping;
import com.shortly.service.AnalyticsService;
import com.shortly.dto.AnalyticsResponse;
import java.time.LocalDateTime;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class UrlControllerTest {

    @Mock
    private UrlService service;

    @Mock
    private QrCodeService qrCodeService;

    @Mock
    private UrlRepository urlRepository;

    @Mock
    private AnalyticsService analyticsService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new UrlController(service, qrCodeService, urlRepository, analyticsService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void returnsCreatedResponseForShortenedUrl() throws Exception {
        when(service.shortenUrl(new ShortenRequest("https://example.com")))
                .thenReturn(new ShortenResponse("https://shortly.test/abc123"));

        mockMvc.perform(post("/api/v1/url/shorten")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"longUrl\":\"https://example.com\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.shortUrl").value("https://shortly.test/abc123"));
    }

    @Test
    void returnsCreatedResponseForCustomCode() throws Exception {
        when(service.shortenUrl(new ShortenRequest("https://example.com", "my-link")))
                .thenReturn(new ShortenResponse("https://shortly.test/my-link"));

        mockMvc.perform(post("/api/v1/url/shorten")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"longUrl\":\"https://example.com\",\"customCode\":\"my-link\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.shortUrl").value("https://shortly.test/my-link"));
    }

    @Test
    void rejectsInvalidCustomCode() throws Exception {
        when(service.shortenUrl(new ShortenRequest("https://example.com", "bad code")))
                .thenThrow(new IllegalArgumentException(
                        "Custom code must be 3-20 characters and contain only letters, numbers, hyphens, and underscores"));

        mockMvc.perform(post("/api/v1/url/shorten")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"longUrl\":\"https://example.com\",\"customCode\":\"bad code\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsQrCodePng() throws Exception {
        UrlMapping mapping = new UrlMapping();
        mapping.setShortCode("abc123");
        when(urlRepository.findByShortCode("abc123"))
                .thenReturn(java.util.Optional.of(mapping));
        when(service.getShortUrl("abc123")).thenReturn("https://shortly.test/abc123");
        when(qrCodeService.generate("https://shortly.test/abc123", 300, 300))
                .thenReturn(new byte[] { -119, 80, 78, 71 });

        mockMvc.perform(get("/api/v1/url/qr/abc123"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/png"))
                .andExpect(content().bytes(new byte[] { -119, 80, 78, 71 }));
    }

    @Test
    void returnsAnalytics() throws Exception {
        when(analyticsService.getAnalytics("abc123")).thenReturn(
                new AnalyticsResponse("abc123", 3L, LocalDateTime.now(), null, List.of())
        );

        mockMvc.perform(get("/api/v1/url/abc123/analytics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shortCode").value("abc123"))
                .andExpect(jsonPath("$.clickCount").value(3));
    }

    @Test
    void returnsBadRequestForBlankUrl() throws Exception {
        mockMvc.perform(post("/api/v1/url/shorten")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"longUrl\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("URL must not be blank"));
    }

    @Test
    void redirectsKnownCode() throws Exception {
        when(service.getOriginalUrl("abc123")).thenReturn("https://example.com");

        mockMvc.perform(get("/abc123"))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", "https://example.com"));
    }

    @Test
    void returnsNotFoundForUnknownCode() throws Exception {
        when(service.getOriginalUrl("zzzzzz"))
                .thenThrow(new UrlNotFoundException("Short URL not found"));

        mockMvc.perform(get("/zzzzzz"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Short URL not found"));
    }
}
