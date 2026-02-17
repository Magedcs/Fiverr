package com.example.urlshortener.repository;

import com.example.urlshortener.model.entity.ClickEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ClickEventRepository extends JpaRepository<ClickEvent, Long> {

    /**
     * Find all click events for a specific link with pagination
     */
    Page<ClickEvent> findByLinkId(Long linkId, Pageable pageable);

    /**
     * Find click events for a link in a date range
     */
    List<ClickEvent> findByLinkIdAndTimestampBetween(
            Long linkId,
            LocalDateTime startDate,
            LocalDateTime endDate);

    /**
     * Count clicks for a specific link
     */
    long countByLinkId(Long linkId);

    /**
     * Count successful fraud validations for a link
     */
    long countByLinkIdAndFraudCheckPassed(Long linkId, boolean fraudCheckPassed);

    /**
     * Check if a click event with this idempotency key already exists
     */
    boolean existsByIdempotencyKey(String idempotencyKey);

    /**
     * Get count of clicks grouped by month for a link
     */
    @Query(value = "SELECT YEAR(timestamp) as year, MONTH(timestamp) as month, COUNT(*) as count " +
            "FROM click_events WHERE link_id = :linkId " +
            "GROUP BY YEAR(timestamp), MONTH(timestamp) " +
            "ORDER BY YEAR(timestamp), MONTH(timestamp)", nativeQuery = true)
    List<Object[]> getClickCountsByMonth(@Param("linkId") Long linkId);
}