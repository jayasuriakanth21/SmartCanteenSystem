package model;

import java.math.BigDecimal;

public class VegFood extends FoodItem {
    public VegFood(int foodId, String name, String category, BigDecimal price, boolean available) {
        super(foodId, name, category, price, available);
    }

    public String getFoodTypeCode() { return "VEG"; }
}
