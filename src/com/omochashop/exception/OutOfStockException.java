package com.omochashop.exception;

/**
 * Thrown when trying to sell a toy with zero stock left.
 */
public class OutOfStockException extends ShopException {

    public OutOfStockException(String toyName) {
        super(toyName + " is out of stock.");
    }
}
