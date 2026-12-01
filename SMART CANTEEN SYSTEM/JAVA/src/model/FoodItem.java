package model;

import java.math.BigDecimal;

/** Abstract food type; subclasses identify whether the item is vegetarian. */
public abstract class FoodItem {
    private int foodId;
    private String name;
    private String category;
    private BigDecimal price;
    private boolean available;

    public FoodItem(int foodId, String name, String category, BigDecimal price, boolean available) {
        this.foodId = foodId;
        this.name = name;
        this.category = category;
        this.price = price;
        this.available = available;
    }

    public int getFoodId() { return foodId; }
    public void setFoodId(int foodId) { this.foodId = foodId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    public abstract String getFoodTypeCode();

    public String getFoodTypeLabel() {
        return "NON_VEG".equals(getFoodTypeCode()) ? "Non-veg" : "Veg";
    }
}
