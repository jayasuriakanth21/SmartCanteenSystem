package model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class Order {
    private long orderId;
    private long customerId;
    private String customerName;
    private Timestamp orderDate;
    private BigDecimal totalAmount;
    private String orderStatus;
    private List<OrderItem> items;
    private Payment payment;

    public Order(long orderId, long customerId, String customerName, Timestamp orderDate,
                 BigDecimal totalAmount, String orderStatus, List<OrderItem> items, Payment payment) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.orderDate = orderDate;
        this.totalAmount = totalAmount;
        this.orderStatus = orderStatus;
        this.items = items == null ? new ArrayList<OrderItem>() : new ArrayList<OrderItem>(items);
        this.payment = payment;
    }

    public long getOrderId() { return orderId; }
    public long getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public Timestamp getOrderDate() { return orderDate; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public String getOrderStatus() { return orderStatus; }
    public List<OrderItem> getItems() { return new ArrayList<OrderItem>(items); }
    public Payment getPayment() { return payment; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }
}
