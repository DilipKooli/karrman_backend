package com.karrman.rider.exception;

import java.util.UUID;

public class QuoteNotFoundException extends RuntimeException {

    public QuoteNotFoundException(UUID quoteId) {
        super("Quote not found for ID: " + quoteId);
    }

}
