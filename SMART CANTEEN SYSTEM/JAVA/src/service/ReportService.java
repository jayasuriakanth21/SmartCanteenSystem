package service;

import dao.ReportDAO;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Map;
import util.MoneyUtil;

public class ReportService {
    private final ReportDAO reportDAO;
    public ReportService() { this(new ReportDAO()); }
    public ReportService(ReportDAO reportDAO) { this.reportDAO = reportDAO; }

    public void displaySalesReport() throws SQLException {
        System.out.println();
        System.out.println("================ SALES REPORT ================");
        System.out.println("Total orders created: " + reportDAO.getTotalOrders());
        BigDecimal sales = reportDAO.getSuccessfulSales();
        System.out.println("Net successful sales: Rs. " + MoneyUtil.format(sales));
        System.out.println("Orders awaiting preparation / completion: "
                + reportDAO.getOrdersInStatuses("PLACED", "PREPARING", "READY", "PENDING_PAYMENT"));
        System.out.println("Completed orders: " + reportDAO.getOrdersInStatuses("COMPLETED", "COMPLETED", "COMPLETED", "COMPLETED"));

        System.out.println("\nMost popular food items (paid, non-cancelled orders):");
        Map<String, Long> popular = reportDAO.getPopularItems();
        if (popular.isEmpty()) {
            System.out.println("  No successful sales yet.");
        } else {
            for (Map.Entry<String, Long> entry : popular.entrySet()) {
                System.out.println("  " + entry.getKey() + " - " + entry.getValue().longValue() + " sold");
            }
        }

        System.out.println("\nDaily sales (most recent 7 sales dates):");
        Map<String, BigDecimal> daily = reportDAO.getDailySales();
        if (daily.isEmpty()) {
            System.out.println("  No daily sales to report.");
        } else {
            for (Map.Entry<String, BigDecimal> entry : daily.entrySet()) {
                System.out.println("  " + entry.getKey() + " : Rs. " + MoneyUtil.format(entry.getValue()));
            }
        }
        System.out.println("===============================================");
    }
}
