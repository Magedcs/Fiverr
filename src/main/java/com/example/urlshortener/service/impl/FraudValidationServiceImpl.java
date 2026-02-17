package com.example.urlshortener.service.impl;

import com.example.urlshortener.exception.ResourceNotFoundException;
import com.example.urlshortener.model.entity.ClickEvent;
import com.example.urlshortener.model.entity.FraudValidationEvent;
import com.example.urlshortener.model.entity.Link;
import com.example.urlshortener.repository.ClickEventRepository;
import com.example.urlshortener.repository.FraudValidationEventRepository;
import com.example.urlshortener.service.FraudValidationService;
import com.example.urlshortener.service.WalletService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Implementation of FraudValidationService for validating clicks and processing rewards
 */
@Service
public class FraudValidationServiceImpl implements FraudValidationService {

    private static final Logger logger = LoggerFactory.getLogger(FraudValidationServiceImpl.class);
    private static final BigDecimal REWARD_AMOUNT = new BigDecimal("0.05");
    private static final long VALIDATION_DELAY_MS = 500;

    private final ClickEventRepository clickEventRepository;
    private final FraudValidationEventRepository fraudValidationEventRepository;
    private final WalletService walletService;

    @Autowired
    public FraudValidationServiceImpl(
            ClickEventRepository clickEventRepository,
            FraudValidationEventRepository fraudValidationEventRepository,
            WalletService walletService) {
        this.clickEventRepository = clickEventRepository;
        this.fraudValidationEventRepository = fraudValidationEventRepository;
        this.walletService = walletService;
    }

    /**
     * Validates a click for fraud and processes rewards if it passes validation
     * - Simulates a 500ms delay
     * - 50% pass rate
     * - If passed, rewards the seller with $0.05
     */
    @Override
    @Async("fraudValidationExecutor")
    public void validateClickAndProcessReward(Long clickEventId) {
        // Create validation event to track processing
        FraudValidationEvent event = createValidationEvent(clickEventId);

        try {
            logger.debug("Starting fraud validation for click event: {}", clickEventId);

            // Get click event
            ClickEvent clickEvent = clickEventRepository.findById(clickEventId)
                    .orElseThrow(() -> new ResourceNotFoundException("Click event not found: " + clickEventId));

            // Simulate fraud validation with 500ms delay
            try {
                Thread.sleep(VALIDATION_DELAY_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.warn("Fraud validation interrupted for click event: {}", clickEventId);
                updateValidationEventOnFailure(event, "Validation interrupted", false);
                return;
            }

            // Simulate 50% pass rate
            boolean validationPassed = Math.random() >= 0.5;

            // Update the click event with the result
            updateFraudValidationResult(clickEventId, validationPassed);

            if (validationPassed) {
                // Process reward if validation passed
                Link link = clickEvent.getLink();
                Long sellerId = link.getSeller().getId();
                String idempotencyKey = "fraud_validation_" + clickEventId;

                try {
                    // Add reward to seller's wallet
                    walletService.addReward(sellerId, REWARD_AMOUNT, idempotencyKey);

                    // Update monthly earnings
                    walletService.updateMonthlyEarnings(link.getId(), REWARD_AMOUNT);

                    // Update earnings on click event
                    clickEvent.setEarningsGenerated(REWARD_AMOUNT);
                    clickEventRepository.save(clickEvent);

                    logger.info("Successfully processed reward for click event: {}", clickEventId);
                } catch (Exception e) {
                    logger.error("Error processing reward for click event {}: {}",
                            clickEventId, e.getMessage(), e);
                    updateValidationEventOnFailure(event, "Reward processing failed: " + e.getMessage(), validationPassed);
                    return;
                }
            } else {
                logger.debug("Fraud validation failed for click event: {}", clickEventId);
            }

            // Update validation event to completed status
            event.setStatus(FraudValidationEvent.ProcessingStatus.COMPLETED);
            event.setValidationPassed(validationPassed);
            fraudValidationEventRepository.save(event);

        } catch (Exception e) {
            logger.error("Error during fraud validation for click event {}: {}",
                    clickEventId, e.getMessage(), e);
            updateValidationEventOnFailure(event, e.getMessage(), false);
        }
    }

    /**
     * Updates the click event with the fraud validation result
     */
    @Override
    @Transactional
    public void updateFraudValidationResult(Long clickEventId, boolean passed) {
        ClickEvent clickEvent = clickEventRepository.findById(clickEventId)
                .orElseThrow(() -> new ResourceNotFoundException("Click event not found: " + clickEventId));

        clickEvent.setFraudCheckPassed(passed);
        clickEventRepository.save(clickEvent);
    }

    /**
     * Creates a validation event to track processing
     */
    private FraudValidationEvent createValidationEvent(Long clickEventId) {
        FraudValidationEvent event = new FraudValidationEvent();
        event.setClickEventId(clickEventId);
        event.setStatus(FraudValidationEvent.ProcessingStatus.PROCESSING);
        event.setValidationPassed(false);
        event.setRetryCount(0);
        return fraudValidationEventRepository.save(event);
    }

    /**
     * Updates validation event when processing fails
     */
    private void updateValidationEventOnFailure(
            FraudValidationEvent event, String errorMessage, boolean validationResult) {
        event.setStatus(FraudValidationEvent.ProcessingStatus.FAILED);
        event.setErrorMessage(errorMessage);
        event.setRetryCount(event.getRetryCount() + 1);
        event.setValidationPassed(validationResult);
        fraudValidationEventRepository.save(event);
    }
}