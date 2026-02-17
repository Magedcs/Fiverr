package com.example.urlshortener.repository;

import com.example.urlshortener.model.entity.FraudValidationEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for FraudValidationEvent entities
 */
@Repository
public interface FraudValidationEventRepository extends JpaRepository<FraudValidationEvent, Long> {

    /**
     * Find validation events by status and retry count less than a given value
     */
    List<FraudValidationEvent> findByStatusAndRetryCountLessThan(
            FraudValidationEvent.ProcessingStatus status, Integer maxRetryCount);

    /**
     * Find validation events by click event ID
     */
    FraudValidationEvent findByClickEventId(Long clickEventId);
}