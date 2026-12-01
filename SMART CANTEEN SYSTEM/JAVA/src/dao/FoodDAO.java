package dao;

import database.DBConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.FoodItem;
import model.NonVegFood;
import model.VegFood;

public class FoodDAO {
    public List<FoodItem> getFoods(boolean includeUnavailable) throws SQLException {
        String sql = "SELECT food_id, name, category, food_type, price, is_available FROM food_items";
        if (!includeUnavailable) {
            sql += " WHERE is_available = 1";
        }
        sql += " ORDER BY category, name";
        List<FoodItem> foods = new ArrayList<FoodItem>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                foods.add(mapFood(result));
            }
        }
        return foods;
    }

    public FoodItem getFoodById(int foodId) throws SQLException {
        String sql = "SELECT food_id, name, category, food_type, price, is_available FROM food_items WHERE food_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, foodId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? mapFood(result) : null;
            }
        }
    }

    private FoodItem mapFood(ResultSet result) throws SQLException {
        int id = result.getInt("food_id");
        String name = result.getString("name");
        String category = result.getString("category");
        String type = result.getString("food_type");
        BigDecimal price = result.getBigDecimal("price");
        boolean available = result.getBoolean("is_available");
        if ("NON_VEG".equals(type)) {
            return new NonVegFood(id, name, category, price, available);
        }
        return new VegFood(id, name, category, price, available);
    }

    public int addFood(FoodItem food) throws SQLException {
        String sql = "INSERT INTO food_items (name, category, food_type, price, is_available) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, food.getName());
            statement.setString(2, food.getCategory());
            statement.setString(3, food.getFoodTypeCode());
            statement.setBigDecimal(4, food.getPrice());
            statement.setBoolean(5, food.isAvailable());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("The database did not return a new food ID.");
    }

    public boolean updatePrice(int foodId, BigDecimal price) throws SQLException {
        String sql = "UPDATE food_items SET price = ? WHERE food_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBigDecimal(1, price);
            statement.setInt(2, foodId);
            return statement.executeUpdate() == 1;
        }
    }

    public boolean updateAvailability(int foodId, boolean available) throws SQLException {
        String sql = "UPDATE food_items SET is_available = ? WHERE food_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBoolean(1, available);
            statement.setInt(2, foodId);
            return statement.executeUpdate() == 1;
        }
    }

    /** Prevents deletion if an item is part of an order's historical bill. */
    public boolean deleteSafely(int foodId) throws SQLException {
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                String checkSql = "SELECT COUNT(*) FROM order_items WHERE food_id = ?";
                int references;
                try (PreparedStatement check = connection.prepareStatement(checkSql)) {
                    check.setInt(1, foodId);
                    try (ResultSet result = check.executeQuery()) {
                        result.next();
                        references = result.getInt(1);
                    }
                }
                if (references > 0) {
                    connection.rollback();
                    return false;
                }
                try (PreparedStatement delete = connection.prepareStatement("DELETE FROM food_items WHERE food_id = ?")) {
                    delete.setInt(1, foodId);
                    boolean deleted = delete.executeUpdate() == 1;
                    connection.commit();
                    return deleted;
                }
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }
}
