package com.omochashop.model;

import com.omochashop.exception.ShopException;
import java.util.Locale;

/**
 * Represents a shop customer with loyalty points.
 */
public class Customer {
    private static final int SILVER_POINTS = 100;
    private static final int GOLD_POINTS = 200;

    private final String id;
    private final String name;
    private final String contact;
    private int points;

    public Customer(String id, String name, String contact, int points) throws ShopException {
        this.id = InputCheck.checkText(id, "Customer ID").toUpperCase(Locale.ENGLISH);
        this.name = InputCheck.checkText(name, "Customer name");
        this.contact = InputCheck.checkText(contact, "Contact");
        if (points < 0) {
            throw new ShopException("Points cannot be negative.");
        }
        this.points = points;
    }

    /** Gives 10 points per full $10 spent, with a minimum of 5 points. */
    protected void addPointsFor(double paid) {
        int earned = (int) (paid / 10) * 10;
        if (earned < 5) {
            earned = 5;
        }
        points += earned;
    }

    /** Returns Gold, Silver, or Bronze based on current points. */
    public String getTier() {
        if (points >= GOLD_POINTS) {
            return "Gold";
        }
        if (points >= SILVER_POINTS) {
            return "Silver";
        }
        return "Bronze";
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getPoints() {
        return points;
    }

    public String toFileLine() {
        return id + ";" + name + ";" + contact + ";" + points;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Customer)) {
            return false;
        }
        Customer other = (Customer) obj;
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return id + "  " + name + "  (" + contact + ")  " + getTier() + ", " + points + " points";
    }
}
