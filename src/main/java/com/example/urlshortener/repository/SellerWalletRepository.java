package com.example.urlshortener.repository;

import com.example.urlshortener.model.entity.SellerWallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public interface SellerWalletRepository extends JpaRepository<SellerWallet, Long> {

    /**
     * Find a wallet by seller ID
     */
    Optional<SellerWallet> findBySellerId(Long sellerId);

    /**
     * Check if a wallet exists for this seller
     */
    boolean existsBySellerId(Long sellerId);

    /**
     * Check if a reward with this idempotency key has already been processed
     */
    @Query("SELECT COUNT(r) > 0 FROM RewardTransaction r WHERE r.idempotencyKey = :idempotencyKey")
    boolean hasProcessedReward(@Param("idempotencyKey") String idempotencyKey);

    /**
     * Record a reward transaction
     */
    @Modifying
    @Query(value = "INSERT INTO reward_transactions (wallet_id, amount, idempotency_key, created_at) " +
           "VALUES (:walletId, :amount, :idempotencyKey, NOW())", nativeQuery = true)
    void recordRewardTransaction(
            @Param("walletId") Long walletId,
            @Param("amount") BigDecimal amount,
            @Param("idempotencyKey") String idempotencyKey);
}