package com.example.urlshortener.model.dto;

import java.math.BigDecimal;

/**
 * DTO for monthly earnings breakdown
 */
public class MonthlyEarningDto {
    private String month; // Format: YYYY-MM
    private BigDecimal earnings;
    private Long clickCount;

    // Constructors
    public MonthlyEarningDto() {
    }

    public MonthlyEarningDto(String month, BigDecimal earnings, Long clickCount) {
        this.month = month;
        this.earnings = earnings;
        this.clickCount = clickCount;
    }

    public MonthlyEarningDto(Integer year, Integer month, BigDecimal earnings, Long clickCount) {
        this.month = String.format("%d-%02d", year, month);
        this.earnings = earnings;
        this.clickCount = clickCount;
    }

    // Getters and Setters
    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public BigDecimal getEarnings() {
        return earnings;
    }

    public void setEarnings(BigDecimal earnings) {
        this.earnings = earnings;
    }

    public Long getClickCount() {
        return clickCount;
    }

    public void setClickCount(Long clickCount) {
        this.clickCount = clickCount;
    }
}