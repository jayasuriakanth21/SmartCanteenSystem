package service;

import dao.OrderDAO;
import java.sql.SQLException;
import java.util.List;
import model.Customer;
import model.Order;
import model.OrderItem;

public class OrderService {
    private final OrderDAO orderDAO;
    public OrderService() { this(new OrderDAO()); }
    public OrderService(OrderDAO orderDAO) { this.orderDAO = orderDAO; }

    public Order placeOrder(Customer customer, List<OrderItem> items, String paymentMethod) throws SQLException {
        if (customer == null) { throw new IllegalArgumentException("Please log in as a customer first."); }
        if (items == null || items.isEmpty()) { throw new IllegalArgumentException("Add at least one food item to the order."); }
        if (!"CASH".equals(paymentMethod) && !"UPI".equals(paymentMethod)) {
            throw new IllegalArgumentException("Choose Cash or UPI as the simulated payment method.");
        }
        for (int i = 0; i < items.size(); i++) {
            OrderItem item = items.get(i);
            if (item == null || item.getFoodId() <= 0 || item.getQuantity() < 1 || item.getQuantity() > 100) {
                throw new IllegalArgumentException("Food ID and quantity must be valid. Quantity limit: 100 per item.");
            }
        }
        return orderDAO.createPendingOrder(customer, items, paymentMethod);
    }

    public List<Order> getCustomerOrders(long customerId) throws SQLException {
        return orderDAO.getCustomerOrders(customerId);
    }

    public Order getCustomerOrderDetails(long orderId, long customerId) throws SQLException {
        if (orderId <= 0) { throw new IllegalArgumentException("Order ID must be positive."); }
        return orderDAO.getCustomerOrderDetails(orderId, customerId);
    }

    public boolean cancelCustomerOrder(long orderId, long customerId) throws SQLException {
        if (orderId <= 0) { throw new IllegalArgumentException("Order ID must be positive."); }
        return orderDAO.cancelOrderForCustomer(orderId, customerId);
    }

    public List<Order> getAllOrders() throws SQLException {
        return orderDAO.getAllOrders();
    }

    public Order getOrderDetailsForAdmin(long orderId) throws SQLException {
        if (orderId <= 0) { throw new IllegalArgumentException("Order ID must be positive."); }
        return orderDAO.getOrderDetailsForAdmin(orderId);
    }

    public boolean updateOrderStatusForAdmin(long orderId, String status) throws SQLException {
        if (orderId <= 0) { throw new IllegalArgumentException("Order ID must be positive."); }
        if (status == null) { throw new IllegalArgumentException("Order status is required."); }
        return orderDAO.updateOrderStatusForAdmin(orderId, status.trim().toUpperCase());
    }
}
