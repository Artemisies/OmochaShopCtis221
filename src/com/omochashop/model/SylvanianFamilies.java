package com.omochashop.model;

import com.omochashop.annotation.ToyInfo;
import com.omochashop.exception.ShopException;

/**
 * Sylvanian Families toy class.
 */
@ToyInfo(code = "SYLVANIAN", label = "Sylvanian Families")
public class SylvanianFamilies extends Toy {
    private static final double COLLECTIBLE_DISCOUNT = 0.05;
    private static final double NORMAL_DISCOUNT = 0.12;

    private final String familyName;
    private final boolean collectible;

    public SylvanianFamilies(String id, String name, double price, int stock,
            String familyName, boolean collectible) throws ShopException {
        super(id, name, price, stock);
        this.familyName = InputCheck.checkText(familyName, "Family name");
        this.collectible = collectible;
    }

    @Override
    public double getDiscountRate() {
        return collectible ? COLLECTIBLE_DISCOUNT : NORMAL_DISCOUNT;
    }

    @Override
    public String getExtraInfo() {
        return "Family: " + familyName + ", collectible: " + (collectible ? "yes" : "no");
    }

    @Override
    public String toFileLine() {
        return super.toFileLine() + ";" + familyName + ";" + collectible;
    }
}
