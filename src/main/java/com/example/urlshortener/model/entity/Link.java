package com.example.urlshortener.model.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "links", indexes = {
    @Index(name = "idx_target_url", columnList = "targetUrl"),
    @Index(name = "idx_seller_id", columnList = "seller_id"),
    @Index(name = "idx_created_at", columnList = "createdAt")
}, uniqueConstraints = {
    @UniqueConstraint(name = "uk_target_url_seller", columnNames = {"targetUrl", "seller_id"})
})
public class Link {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 10)
    private String shortCode;

    @Column(nullable = false, length = 2048)
    private String targetUrl;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_id")
    private Seller seller;

    @OneToMany(mappedBy = "link", cascade = CascadeType.ALL)
    private List<ClickEvent> clickEvents = new ArrayList<>();

    @OneToMany(mappedBy = "link", cascade = CascadeType.ALL)
    private List<MonthlyEarnings> monthlyEarnings = new ArrayList<>();

    // Denormalized fields for faster aggregation queries
    @Column(nullable = false)
    private Long totalClicks = 0L;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalEarnings = BigDecimal.ZERO;

    @Version
    private Long version;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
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

    public String getTargetUrl() {
        return targetUrl;
    }

    public void setTargetUrl(String targetUrl) {
        this.targetUrl = targetUrl;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Seller getSeller() {
        return seller;
    }

    public void setSeller(Seller seller) {
        this.seller = seller;
    }

    public List<ClickEvent> getClickEvents() {
        return clickEvents;
    }

    public void setClickEvents(List<ClickEvent> clickEvents) {
        this.clickEvents = clickEvents;
    }

    public List<MonthlyEarnings> getMonthlyEarnings() {
        return monthlyEarnings;
    }

    public void setMonthlyEarnings(List<MonthlyEarnings> monthlyEarnings) {
        this.monthlyEarnings = monthlyEarnings;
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

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    // Helper methods

    public void addClickEvent(ClickEvent clickEvent) {
        clickEvents.add(clickEvent);
        clickEvent.setLink(this);
    }

    public void removeClickEvent(ClickEvent clickEvent) {
        clickEvents.remove(clickEvent);
        clickEvent.setLink(null);
    }

    public void addMonthlyEarnings(MonthlyEarnings monthlyEarning) {
        monthlyEarnings.add(monthlyEarning);
        monthlyEarning.setLink(this);
    }

    public void removeMonthlyEarnings(MonthlyEarnings monthlyEarning) {
        monthlyEarnings.remove(monthlyEarning);
        monthlyEarning.setLink(null);
    }
}