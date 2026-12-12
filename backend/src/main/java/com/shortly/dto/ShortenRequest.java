
package com.shortly.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record ShortenRequest(

        @NotBlank(message = "URL must not be blank")
        @Size(max = 2048, message = "URL must not exceed 2048 characters")
        String longUrl,
        String customCode,
        LocalDateTime expiresAt
) {
    @JsonCreator
    public ShortenRequest(
            @JsonProperty("longUrl") String longUrl,
            @JsonProperty("customCode") String customCode,
            @JsonProperty("expiresAt") LocalDateTime expiresAt
    ) {
        this.longUrl = longUrl;
        this.customCode = customCode;
        this.expiresAt = expiresAt;
    }

    public ShortenRequest(String longUrl) {
        this(longUrl, null, null);
    }

    public ShortenRequest(String longUrl, String customCode) {
        this(longUrl, customCode, null);
    }
}
