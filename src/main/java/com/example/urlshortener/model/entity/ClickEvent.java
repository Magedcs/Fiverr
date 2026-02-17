package com.example.urlshortener.model.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "click_events", indexes = {
    @Index(name = "idx_link_id", columnList = "link_id"),
    @Index(name = "idx_timestamp", columnList = "timestamp"),
    @Index(name = "idx_fraud_check_passed", columnList = "fraudCheckPassed")
})
public class ClickEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "link_id", nullable = false)
    private Link link;

    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;

    @Column(nullable = false)
    private Boolean fraudCheckPassed;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal earningsGenerated;

    // Idempotency key to prevent duplicate processing
    @Column(nullable = false, unique = true, length = 36)
    private String idempotencyKey;

    @PrePersist
    protected void onCreate() {
        timestamp = LocalDateTime.now();
        if (idempotencyKey == null) {
            idempotencyKey = UUID.randomUUID().toString();
        }
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Link getLink() {
        return link;
    }

    public void setLink(Link link) {
        this.link = link;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public Boolean getFraudCheckPassed() {
        return fraudCheckPassed;
    }

    public void setFraudCheckPassed(Boolean fraudCheckPassed) {
        this.fraudCheckPassed = fraudCheckPassed;
    }

    public BigDecimal getEarningsGenerated() {
        return earningsGenerated;
    }

    public void setEarningsGenerated(BigDecimal earningsGenerated) {
        this.earningsGenerated = earningsGenerated;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
    }
}