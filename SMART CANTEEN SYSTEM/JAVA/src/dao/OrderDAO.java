package dao;

import database.DBConnection;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import model.Customer;
import model.Order;
import model.OrderItem;
import model.Payment;

/** Order persistence, including transactional order creation and cancellation. */
public class OrderDAO {
    private static final String ORDER_SELECT =
            "SELECT o.order_id, o.customer_id, u.full_name AS customer_name, o.order_date, "
            + "o.total_amount, o.order_status, p.payment_id, p.payment_method, "
            + "p.amount AS payment_amount, p.payment_status, p.transaction_ref, p.paid_at "
            + "FROM orders o INNER JOIN users u ON u.user_id = o.customer_id "
            + "LEFT JOIN payments p ON p.order_id = o.order_id ";

    public Order createPendingOrder(Customer customer, List<OrderItem> requestedItems, String paymentMethod) throws SQLException {
        if (customer == null || requestedItems == null || requestedItems.isEmpty()) {
            throw new SQLException("Cannot create an order without a customer and at least one item.");
        }
        if (!"CASH".equals(paymentMethod) && !"UPI".equals(paymentMethod)) {
            throw new SQLException("Unsupported payment method.");
        }

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                List<OrderItem> actualItems = new ArrayList<OrderItem>();
                BigDecimal total = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
                String foodSql = "SELECT name, price, is_available FROM food_items WHERE food_id = ? FOR UPDATE";
                for (int i = 0; i < requestedItems.size(); i++) {
                    OrderItem requested = requestedItems.get(i);
                    if (requested == null || requested.getFoodId() <= 0 || requested.getQuantity() < 1 || requested.getQuantity() > 100) {
                        throw new SQLException("Invalid food or quantity in the cart.");
                    }
                    try (PreparedStatement foodStatement = connection.prepareStatement(foodSql)) {
                        foodStatement.setInt(1, requested.getFoodId());
                        try (ResultSet foodResult = foodStatement.executeQuery()) {
                            if (!foodResult.next()) {
                                throw new SQLException("Food ID " + requested.getFoodId() + " no longer exists.");
                            }
                            if (!foodResult.getBoolean("is_available")) {
                                throw new SQLException("Food item '" + foodResult.getString("name") + "' is currently unavailable.");
                            }
                            String foodName = foodResult.getString("name");
                            BigDecimal unitPrice = foodResult.getBigDecimal("price").setScale(2, RoundingMode.HALF_UP);
                            BigDecimal subtotal = unitPrice.multiply(new BigDecimal(requested.getQuantity())).setScale(2, RoundingMode.HALF_UP);
                            total = total.add(subtotal).setScale(2, RoundingMode.HALF_UP);
                            actualItems.add(new OrderItem(requested.getFoodId(), foodName, requested.getQuantity(), unitPrice, subtotal));
                        }
                    }
                }
                if (total.compareTo(new BigDecimal("99999999.99")) > 0) {
                    throw new SQLException("The order total is above the supported limit.");
                }

                long orderId;
                String insertOrder = "INSERT INTO orders (customer_id, total_amount, order_status) VALUES (?, ?, 'PENDING_PAYMENT')";
                try (PreparedStatement statement = connection.prepareStatement(insertOrder, Statement.RETURN_GENERATED_KEYS)) {
                    statement.setLong(1, customer.getUserId());
                    statement.setBigDecimal(2, total);
                    statement.executeUpdate();
                    try (ResultSet keys = statement.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Could not generate an order ID.");
                        }
                        orderId = keys.getLong(1);
                    }
                }

                String insertItem = "INSERT INTO order_items (order_id, food_id, food_name_snapshot, quantity, unit_price, subtotal) VALUES (?, ?, ?, ?, ?, ?)";
                try (PreparedStatement statement = connection.prepareStatement(insertItem)) {
                    for (int i = 0; i < actualItems.size(); i++) {
                        OrderItem item = actualItems.get(i);
                        statement.setLong(1, orderId);
                        statement.setInt(2, item.getFoodId());
                        statement.setString(3, item.getFoodName());
                        statement.setInt(4, item.getQuantity());
                        statement.setBigDecimal(5, item.getUnitPrice());
                        statement.setBigDecimal(6, item.getSubtotal());
                        statement.addBatch();
                    }
                    statement.executeBatch();
                }

                String insertPayment = "INSERT INTO payments (order_id, payment_method, amount, payment_status) VALUES (?, ?, ?, 'PENDING')";
                try (PreparedStatement statement = connection.prepareStatement(insertPayment)) {
                    statement.setLong(1, orderId);
                    statement.setString(2, paymentMethod);
                    statement.setBigDecimal(3, total);
                    statement.executeUpdate();
                }
                connection.commit();
                Payment payment = new Payment(0, orderId, paymentMethod, total, "PENDING", null, null);
                return new Order(orderId, customer.getUserId(), customer.getFullName(),
                        new Timestamp(System.currentTimeMillis()), total, "PENDING_PAYMENT", actualItems, payment);
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    public List<Order> getCustomerOrders(long customerId) throws SQLException {
        String sql = ORDER_SELECT + "WHERE o.customer_id = ? ORDER BY o.order_date DESC, o.order_id DESC";
        List<Order> orders = new ArrayList<Order>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, customerId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    orders.add(mapOrder(result, new ArrayList<OrderItem>()));
                }
            }
        }
        return orders;
    }

    public List<Order> getAllOrders() throws SQLException {
        String sql = ORDER_SELECT + "ORDER BY o.order_date DESC, o.order_id DESC";
        List<Order> orders = new ArrayList<Order>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                orders.add(mapOrder(result, new ArrayList<OrderItem>()));
            }
        }
        return orders;
    }

    public Order getCustomerOrderDetails(long orderId, long customerId) throws SQLException {
        String sql = ORDER_SELECT + "WHERE o.order_id = ? AND o.customer_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, orderId);
            statement.setLong(2, customerId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                Order header = mapOrder(result, new ArrayList<OrderItem>());
                return new Order(header.getOrderId(), header.getCustomerId(), header.getCustomerName(),
                        header.getOrderDate(), header.getTotalAmount(), header.getOrderStatus(),
                        loadItems(connection, orderId), header.getPayment());
            }
        }
    }

    public Order getOrderDetailsForAdmin(long orderId) throws SQLException {
        String sql = ORDER_SELECT + "WHERE o.order_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, orderId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                Order header = mapOrder(result, new ArrayList<OrderItem>());
                return new Order(header.getOrderId(), header.getCustomerId(), header.getCustomerName(),
                        header.getOrderDate(), header.getTotalAmount(), header.getOrderStatus(),
                        loadItems(connection, orderId), header.getPayment());
            }
        }
    }

    private List<OrderItem> loadItems(Connection connection, long orderId) throws SQLException {
        List<OrderItem> items = new ArrayList<OrderItem>();
        String sql = "SELECT food_id, food_name_snapshot, quantity, unit_price, subtotal FROM order_items WHERE order_id = ? ORDER BY order_item_id";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, orderId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    items.add(new OrderItem(result.getInt("food_id"), result.getString("food_name_snapshot"),
                            result.getInt("quantity"), result.getBigDecimal("unit_price"), result.getBigDecimal("subtotal")));
                }
            }
        }
        return items;
    }

    private Order mapOrder(ResultSet result, List<OrderItem> items) throws SQLException {
        long paymentId = result.getLong("payment_id");
        Payment payment = null;
        if (!result.wasNull()) {
            payment = new Payment(paymentId, result.getLong("order_id"), result.getString("payment_method"),
                    result.getBigDecimal("payment_amount"), result.getString("payment_status"),
                    result.getString("transaction_ref"), result.getTimestamp("paid_at"));
        }
        return new Order(result.getLong("order_id"), result.getLong("customer_id"), result.getString("customer_name"),
                result.getTimestamp("order_date"), result.getBigDecimal("total_amount"),
                result.getString("order_status"), items, payment);
    }

    /** Customer cancellation is limited to PLACED orders; refund is simulated in the payment record. */
    public boolean cancelOrderForCustomer(long orderId, long customerId) throws SQLException {
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                String status = null;
                try (PreparedStatement statement = connection.prepareStatement(
                        "SELECT order_status FROM orders WHERE order_id = ? AND customer_id = ? FOR UPDATE")) {
                    statement.setLong(1, orderId);
                    statement.setLong(2, customerId);
                    try (ResultSet result = statement.executeQuery()) {
                        if (result.next()) { status = result.getString(1); }
                    }
                }
                if (!"PLACED".equals(status)) {
                    connection.rollback();
                    return false;
                }
                try (PreparedStatement refund = connection.prepareStatement(
                        "UPDATE payments SET payment_status = 'REFUNDED' WHERE order_id = ? AND payment_status = 'SUCCESS'")) {
                    refund.setLong(1, orderId);
                    refund.executeUpdate();
                }
                try (PreparedStatement update = connection.prepareStatement(
                        "UPDATE orders SET order_status = 'CANCELLED' WHERE order_id = ? AND customer_id = ? AND order_status = 'PLACED'")) {
                    update.setLong(1, orderId);
                    update.setLong(2, customerId);
                    if (update.executeUpdate() != 1) {
                        connection.rollback();
                        return false;
                    }
                }
                connection.commit();
                return true;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    /** Permitted transitions: PLACED -> PREPARING/CANCELLED, PREPARING -> READY/CANCELLED, READY -> COMPLETED. */
    public boolean updateOrderStatusForAdmin(long orderId, String targetStatus) throws SQLException {
        if (!"PREPARING".equals(targetStatus) && !"READY".equals(targetStatus)
                && !"COMPLETED".equals(targetStatus) && !"CANCELLED".equals(targetStatus)) {
            throw new IllegalArgumentException("Unsupported order status.");
        }
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                String currentStatus = null;
                try (PreparedStatement statement = connection.prepareStatement(
                        "SELECT order_status FROM orders WHERE order_id = ? FOR UPDATE")) {
                    statement.setLong(1, orderId);
                    try (ResultSet result = statement.executeQuery()) {
                        if (result.next()) { currentStatus = result.getString(1); }
                    }
                }
                if (!isAllowedTransition(currentStatus, targetStatus)) {
                    connection.rollback();
                    return false;
                }
                if ("CANCELLED".equals(targetStatus)) {
                    try (PreparedStatement refund = connection.prepareStatement(
                            "UPDATE payments SET payment_status = 'REFUNDED' WHERE order_id = ? AND payment_status = 'SUCCESS'")) {
                        refund.setLong(1, orderId);
                        refund.executeUpdate();
                    }
                }
                try (PreparedStatement update = connection.prepareStatement("UPDATE orders SET order_status = ? WHERE order_id = ?")) {
                    update.setString(1, targetStatus);
                    update.setLong(2, orderId);
                    if (update.executeUpdate() != 1) {
                        connection.rollback();
                        return false;
                    }
                }
                connection.commit();
                return true;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    private boolean isAllowedTransition(String current, String target) {
        if (current == null || target == null) { return false; }
        if ("PLACED".equals(current)) {
            return "PREPARING".equals(target) || "CANCELLED".equals(target);
        }
        if ("PREPARING".equals(current)) {
            return "READY".equals(target) || "CANCELLED".equals(target);
        }
        if ("READY".equals(current)) {
            return "COMPLETED".equals(target);
        }
        return false;
    }
}
