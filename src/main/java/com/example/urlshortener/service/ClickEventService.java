package com.example.urlshortener.service;

import com.example.urlshortener.model.entity.ClickEvent;
import com.example.urlshortener.model.entity.Link;

/**
 * Service interface for handling click events
 */
public interface ClickEventService {

    /**
     * Process a click asynchronously (non-blocking)
     * This will record the click and trigger the fraud validation process
     *
     * @param link the link that was clicked
     */
    void processClickAsync(Link link);

    /**
     * Records a click event and returns the created entity
     *
     * @param link the link that was clicked
     * @return the created click event
     */
    ClickEvent recordClick(Link link);
}