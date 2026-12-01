package dao;

import database.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Updates simulated payment state together with the corresponding order state. */
public class PaymentDAO {
    public boolean completeSimulatedPayment(long orderId, boolean successful, String transactionReference) throws SQLException {
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                String currentStatus;
                try (PreparedStatement select = connection.prepareStatement(
                        "SELECT payment_status FROM payments WHERE order_id = ? FOR UPDATE")) {
                    select.setLong(1, orderId);
                    try (ResultSet result = select.executeQuery()) {
                        if (!result.next()) {
                            connection.rollback();
                            return false;
                        }
                        currentStatus = result.getString(1);
                    }
                }
                if (!"PENDING".equals(currentStatus)) {
                    connection.rollback();
                    return false;
                }
                String paymentStatus = successful ? "SUCCESS" : "FAILED";
                String orderStatus = successful ? "PLACED" : "PAYMENT_FAILED";
                String updatePayment = "UPDATE payments SET payment_status = ?, transaction_ref = ?, "
                        + "paid_at = CASE WHEN ? = 'SUCCESS' THEN CURRENT_TIMESTAMP ELSE NULL END "
                        + "WHERE order_id = ? AND payment_status = 'PENDING'";
                try (PreparedStatement update = connection.prepareStatement(updatePayment)) {
                    update.setString(1, paymentStatus);
                    update.setString(2, successful ? transactionReference : null);
                    update.setString(3, paymentStatus);
                    update.setLong(4, orderId);
                    if (update.executeUpdate() != 1) {
                        connection.rollback();
                        return false;
                    }
                }
                try (PreparedStatement updateOrder = connection.prepareStatement(
                        "UPDATE orders SET order_status = ? WHERE order_id = ? AND order_status = 'PENDING_PAYMENT'")) {
                    updateOrder.setString(1, orderStatus);
                    updateOrder.setLong(2, orderId);
                    if (updateOrder.executeUpdate() != 1) {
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
}
