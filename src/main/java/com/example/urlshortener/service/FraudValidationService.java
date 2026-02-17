package com.example.urlshortener.service;

import com.example.urlshortener.model.entity.ClickEvent;

/**
 * Service interface for fraud validation and reward processing
 */
public interface FraudValidationService {

    /**
     * Asynchronously validates a click for fraud and processes rewards if valid
     * - Simulates a 500ms delay
     * - Has a 50% pass rate
     * - If passed, rewards the seller with $0.05
     *
     * @param clickEventId ID of the click event to validate
     */
    void validateClickAndProcessReward(Long clickEventId);

    /**
     * Updates the click event with the fraud validation result
     *
     * @param clickEventId the click event ID
     * @param passed whether the validation passed
     */
    void updateFraudValidationResult(Long clickEventId, boolean passed);
}