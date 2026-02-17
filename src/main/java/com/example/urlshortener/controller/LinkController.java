package com.example.urlshortener.controller;

import com.example.urlshortener.model.dto.LinkCreationRequest;
import com.example.urlshortener.model.dto.LinkCreationResponse;
import com.example.urlshortener.service.LinkService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for link operations
 */
@RestController
@RequestMapping("/links")
public class LinkController {

    private final LinkService linkService;

    @Autowired
    public LinkController(LinkService linkService) {
        this.linkService = linkService;
    }

    /**
     * Creates a shortened URL
     *
     * @param request The request containing the target URL and seller ID
     * @return Response with the short URL details
     */
    @PostMapping
    public ResponseEntity<LinkCreationResponse> createShortLink(@Valid @RequestBody LinkCreationRequest request) {
        LinkCreationResponse response = linkService.createShortLink(request);

        // If this is an existing link (idempotent behavior), return OK status
        // Otherwise, return CREATED status for new links
        HttpStatus status = response.isExisting() ? HttpStatus.OK : HttpStatus.CREATED;

        return ResponseEntity.status(status).body(response);
    }
}