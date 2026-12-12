
package com.shortly.dto;

public record ShortenResponse(
        String shortUrl,
        String qrCodeUrl
) {
    public ShortenResponse(String shortUrl) {
        this(shortUrl, null);
    }
}
