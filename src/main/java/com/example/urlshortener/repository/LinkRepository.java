package com.example.urlshortener.repository;

import com.example.urlshortener.model.entity.Link;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface LinkRepository extends JpaRepository<Link, Long> {

    /**
     * Find a link by its short code
     */
    Optional<Link> findByShortCode(String shortCode);

    /**
     * Find a link by target URL and seller ID (for idempotent creation)
     */
    Optional<Link> findByTargetUrlAndSellerId(@Param("targetUrl") String targetUrl, @Param("sellerId") Long sellerId);

    /**
     * Find all links with pagination
     */
    Page<Link> findAll(Pageable pageable);

    /**
     * Find all links by seller ID with pagination
     */
    Page<Link> findBySellerId(Long sellerId, Pageable pageable);

    /**
     * Check if a link with this short code already exists
     */
    boolean existsByShortCode(String shortCode);

    /**
     * Find all links with stats data with pagination
     * Returns a Page of Link entities with seller details eager loaded
     */
    @Query("SELECT l FROM Link l LEFT JOIN FETCH l.seller WHERE l.id IN :ids")
    List<Link> findAllWithSellerByIds(@Param("ids") List<Long> ids);

    /**
     * Find all link IDs with pagination
     * This is an optimization to first get only IDs for pagination,
     * then fetch complete data for those IDs in a separate query
     */
    @Query("SELECT l.id FROM Link l")
    Page<Long> findAllLinkIds(Pageable pageable);

    /**
     * Find total clicks and earnings across all links
     * Returns [totalClicks, totalEarnings]
     */
    @Query("SELECT SUM(l.totalClicks), SUM(l.totalEarnings) FROM Link l")
    Object[] findTotalClicksAndEarnings();

    /**
     * Find links with stats by seller ID with pagination
     */
    @Query("SELECT l FROM Link l WHERE l.seller.id = :sellerId")
    Page<Link> findLinksBySellerId(@Param("sellerId") Long sellerId, Pageable pageable);
}