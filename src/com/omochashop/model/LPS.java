package com.omochashop.model;

import com.omochashop.annotation.ToyInfo;
import com.omochashop.exception.ShopException;

/**
 * Littlest Pet Shop toy class.
 */
@ToyInfo(code = "LPS", label = "Littlest Pet Shop")
public class LPS extends Toy {
    private static final double BOBBLE_HEAD_DISCOUNT = 0.10;
    private static final double NORMAL_DISCOUNT = 0.05;

    private final String animalType;
    private final boolean bobbleHead;

    public LPS(String id, String name, double price, int stock, String animalType, boolean bobbleHead)
            throws ShopException {
        super(id, name, price, stock);
        this.animalType = InputCheck.checkText(animalType, "Animal type");
        this.bobbleHead = bobbleHead;
    }

    @Override
    public double getDiscountRate() {
        return bobbleHead ? BOBBLE_HEAD_DISCOUNT : NORMAL_DISCOUNT;
    }

    @Override
    public String getExtraInfo() {
        return "Animal: " + animalType + ", bobble head: " + (bobbleHead ? "yes" : "no");
    }

    @Override
    public String toFileLine() {
        return super.toFileLine() + ";" + animalType + ";" + bobbleHead;
    }
}
