package com.omochashop.model;

import com.omochashop.exception.ShopException;

/**
 * Helper class for validating text inputs before storing or saving.
 */
public final class InputCheck {

    private InputCheck() {
    }

    /** Trims text and rejects empty values, semicolons, or line breaks. */ 
    public static String checkText(String value, String label) throws ShopException {
        if (value == null || value.trim().isEmpty()) {
            throw new ShopException(label + " cannot be empty.");
        }
        if (value.contains(";") || value.contains("\n") || value.contains("\r")) {
            throw new ShopException(label + " cannot contain ';' or a line break.");
        }
        return value.trim();
    }
}
