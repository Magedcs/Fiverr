package com.example.urlshortener.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when a short code cannot be generated after multiple attempts
 */
@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
public class ShortCodeGenerationException extends RuntimeException {

    public ShortCodeGenerationException(String message) {
        super(message);
    }

    public ShortCodeGenerationException(String message, Throwable cause) {
        super(message, cause);
    }
}