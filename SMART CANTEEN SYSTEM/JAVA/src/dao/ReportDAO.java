package dao;

import database.DBConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public class ReportDAO {
    public long getTotalOrders() throws SQLException {
        return getLong("SELECT COUNT(*) FROM orders");
    }

    public BigDecimal getSuccessfulSales() throws SQLException {
        String sql = "SELECT COALESCE(SUM(p.amount), 0.00) FROM payments p "
                + "INNER JOIN orders o ON o.order_id = p.order_id "
                + "WHERE p.payment_status = 'SUCCESS' AND o.order_status <> 'CANCELLED'";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getBigDecimal(1);
        }
    }

    public long getOrdersInStatuses(String first, String second, String third, String fourth) throws SQLException {
        String sql = "SELECT COUNT(*) FROM orders WHERE order_status IN (?, ?, ?, ?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, first);
            statement.setString(2, second);
            statement.setString(3, third);
            statement.setString(4, fourth);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getLong(1);
            }
        }
    }

    public Map<String, Long> getPopularItems() throws SQLException {
        Map<String, Long> popular = new LinkedHashMap<String, Long>();
        String sql = "SELECT oi.food_name_snapshot, SUM(oi.quantity) AS quantity_sold "
                + "FROM order_items oi INNER JOIN orders o ON o.order_id = oi.order_id "
                + "INNER JOIN payments p ON p.order_id = o.order_id "
                + "WHERE p.payment_status = 'SUCCESS' AND o.order_status <> 'CANCELLED' "
                + "GROUP BY oi.food_id, oi.food_name_snapshot ORDER BY quantity_sold DESC, oi.food_name_snapshot LIMIT 5";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                popular.put(result.getString("food_name_snapshot"), result.getLong("quantity_sold"));
            }
        }
        return popular;
    }

    public Map<String, BigDecimal> getDailySales() throws SQLException {
        Map<String, BigDecimal> daily = new LinkedHashMap<String, BigDecimal>();
        String sql = "SELECT DATE(p.paid_at) AS sales_day, SUM(p.amount) AS amount "
                + "FROM payments p INNER JOIN orders o ON o.order_id = p.order_id "
                + "WHERE p.payment_status = 'SUCCESS' AND o.order_status <> 'CANCELLED' AND p.paid_at IS NOT NULL "
                + "GROUP BY DATE(p.paid_at) ORDER BY sales_day DESC LIMIT 7";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                daily.put(result.getDate("sales_day").toString(), result.getBigDecimal("amount"));
            }
        }
        return daily;
    }

    private long getLong(String sql) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getLong(1);
        }
    }
}
