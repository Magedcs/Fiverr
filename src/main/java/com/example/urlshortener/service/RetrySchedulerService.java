package com.example.urlshortener.service;

import com.example.urlshortener.model.entity.FraudValidationEvent;
import com.example.urlshortener.repository.FraudValidationEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service for scheduling retries of failed fraud validations
 */
@Service
public class RetrySchedulerService {

    private static final Logger logger = LoggerFactory.getLogger(RetrySchedulerService.class);
    private static final int MAX_RETRY_COUNT = 3;

    private final FraudValidationEventRepository fraudValidationEventRepository;
    private final FraudValidationService fraudValidationService;

    @Autowired
    public RetrySchedulerService(
            FraudValidationEventRepository fraudValidationEventRepository,
            FraudValidationService fraudValidationService) {
        this.fraudValidationEventRepository = fraudValidationEventRepository;
        this.fraudValidationService = fraudValidationService;
    }

    /**
     * Scheduled task to retry failed validation events
     * Runs every minute
     */
    @Scheduled(fixedRate = 60000) // Run every minute
    public void retryFailedValidations() {
        logger.debug("Checking for failed validation events to retry");

        List<FraudValidationEvent> failedEvents = fraudValidationEventRepository.findByStatusAndRetryCountLessThan(
                FraudValidationEvent.ProcessingStatus.FAILED,
                MAX_RETRY_COUNT
        );

        if (failedEvents.isEmpty()) {
            logger.debug("No failed validation events to retry");
            return;
        }

        logger.info("Found {} failed validation events to retry", failedEvents.size());

        for (FraudValidationEvent event : failedEvents) {
            logger.debug("Retrying validation for click event: {}, attempt: {}",
                    event.getClickEventId(), event.getRetryCount() + 1);

            try {
                // Retry validation
                fraudValidationService.validateClickAndProcessReward(event.getClickEventId());
            } catch (Exception e) {
                logger.error("Error retrying validation for click event {}: {}",
                        event.getClickEventId(), e.getMessage(), e);
            }
        }
    }
}