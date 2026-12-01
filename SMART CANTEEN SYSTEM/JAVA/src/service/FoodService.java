package service;

import dao.FoodDAO;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import model.FoodItem;

public class FoodService {
    private final FoodDAO foodDAO;
    public FoodService() { this(new FoodDAO()); }
    public FoodService(FoodDAO foodDAO) { this.foodDAO = foodDAO; }

    public List<FoodItem> getAvailableFoods() throws SQLException { return foodDAO.getFoods(false); }
    public List<FoodItem> getAllFoods() throws SQLException { return foodDAO.getFoods(true); }
    public FoodItem getFoodById(int id) throws SQLException { return foodDAO.getFoodById(id); }

    public int addFood(FoodItem food) throws SQLException {
        validateFood(food);
        return foodDAO.addFood(food);
    }

    public boolean updatePrice(int foodId, BigDecimal price) throws SQLException {
        if (foodId <= 0 || price == null || price.compareTo(BigDecimal.ZERO) <= 0 || price.compareTo(new BigDecimal("99999999.99")) > 0) {
            throw new IllegalArgumentException("Food ID and price must be valid; price must be greater than zero.");
        }
        return foodDAO.updatePrice(foodId, price.setScale(2, java.math.RoundingMode.HALF_UP));
    }

    public boolean updateAvailability(int foodId, boolean available) throws SQLException {
        if (foodId <= 0) { throw new IllegalArgumentException("Food ID must be positive."); }
        return foodDAO.updateAvailability(foodId, available);
    }

    public boolean deleteSafely(int foodId) throws SQLException {
        if (foodId <= 0) { throw new IllegalArgumentException("Food ID must be positive."); }
        return foodDAO.deleteSafely(foodId);
    }

    private void validateFood(FoodItem food) {
        if (food == null || food.getName() == null || food.getName().trim().length() == 0 || food.getName().trim().length() > 100) {
            throw new IllegalArgumentException("Food name must contain 1-100 characters.");
        }
        if (food.getCategory() == null || food.getCategory().trim().length() == 0 || food.getCategory().trim().length() > 50) {
            throw new IllegalArgumentException("Category must contain 1-50 characters.");
        }
        if (food.getPrice() == null || food.getPrice().compareTo(BigDecimal.ZERO) <= 0 || food.getPrice().compareTo(new BigDecimal("99999999.99")) > 0) {
            throw new IllegalArgumentException("Price must be greater than zero and within the allowed range.");
        }
        food.setName(food.getName().trim());
        food.setCategory(food.getCategory().trim());
        food.setPrice(food.getPrice().setScale(2, java.math.RoundingMode.HALF_UP));
    }
}
