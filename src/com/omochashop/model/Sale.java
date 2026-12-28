package com.omochashop.model;

import java.util.Locale;

/**
 * Stores a completed sale with its customer, toy, paid price, and date.
 */
public class Sale {
    private final Customer customer;
    private final Toy toy;
    private final double paid;
    private final String date;

    public Sale(Customer customer, Toy toy, double paid, String date) { 
        this.customer = customer;
        this.toy = toy;
        this.paid = paid;
        this.date = date;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Toy getToy() {
        return toy;
    }

    public double getPaid() {
        return paid;
    }

    /** Builds a text receipt for this sale. */
    public String getReceipt() {
        return "========== RECEIPT ==========\n"
                + "Date: " + date + "\n"
                + "Customer: " + customer.getName() + "\n"
                + "Toy: " + toy.getName() + "\n"
                + String.format(Locale.ENGLISH, "Normal price: $%.2f\n", toy.getPrice())
                + String.format(Locale.ENGLISH, "Paid: $%.2f\n", paid)
                + "Points now: " + customer.getPoints() + " (" + customer.getTier() + ")\n"
                + "=============================\n";
    }

    public String toFileLine() {
        return date + ";" + customer.getId() + ";" + toy.getId() + ";" + paid;
    }

    @Override
    public String toString() {
        return String.format(Locale.ENGLISH, "%s  %s bought %s for $%.2f",
                date, customer.getName(), toy.getName(), paid);
    }
}
