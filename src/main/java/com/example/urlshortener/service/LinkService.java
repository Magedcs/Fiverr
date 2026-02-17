package com.example.urlshortener.service;

import com.example.urlshortener.model.dto.LinkCreationRequest;
import com.example.urlshortener.model.dto.LinkCreationResponse;
import com.example.urlshortener.model.entity.Link;

/**
 * Service interface for link operations
 */
public interface LinkService {

    /**
     * Creates a shortened URL from a target URL
     *
     * @param request containing target URL and seller ID
     * @return response with the short URL information
     */
    LinkCreationResponse createShortLink(LinkCreationRequest request);

    /**
     * Finds a link by its short code
     *
     * @param shortCode the short code to look up
     * @return the link if found
     * @throws com.example.urlshortener.exception.ResourceNotFoundException if the link is not found
     */
    Link findByShortCode(String shortCode);

    /**
     * Builds the full short URL from a short code
     *
     * @param shortCode the short code
     * @return the complete short URL
     */
    String buildShortUrl(String shortCode);
}