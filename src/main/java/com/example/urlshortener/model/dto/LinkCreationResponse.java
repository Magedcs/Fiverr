package com.example.urlshortener.model.dto;

import java.time.LocalDateTime;

/**
 * DTO for response when creating a shortened URL
 */
public class LinkCreationResponse {
    private String shortCode;
    private String shortUrl;
    private String targetUrl;
    private LocalDateTime createdAt;

    // Indicates if this was an existing link or newly created
    private boolean isExisting;

    // Getters and setters

    public String getShortCode() {
        return shortCode;
    }

    public void setShortCode(String shortCode) {
        this.shortCode = shortCode;
    }

    public String getShortUrl() {
        return shortUrl;
    }

    public void setShortUrl(String shortUrl) {
        this.shortUrl = shortUrl;
    }

    public String getTargetUrl() {
        return targetUrl;
    }

    public void setTargetUrl(String targetUrl) {
        this.targetUrl = targetUrl;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isExisting() {
        return isExisting;
    }

    public void setExisting(boolean existing) {
        isExisting = existing;
    }
}