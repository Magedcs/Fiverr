package com.example.urlshortener.service;

import java.math.BigDecimal;

/**
 * Service interface for wallet operations
 */
public interface WalletService {

    /**
     * Adds a reward amount to a seller's wallet with concurrency handling
     * Uses optimistic locking with retries to ensure safe concurrent updates
     *
     * @param sellerId the ID of the seller to reward
     * @param amount the amount to add to the seller's balance
     * @param idempotencyKey a unique key to prevent duplicate rewards
     */
    void addReward(Long sellerId, BigDecimal amount, String idempotencyKey);

    /**
     * Updates monthly earnings for a link
     *
     * @param linkId the ID of the link
     * @param amount the amount earned
     */
    void updateMonthlyEarnings(Long linkId, BigDecimal amount);
}