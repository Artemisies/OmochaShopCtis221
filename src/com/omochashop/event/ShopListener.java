package com.omochashop.event;

/**
 * Listener interface for windows that need to refresh when shop data changes.
 */
public interface ShopListener {

    /** Called whenever a toy, customer, or sale is updated. */
    void shopChanged(ShopEvent<?> event);
}
