package com.example.urlshortener.controller;

import com.example.urlshortener.model.dto.StatsResponseDto;
import com.example.urlshortener.service.StatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for stats endpoints
 */
@RestController
@RequestMapping("/stats")
public class StatsController {

    private final StatsService statsService;

    @Autowired
    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    /**
     * Get global stats for all links with pagination
     *
     * @param page page number (0-indexed)
     * @param size page size
     * @param sortBy field to sort by (default: createdAt)
     * @param sortDirection sort direction (ASC or DESC, default: DESC)
     * @return paginated stats response
     */
    @GetMapping
    public ResponseEntity<StatsResponseDto> getGlobalStats(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDirection) {

        // Validate and sanitize sort field
        String validatedSortField = validateSortField(sortBy);

        // Create sort directive
        Sort.Direction direction = "ASC".equalsIgnoreCase(sortDirection) ?
                                    Sort.Direction.ASC : Sort.Direction.DESC;
        Sort sort = Sort.by(direction, validatedSortField);

        // Create pageable
        Pageable pageable = PageRequest.of(page, size, sort);

        // Get stats
        StatsResponseDto response = statsService.getGlobalStats(pageable);

        return ResponseEntity.ok(response);
    }

    /**
     * Validate and sanitize sort field to prevent SQL injection
     */
    private String validateSortField(String sortBy) {
        // Allow only specific fields to sort by
        return switch (sortBy.toLowerCase()) {
            case "createdAt", "created_at" -> "createdAt";
            case "totalClicks", "total_clicks" -> "totalClicks";
            case "totalEarnings", "total_earnings" -> "totalEarnings";
            case "shortCode", "short_code" -> "shortCode";
            default -> "createdAt";  // Default sort
        };
    }
}