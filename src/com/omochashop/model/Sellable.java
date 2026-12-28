package com.omochashop.model;

/**
 * Interface for items that can be priced and sold in the shop.
 */
public interface Sellable {
    String getName();
    double getFinalPrice();
    boolean isInStock();
}
