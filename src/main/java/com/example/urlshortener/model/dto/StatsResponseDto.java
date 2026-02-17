package com.example.urlshortener.model.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO for stats endpoint response with pagination
 */
public class StatsResponseDto {
    private List<LinkStatsDto> links;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private BigDecimal totalEarningsAllLinks;
    private Long totalClicksAllLinks;

    // Constructors
    public StatsResponseDto() {
    }

    public StatsResponseDto(List<LinkStatsDto> links, int page, int size, long totalElements, int totalPages) {
        this.links = links;
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
        this.totalPages = totalPages;
        this.calculateTotals();
    }

    // Calculate totals across all links
    private void calculateTotals() {
        this.totalEarningsAllLinks = links.stream()
                .map(LinkStatsDto::getTotalEarnings)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.totalClicksAllLinks = links.stream()
                .mapToLong(LinkStatsDto::getTotalClicks)
                .sum();
    }

    // Getters and Setters
    public List<LinkStatsDto> getLinks() {
        return links;
    }

    public void setLinks(List<LinkStatsDto> links) {
        this.links = links;
        this.calculateTotals();
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public long getTotalElements() {
        return totalElements;
    }

    public void setTotalElements(long totalElements) {
        this.totalElements = totalElements;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    public BigDecimal getTotalEarningsAllLinks() {
        return totalEarningsAllLinks;
    }

    public Long getTotalClicksAllLinks() {
        return totalClicksAllLinks;
    }
}