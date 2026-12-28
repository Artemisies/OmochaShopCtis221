package com.omochashop.exception;

/**
 * Checked exception for invalid shop operations or inputs.
 */
public class ShopException extends Exception {

    public ShopException(String message) {
        super(message);
    }
}
