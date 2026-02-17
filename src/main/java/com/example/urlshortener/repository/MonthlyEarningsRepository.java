package com.example.urlshortener.repository;

import com.example.urlshortener.model.entity.MonthlyEarnings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface MonthlyEarningsRepository extends JpaRepository<MonthlyEarnings, Long> {

    /**
     * Find monthly earnings for a specific link, year and month
     */
    Optional<MonthlyEarnings> findByLinkIdAndYearAndMonth(
            @Param("linkId") Long linkId,
            @Param("year") Integer year,
            @Param("month") Integer month);

    /**
     * Find monthly earnings for a specific link with pessimistic lock for updates
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT me FROM MonthlyEarnings me WHERE me.link.id = :linkId AND me.year = :year AND me.month = :month")
    Optional<MonthlyEarnings> findByLinkIdAndYearAndMonthWithLock(
            @Param("linkId") Long linkId,
            @Param("year") Integer year,
            @Param("month") Integer month);

    /**
     * Find all monthly earnings for a specific link
     */
    List<MonthlyEarnings> findByLinkIdOrderByYearDescMonthDesc(Long linkId);

    /**
     * Find all monthly earnings for a specific link in a specific year
     */
    List<MonthlyEarnings> findByLinkIdAndYearOrderByMonth(Long linkId, Integer year);

    /**
     * Check if monthly earnings record exists
     */
    boolean existsByLinkIdAndYearAndMonth(Long linkId, Integer year, Integer month);

    /**
     * Get monthly earnings breakdown for a list of link IDs
     * Returns: year, month, earnings, clickCount, linkId
     * Efficiently retrieves all monthly breakdowns for multiple links at once
     */
    @Query("SELECT me.year, me.month, me.earnings, me.clickCount, me.link.id " +
           "FROM MonthlyEarnings me " +
           "WHERE me.link.id IN :linkIds " +
           "ORDER BY me.link.id, me.year DESC, me.month DESC")
    List<Object[]> findMonthlyBreakdownByLinkIds(@Param("linkIds") List<Long> linkIds);

    /**
     * Get total earnings by link for the current month
     */
    @Query("SELECT me.link.id, SUM(me.earnings) " +
           "FROM MonthlyEarnings me " +
           "WHERE me.year = YEAR(CURRENT_DATE) AND me.month = MONTH(CURRENT_DATE) " +
           "GROUP BY me.link.id")
    List<Object[]> findTotalEarningsByLinkForCurrentMonth();

    /**
     * Get total earnings across all links
     */
    @Query("SELECT SUM(me.earnings) FROM MonthlyEarnings me")
    BigDecimal findTotalEarningsAcrossAllLinks();
}