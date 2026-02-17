package com.example.urlshortener.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

/**
 * DTO for creating a shortened URL
 */
public class LinkCreationRequest {

    @NotBlank(message = "Target URL is required")
    @URL(message = "Invalid URL format")
    @Size(max = 2048, message = "URL cannot exceed 2048 characters")
    private String targetUrl;

    @NotNull(message = "Seller ID is required")
    private Long sellerId;

    // Getters and setters

    public String getTargetUrl() {
        return targetUrl;
    }

    public void setTargetUrl(String targetUrl) {
        this.targetUrl = targetUrl;
    }

    public Long getSellerId() {
        return sellerId;
    }

    public void setSellerId(Long sellerId) {
        this.sellerId = sellerId;
    }
}