package com.example.urlshortener.model.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO for link statistics
 */
public class LinkStatsDto {
    private Long id;
    private String shortCode;
    private String shortUrl;
    private String targetUrl;
    private Long totalClicks;
    private BigDecimal totalEarnings;
    private LocalDateTime createdAt;
    private String sellerName;
    private Long sellerId;
    private List<MonthlyEarningDto> monthlyBreakdown = new ArrayList<>();

    // Constructors
    public LinkStatsDto() {
    }

    public LinkStatsDto(Long id, String shortCode, String targetUrl, Long totalClicks,
                         BigDecimal totalEarnings, LocalDateTime createdAt) {
        this.id = id;
        this.shortCode = shortCode;
        this.targetUrl = targetUrl;
        this.totalClicks = totalClicks;
        this.totalEarnings = totalEarnings;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public Long getTotalClicks() {
        return totalClicks;
    }

    public void setTotalClicks(Long totalClicks) {
        this.totalClicks = totalClicks;
    }

    public BigDecimal getTotalEarnings() {
        return totalEarnings;
    }

    public void setTotalEarnings(BigDecimal totalEarnings) {
        this.totalEarnings = totalEarnings;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getSellerName() {
        return sellerName;
    }

    public void setSellerName(String sellerName) {
        this.sellerName = sellerName;
    }

    public Long getSellerId() {
        return sellerId;
    }

    public void setSellerId(Long sellerId) {
        this.sellerId = sellerId;
    }

    public List<MonthlyEarningDto> getMonthlyBreakdown() {
        return monthlyBreakdown;
    }

    public void setMonthlyBreakdown(List<MonthlyEarningDto> monthlyBreakdown) {
        this.monthlyBreakdown = monthlyBreakdown;
    }
}