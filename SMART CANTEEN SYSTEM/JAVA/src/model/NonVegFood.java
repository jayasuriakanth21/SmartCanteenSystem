package model;

import java.math.BigDecimal;

public class NonVegFood extends FoodItem {
    public NonVegFood(int foodId, String name, String category, BigDecimal price, boolean available) {
        super(foodId, name, category, price, available);
    }

    public String getFoodTypeCode() { return "NON_VEG"; }
}
