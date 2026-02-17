package com.example.urlshortener.controller;

import com.example.urlshortener.model.entity.Link;
import com.example.urlshortener.service.ClickEventService;
import com.example.urlshortener.service.LinkService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

/**
 * Controller for handling URL redirects
 */
@RestController
public class RedirectController {

    private static final Logger logger = LoggerFactory.getLogger(RedirectController.class);

    private final LinkService linkService;
    private final ClickEventService clickEventService;

    @Autowired
    public RedirectController(LinkService linkService, ClickEventService clickEventService) {
        this.linkService = linkService;
        this.clickEventService = clickEventService;
    }

    /**
     * Redirects to the target URL for the given short code
     * and asynchronously processes the click for fraud validation and reward
     *
     * @param shortCode the short code to look up
     * @return redirect response
     */
    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirectToTargetUrl(@PathVariable String shortCode) {
        // Find the link by short code - will throw ResourceNotFoundException (404) if not found
        Link link = linkService.findByShortCode(shortCode);

        try {
            // Asynchronously process the click event - doesn't block the response
            clickEventService.processClickAsync(link);
        } catch (Exception e) {
            // Log but don't fail the redirection - user experience comes first
            logger.error("Error initiating async click processing for short code {}: {}",
                    shortCode, e.getMessage());
        }

        // Immediately perform redirect (302 Found)
        HttpHeaders headers = new HttpHeaders();
        headers.setLocation(URI.create(link.getTargetUrl()));
        return new ResponseEntity<>(headers, HttpStatus.FOUND);
    }
}