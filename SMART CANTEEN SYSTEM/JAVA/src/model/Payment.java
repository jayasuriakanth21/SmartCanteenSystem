package model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Payment {
    private long paymentId;
    private long orderId;
    private String method;
    private BigDecimal amount;
    private String status;
    private String transactionReference;
    private Timestamp paidAt;

    public Payment(long paymentId, long orderId, String method, BigDecimal amount,
                   String status, String transactionReference, Timestamp paidAt) {
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.method = method;
        this.amount = amount;
        this.status = status;
        this.transactionReference = transactionReference;
        this.paidAt = paidAt;
    }

    public long getPaymentId() { return paymentId; }
    public long getOrderId() { return orderId; }
    public String getMethod() { return method; }
    public BigDecimal getAmount() { return amount; }
    public String getStatus() { return status; }
    public String getTransactionReference() { return transactionReference; }
    public Timestamp getPaidAt() { return paidAt; }
}
