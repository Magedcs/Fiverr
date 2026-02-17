package com.example.urlshortener.repository;

import com.example.urlshortener.model.entity.RewardTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for RewardTransaction entities
 */
@Repository
public interface RewardTransactionRepository extends JpaRepository<RewardTransaction, Long> {

    /**
     * Check if a reward with this idempotency key already exists
     */
    boolean existsByIdempotencyKey(String idempotencyKey);
}