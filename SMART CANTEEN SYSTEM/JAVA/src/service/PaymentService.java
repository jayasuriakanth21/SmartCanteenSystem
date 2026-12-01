package service;

import dao.PaymentDAO;
import java.sql.SQLException;

public class PaymentService {
    private final PaymentDAO paymentDAO;
    public PaymentService() { this(new PaymentDAO()); }
    public PaymentService(PaymentDAO paymentDAO) { this.paymentDAO = paymentDAO; }

    public boolean completeSimulatedPayment(long orderId, boolean successful) throws SQLException {
        String reference = successful ? "SIM-" + orderId + "-" + System.currentTimeMillis() : null;
        return paymentDAO.completeSimulatedPayment(orderId, successful, reference);
    }
}
