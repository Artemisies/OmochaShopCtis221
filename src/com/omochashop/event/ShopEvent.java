package com.omochashop.event;

/**
 * Event object sent to listeners when shop data changes.
 */
public class ShopEvent<T> {
    private final ShopEventType type;
    private final T item;

    public ShopEvent(ShopEventType type, T item) {
        this.type = type;
        this.item = item;
    }

    public ShopEventType getType() {
        return type;
    }

    public T getItem() {
        return item;
    }

    @Override
    public String toString() {
        return type + ": " + item;
    }
}
