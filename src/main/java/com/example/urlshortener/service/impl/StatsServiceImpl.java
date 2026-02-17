package com.example.urlshortener.service.impl;

import com.example.urlshortener.model.dto.LinkStatsDto;
import com.example.urlshortener.model.dto.MonthlyEarningDto;
import com.example.urlshortener.model.dto.StatsResponseDto;
import com.example.urlshortener.model.entity.Link;
import com.example.urlshortener.repository.LinkRepository;
import com.example.urlshortener.repository.MonthlyEarningsRepository;
import com.example.urlshortener.service.LinkService;
import com.example.urlshortener.service.StatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Implementation of StatsService
 */
@Service
public class StatsServiceImpl implements StatsService {

    private final LinkRepository linkRepository;
    private final MonthlyEarningsRepository monthlyEarningsRepository;
    private final LinkService linkService;

    @Autowired
    public StatsServiceImpl(
            LinkRepository linkRepository,
            MonthlyEarningsRepository monthlyEarningsRepository,
            LinkService linkService) {
        this.linkRepository = linkRepository;
        this.monthlyEarningsRepository = monthlyEarningsRepository;
        this.linkService = linkService;
    }

    /**
     * Get global stats for all links with pagination
     */
    @Override
    @Transactional(readOnly = true)
    public StatsResponseDto getGlobalStats(Pageable pageable) {
        // First, get only IDs for pagination to avoid loading large objects
        Page<Long> linkIdPage = linkRepository.findAllLinkIds(pageable);

        // Then load full data for those IDs
        List<Long> linkIds = linkIdPage.getContent();
        return getLinkStatsForIds(linkIds, linkIdPage, pageable);
    }

    /**
     * Get stats for links belonging to a specific seller
     */
    @Override
    @Transactional(readOnly = true)
    public StatsResponseDto getSellerStats(Long sellerId, Pageable pageable) {
        Page<Link> linkPage = linkRepository.findLinksBySellerId(sellerId, pageable);

        List<Long> linkIds = linkPage.getContent().stream()
                .map(Link::getId)
                .collect(Collectors.toList());

        return getLinkStatsForIds(linkIds, linkPage, pageable);
    }

    /**
     * Helper method to get stats for a list of link IDs
     * Handles the N+1 problem by making a single query for monthly earnings
     */
    private StatsResponseDto getLinkStatsForIds(
            List<Long> linkIds, Page<?> page, Pageable pageable) {

        if (linkIds.isEmpty()) {
            return new StatsResponseDto(new ArrayList<>(),
                pageable.getPageNumber(), pageable.getPageSize(),
                page.getTotalElements(), page.getTotalPages());
        }

        // Fetch all links with seller information
        List<Link> links = linkRepository.findAllWithSellerByIds(linkIds);

        // Create map of link DTOs
        Map<Long, LinkStatsDto> linkDtoMap = new HashMap<>();

        for (Link link : links) {
            LinkStatsDto dto = mapLinkToStatsDto(link);
            linkDtoMap.put(link.getId(), dto);
        }

        // Fetch monthly breakdowns for all links in a single query
        List<Object[]> monthlyBreakdowns = monthlyEarningsRepository.findMonthlyBreakdownByLinkIds(linkIds);

        // Process monthly breakdowns and add to corresponding link DTOs
        for (Object[] row : monthlyBreakdowns) {
            Integer year = (Integer) row[0];
            Integer month = (Integer) row[1];
            BigDecimal earnings = (BigDecimal) row[2];
            Long clickCount = (Long) row[3];
            Long linkId = (Long) row[4];

            // Format month as YYYY-MM
            String formattedMonth = String.format("%d-%02d", year, month);

            MonthlyEarningDto monthlyDto = new MonthlyEarningDto(formattedMonth, earnings, clickCount);

            LinkStatsDto linkDto = linkDtoMap.get(linkId);
            if (linkDto != null) {
                linkDto.getMonthlyBreakdown().add(monthlyDto);
            }
        }

        // Convert map values to list
        List<LinkStatsDto> linkStatsList = new ArrayList<>(linkDtoMap.values());

        // Create and return response
        return new StatsResponseDto(
                linkStatsList,
                pageable.getPageNumber(),
                pageable.getPageSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }

    /**
     * Maps a Link entity to a LinkStatsDto
     */
    private LinkStatsDto mapLinkToStatsDto(Link link) {
        LinkStatsDto dto = new LinkStatsDto();

        dto.setId(link.getId());
        dto.setShortCode(link.getShortCode());
        dto.setTargetUrl(link.getTargetUrl());
        dto.setTotalClicks(link.getTotalClicks());
        dto.setTotalEarnings(link.getTotalEarnings());
        dto.setCreatedAt(link.getCreatedAt());
        dto.setShortUrl(linkService.buildShortUrl(link.getShortCode()));

        if (link.getSeller() != null) {
            dto.setSellerName(link.getSeller().getName());
            dto.setSellerId(link.getSeller().getId());
        }

        return dto;
    }
}