package com.example.urlshortener.service.impl;

import com.example.urlshortener.exception.ResourceNotFoundException;
import com.example.urlshortener.exception.ShortCodeGenerationException;
import com.example.urlshortener.model.dto.LinkCreationRequest;
import com.example.urlshortener.model.dto.LinkCreationResponse;
import com.example.urlshortener.model.entity.Link;
import com.example.urlshortener.model.entity.Seller;
import com.example.urlshortener.repository.LinkRepository;
import com.example.urlshortener.repository.SellerRepository;
import com.example.urlshortener.service.LinkService;
import com.example.urlshortener.util.ShortCodeGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Implementation of the LinkService interface
 */
@Service
public class LinkServiceImpl implements LinkService {

    private final LinkRepository linkRepository;
    private final SellerRepository sellerRepository;
    private final ShortCodeGenerator shortCodeGenerator;
    private final String baseUrl;

    private static final int MAX_GENERATION_ATTEMPTS = 5;

    @Autowired
    public LinkServiceImpl(
            LinkRepository linkRepository,
            SellerRepository sellerRepository,
            ShortCodeGenerator shortCodeGenerator,
            String baseUrl) {
        this.linkRepository = linkRepository;
        this.sellerRepository = sellerRepository;
        this.shortCodeGenerator = shortCodeGenerator;
        this.baseUrl = baseUrl;
    }

    /**
     * Creates a shortened URL from a target URL.
     * Implements idempotent behavior: if the same target URL has already been
     * shortened for this seller, returns the existing short URL.
     */
    @Override
    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public LinkCreationResponse createShortLink(LinkCreationRequest request) {
        // Check if URL already exists for this seller (idempotency)
        Optional<Link> existingLink = linkRepository.findByTargetUrlAndSellerId(
                request.getTargetUrl(),
                request.getSellerId()
        );

        if (existingLink.isPresent()) {
            // Return existing link (idempotent behavior)
            LinkCreationResponse response = mapToLinkCreationResponse(existingLink.get());
            response.setExisting(true);
            return response;
        }

        // Verify seller exists
        Seller seller = sellerRepository.findById(request.getSellerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Seller", "id", request.getSellerId()));

        // Generate short code and create new link
        Link link = new Link();
        link.setTargetUrl(request.getTargetUrl());
        link.setSeller(seller);

        // Try to generate a unique short code with retries on collision
        boolean shortCodeGenerated = false;
        int attempts = 0;
        String shortCode = null;

        while (!shortCodeGenerated && attempts < MAX_GENERATION_ATTEMPTS) {
            try {
                shortCode = shortCodeGenerator.generate();
                link.setShortCode(shortCode);
                linkRepository.save(link);
                shortCodeGenerated = true;
            } catch (DataIntegrityViolationException e) {
                // Short code collision, retry with a new code
                attempts++;
                if (attempts >= MAX_GENERATION_ATTEMPTS) {
                    throw new ShortCodeGenerationException("Failed to generate unique short code after " +
                            MAX_GENERATION_ATTEMPTS + " attempts");
                }
            }
        }

        return mapToLinkCreationResponse(link);
    }

    /**
     * Finds a link by its short code
     */
    @Override
    @Transactional(readOnly = true)
    public Link findByShortCode(String shortCode) {
        return linkRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new ResourceNotFoundException("Link", "shortCode", shortCode));
    }

    /**
     * Builds the full short URL from a short code
     */
    @Override
    public String buildShortUrl(String shortCode) {
        return baseUrl + "/" + shortCode;
    }

    /**
     * Maps a Link entity to a LinkCreationResponse
     */
    private LinkCreationResponse mapToLinkCreationResponse(Link link) {
        LinkCreationResponse response = new LinkCreationResponse();
        response.setShortCode(link.getShortCode());
        response.setShortUrl(buildShortUrl(link.getShortCode()));
        response.setTargetUrl(link.getTargetUrl());
        response.setCreatedAt(link.getCreatedAt());
        return response;
    }
}