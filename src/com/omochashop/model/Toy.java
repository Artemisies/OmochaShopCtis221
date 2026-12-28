package com.omochashop.model;

import com.omochashop.annotation.ToyInfo;
import com.omochashop.exception.ShopException;
import java.util.Locale;

/**
 * Abstract base class for all toys in the shop.
 */
public abstract class Toy implements Sellable, Comparable<Toy> {
    private static int createdCount = 0;

    private final String id;
    private final String name;
    private final double price;
    private int stock;

    /** Creates a toy after checking its fields. */
    public Toy(String id, String name, double price, int stock) throws ShopException {
        this.id = InputCheck.checkText(id, "Toy ID").toUpperCase(Locale.ENGLISH);
        this.name = InputCheck.checkText(name, "Toy name");
        if (Double.isNaN(price) || Double.isInfinite(price) || price < 0.01) {
            throw new ShopException("Price must be at least 0.01.");
        }
        if (stock < 0) {
            throw new ShopException("Stock cannot be negative.");
        }
        this.price = price;
        this.stock = stock;
        createdCount++;
    }

    /** Returns the discount rate for this toy type. */
    public abstract double getDiscountRate();

    /** Returns extra details specific to this toy subclass. */
    public abstract String getExtraInfo();

    public static int getCreatedCount() {
        return createdCount;
    }

    /** Adds or subtracts stock while preventing negative counts. */
    protected void changeStock(int amount) throws ShopException {
        if (stock + amount < 0) {
            throw new ShopException("Not enough stock. " + name + " has " + stock + " left.");
        }
        stock += amount;
    }

    /** Calculates final price after discount, rounded to 2 decimals. */
    @Override
    public final double getFinalPrice() {
        return Math.round(price * (1 - getDiscountRate()) * 100) / 100.0;
    }

    @Override
    public boolean isInStock() {
        return stock > 0;
    }

    /** Reads the category name from the ToyInfo annotation. */
    public String getCategory() {
        ToyInfo info = getClass().getAnnotation(ToyInfo.class);
        if (info != null) {
            return info.label();
        }
        return getClass().getSimpleName();
    }

    public String getId() {
        return id;
    }

    @Override
    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    /** Builds a multi-line description of this toy. */
    public String getDetails() {
        return "ID: " + id
                + "\nName: " + name
                + "\nCategory: " + getCategory()
                + "\n" + getExtraInfo()
                + String.format(Locale.ENGLISH, "\nPrice: $%.2f", price)
                + String.format(Locale.ENGLISH, "\nFinal price: $%.2f (%.0f%% discount)",
                        getFinalPrice(), getDiscountRate() * 100)
                + "\nStock: " + stock + "\n";
    }

    /** Formats this toy as a line for toys.txt. */
    public String toFileLine() {
        ToyInfo info = getClass().getAnnotation(ToyInfo.class);
        String code = (info != null) ? info.code() : getClass().getSimpleName().toUpperCase(Locale.ENGLISH);
        return code + ";" + id + ";" + name + ";" + price + ";" + stock;
    }

    @Override
    public int compareTo(Toy other) {
        return id.compareTo(other.id);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Toy)) {
            return false;
        }
        Toy other = (Toy) obj;
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return String.format(Locale.ENGLISH, "%-8s %-26s $%8.2f   Stock: %d",
                id, name, getFinalPrice(), stock);
    }
}
