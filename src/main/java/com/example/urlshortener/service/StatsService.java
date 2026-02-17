package com.example.urlshortener.service;

import com.example.urlshortener.model.dto.StatsResponseDto;
import org.springframework.data.domain.Pageable;

/**
 * Service for retrieving statistics
 */
public interface StatsService {

    /**
     * Get global stats for all links with pagination
     *
     * @param pageable pagination parameters
     * @return paginated stats response
     */
    StatsResponseDto getGlobalStats(Pageable pageable);

    /**
     * Get stats for links belonging to a specific seller with pagination
     *
     * @param sellerId seller ID
     * @param pageable pagination parameters
     * @return paginated stats response
     */
    StatsResponseDto getSellerStats(Long sellerId, Pageable pageable);
}