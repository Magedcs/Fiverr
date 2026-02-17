package com.example.urlshortener.service.impl;

import com.example.urlshortener.model.entity.ClickEvent;
import com.example.urlshortener.model.entity.Link;
import com.example.urlshortener.repository.ClickEventRepository;
import com.example.urlshortener.service.ClickEventService;
import com.example.urlshortener.service.FraudValidationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Implementation of ClickEventService interface
 */
@Service
public class ClickEventServiceImpl implements ClickEventService {

    private static final Logger logger = LoggerFactory.getLogger(ClickEventServiceImpl.class);
    private static final BigDecimal ZERO = BigDecimal.ZERO;

    private final ClickEventRepository clickEventRepository;
    private final FraudValidationService fraudValidationService;

    @Autowired
    public ClickEventServiceImpl(ClickEventRepository clickEventRepository,
                                FraudValidationService fraudValidationService) {
        this.clickEventRepository = clickEventRepository;
        this.fraudValidationService = fraudValidationService;
    }

    /**
     * Process a click asynchronously
     * Records the click and then triggers fraud validation in a separate thread
     */
    @Override
    @Async("fraudValidationExecutor")
    public void processClickAsync(Link link) {
        try {
            logger.debug("Processing click asynchronously for link: {}", link.getShortCode());

            // Record the click first
            ClickEvent clickEvent = recordClick(link);

            // Trigger fraud validation asynchronously
            fraudValidationService.validateClickAndProcessReward(clickEvent.getId());

        } catch (Exception e) {
            logger.error("Error processing click for link {}: {}",
                    link.getShortCode(), e.getMessage(), e);
        }
    }

    /**
     * Records a click event
     */
    @Override
    @Transactional
    public ClickEvent recordClick(Link link) {
        ClickEvent clickEvent = new ClickEvent();
        clickEvent.setLink(link);
        clickEvent.setTimestamp(LocalDateTime.now());
        clickEvent.setFraudCheckPassed(false); // Will be updated after validation
        clickEvent.setEarningsGenerated(ZERO); // Will be updated if validation passes
        clickEvent.setIdempotencyKey(UUID.randomUUID().toString());

        return clickEventRepository.save(clickEvent);
    }
}