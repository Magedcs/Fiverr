package com.example.urlshortener.util;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;

/**
 * Utility class for generating short codes for URLs
 */
@Component
public class ShortCodeGenerator {

    private static final String ALLOWED_CHARS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int CODE_LENGTH = 6;

    private final SecureRandom random = new SecureRandom();

    /**
     * Generates a random short code of length CODE_LENGTH
     *
     * @return the generated short code
     */
    public String generate() {
        StringBuilder shortCode = new StringBuilder();

        for (int i = 0; i < CODE_LENGTH; i++) {
            int randomIndex = random.nextInt(ALLOWED_CHARS.length());
            shortCode.append(ALLOWED_CHARS.charAt(randomIndex));
        }

        return shortCode.toString();
    }

    /**
     * Generates a short code based on a specified length
     *
     * @param length the length of the short code
     * @return the generated short code
     */
    public String generate(int length) {
        StringBuilder shortCode = new StringBuilder();

        for (int i = 0; i < length; i++) {
            int randomIndex = random.nextInt(ALLOWED_CHARS.length());
            shortCode.append(ALLOWED_CHARS.charAt(randomIndex));
        }

        return shortCode.toString();
    }
}