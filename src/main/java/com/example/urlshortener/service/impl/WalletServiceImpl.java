package com.example.urlshortener.service.impl;

import com.example.urlshortener.exception.ConcurrentUpdateException;
import com.example.urlshortener.exception.ResourceNotFoundException;
import com.example.urlshortener.model.entity.Link;
import com.example.urlshortener.model.entity.MonthlyEarnings;
import com.example.urlshortener.model.entity.RewardTransaction;
import com.example.urlshortener.model.entity.SellerWallet;
import com.example.urlshortener.repository.LinkRepository;
import com.example.urlshortener.repository.MonthlyEarningsRepository;
import com.example.urlshortener.repository.RewardTransactionRepository;
import com.example.urlshortener.repository.SellerWalletRepository;
import com.example.urlshortener.service.WalletService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Implementation of WalletService for handling wallet operations
 * with proper concurrency controls
 */
@Service
public class WalletServiceImpl implements WalletService {

    private static final Logger logger = LoggerFactory.getLogger(WalletServiceImpl.class);
    private static final int MAX_RETRY_ATTEMPTS = 3;

    private final SellerWalletRepository walletRepository;
    private final RewardTransactionRepository rewardTransactionRepository;
    private final LinkRepository linkRepository;
    private final MonthlyEarningsRepository monthlyEarningsRepository;

    @Autowired
    public WalletServiceImpl(
            SellerWalletRepository walletRepository,
            RewardTransactionRepository rewardTransactionRepository,
            LinkRepository linkRepository,
            MonthlyEarningsRepository monthlyEarningsRepository) {
        this.walletRepository = walletRepository;
        this.rewardTransactionRepository = rewardTransactionRepository;
        this.linkRepository = linkRepository;
        this.monthlyEarningsRepository = monthlyEarningsRepository;
    }

    /**
     * Adds a reward to a seller's wallet with concurrency handling
     * Uses optimistic locking with retry mechanism
     */
    @Override
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public void addReward(Long sellerId, BigDecimal amount, String idempotencyKey) {
        // Check if this reward was already processed (idempotency check)
        if (rewardTransactionRepository.existsByIdempotencyKey(idempotencyKey)) {
            logger.debug("Reward with idempotency key {} already processed, skipping", idempotencyKey);
            return; // Already processed, return silently (idempotent)
        }

        int attempts = 0;
        boolean success = false;

        while (!success && attempts < MAX_RETRY_ATTEMPTS) {
            try {
                // Get wallet with optimistic locking
                SellerWallet wallet = walletRepository.findBySellerId(sellerId)
                        .orElseThrow(() -> new ResourceNotFoundException("Wallet not found for seller: " + sellerId));

                // Process reward
                wallet.addReward(amount);
                walletRepository.save(wallet);

                // Record the reward transaction for idempotency
                recordRewardTransaction(wallet, amount, idempotencyKey);

                success = true;
                logger.debug("Wallet update successful for seller {} with amount {}", sellerId, amount);
            } catch (OptimisticLockingFailureException e) {
                // Concurrent modification detected, retry
                attempts++;
                logger.warn("Concurrent update detected for wallet of seller {}, attempt {}/{}",
                        sellerId, attempts, MAX_RETRY_ATTEMPTS);

                if (attempts >= MAX_RETRY_ATTEMPTS) {
                    throw new ConcurrentUpdateException("Failed to update wallet after " +
                            MAX_RETRY_ATTEMPTS + " attempts due to concurrent modifications");
                }

                // Exponential backoff delay
                try {
                    long sleepTime = (long) Math.pow(2, attempts) * 50;
                    Thread.sleep(sleepTime);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new ConcurrentUpdateException("Wallet update interrupted", ie);
                }
            }
        }
    }

    /**
     * Records a reward transaction for idempotency and auditing
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    protected RewardTransaction recordRewardTransaction(
            SellerWallet wallet, BigDecimal amount, String idempotencyKey) {
        RewardTransaction transaction = new RewardTransaction();
        transaction.setWallet(wallet);
        transaction.setAmount(amount);
        transaction.setIdempotencyKey(idempotencyKey);
        return rewardTransactionRepository.save(transaction);
    }

    /**
     * Updates monthly earnings for a link
     * Uses optimistic locking with retry mechanism
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateMonthlyEarnings(Long linkId, BigDecimal amount) {
        // Get current year and month
        LocalDate now = LocalDate.now();
        int year = now.getYear();
        int month = now.getMonthValue();

        int attempts = 0;
        boolean success = false;

        while (!success && attempts < MAX_RETRY_ATTEMPTS) {
            try {
                // Find or create monthly earnings record
                MonthlyEarnings monthlyEarnings = monthlyEarningsRepository
                        .findByLinkIdAndYearAndMonth(linkId, year, month)
                        .orElseGet(() -> createNewMonthlyEarnings(linkId, year, month));

                // Update earnings and click count
                monthlyEarnings.setEarnings(monthlyEarnings.getEarnings().add(amount));
                monthlyEarnings.setClickCount(monthlyEarnings.getClickCount() + 1);
                monthlyEarnings.setUpdatedAt(LocalDateTime.now());

                monthlyEarningsRepository.save(monthlyEarnings);

                // Update denormalized totals on Link entity
                updateLinkTotals(linkId, amount);

                success = true;
            } catch (OptimisticLockingFailureException e) {
                attempts++;
                logger.warn("Concurrent update detected for monthly earnings of link {}, attempt {}/{}",
                        linkId, attempts, MAX_RETRY_ATTEMPTS);

                if (attempts >= MAX_RETRY_ATTEMPTS) {
                    throw new ConcurrentUpdateException("Failed to update monthly earnings after " +
                            MAX_RETRY_ATTEMPTS + " attempts due to concurrent modifications");
                }

                try {
                    Thread.sleep(50 * attempts);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    /**
     * Creates a new monthly earnings record
     */
    private MonthlyEarnings createNewMonthlyEarnings(Long linkId, int year, int month) {
        Link link = linkRepository.findById(linkId)
                .orElseThrow(() -> new ResourceNotFoundException("Link not found: " + linkId));

        MonthlyEarnings monthlyEarnings = new MonthlyEarnings();
        monthlyEarnings.setLink(link);
        monthlyEarnings.setYear(year);
        monthlyEarnings.setMonth(month);
        monthlyEarnings.setEarnings(BigDecimal.ZERO);
        monthlyEarnings.setClickCount(0L);
        monthlyEarnings.setUpdatedAt(LocalDateTime.now());
        return monthlyEarningsRepository.save(monthlyEarnings);
    }

    /**
     * Updates the denormalized totals on the Link entity
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    protected void updateLinkTotals(Long linkId, BigDecimal amount) {
        int attempts = 0;
        boolean success = false;

        while (!success && attempts < MAX_RETRY_ATTEMPTS) {
            try {
                Link link = linkRepository.findById(linkId)
                        .orElseThrow(() -> new ResourceNotFoundException("Link not found: " + linkId));

                link.setTotalClicks(link.getTotalClicks() + 1);
                link.setTotalEarnings(link.getTotalEarnings().add(amount));

                linkRepository.save(link);
                success = true;
            } catch (OptimisticLockingFailureException e) {
                attempts++;
                logger.warn("Concurrent update detected for link {}, attempt {}/{}",
                        linkId, attempts, MAX_RETRY_ATTEMPTS);

                if (attempts >= MAX_RETRY_ATTEMPTS) {
                    throw new ConcurrentUpdateException("Failed to update link totals after " +
                            MAX_RETRY_ATTEMPTS + " attempts due to concurrent modifications");
                }

                try {
                    Thread.sleep(50 * attempts);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }
}