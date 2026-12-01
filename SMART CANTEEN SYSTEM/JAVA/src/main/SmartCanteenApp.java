package main;

import database.DBConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import model.Admin;
import model.Customer;
import model.FoodItem;
import model.NonVegFood;
import model.Order;
import model.OrderItem;
import model.Payment;
import model.User;
import model.VegFood;
import service.FoodService;
import service.OrderService;
import service.PaymentService;
import service.ReportService;
import service.UserService;
import util.InputUtil;
import util.MoneyUtil;

/** Main menu-driven console program. */
public class SmartCanteenApp {
    private final Scanner scanner = new Scanner(System.in);
    private final UserService userService = new UserService();
    private final FoodService foodService = new FoodService();
    private final OrderService orderService = new OrderService();
    private final PaymentService paymentService = new PaymentService();
    private final ReportService reportService = new ReportService();
    private Customer loggedInCustomer;

    public static void main(String[] args) {
        new SmartCanteenApp().start();
    }

    public void start() {
        try (Connection ignored = DBConnection.getConnection()) {
            System.out.println("Database connection successful.");
        } catch (SQLException e) {
            printDatabaseError(e);
            return;
        }

        try {
            createInitialAdminIfNeeded();
            boolean running = true;
            while (running) {
                showMainMenu();
                int maximum = loggedInCustomer == null ? 8 : 9;
                int choice = InputUtil.readInt(scanner, "Choose an option: ", 1, maximum);
                switch (choice) {
                    case 1:
                        registerCustomer();
                        break;
                    case 2:
                        customerLogin();
                        break;
                    case 3:
                        adminLogin();
                        break;
                    case 4:
                        displayFoodItems(false);
                        break;
                    case 5:
                        placeOrder();
                        break;
                    case 6:
                        viewMyOrders();
                        break;
                    case 7:
                        cancelOrder();
                        break;
                    case 8:
                        running = false;
                        System.out.println("Thank you for using Smart Canteen Management System.");
                        break;
                    case 9:
                        loggedInCustomer = null;
                        System.out.println("You have been logged out.");
                        break;
                    default:
                        System.out.println("Invalid menu option.");
                }
            }
        } catch (SQLException e) {
            printDatabaseError(e);
        } finally {
            scanner.close();
        }
    }

    private void createInitialAdminIfNeeded() throws SQLException {
        if (userService.adminExists()) {
            return;
        }
        System.out.println();
        System.out.println("No administrator account was found.");
        System.out.println("Create the first administrator now. The password will be stored as a salted hash.");
        while (true) {
            String name = InputUtil.readText(scanner, "Administrator full name: ");
            String phone = InputUtil.readText(scanner, "Phone number: ");
            String username = InputUtil.readText(scanner, "Administrator username (4-40 chars): ");
            char[] password = InputUtil.readPassword(scanner, "Password (8-128 characters): ").toCharArray();
            char[] confirm = InputUtil.readPassword(scanner, "Confirm password: ").toCharArray();
            if (!java.util.Arrays.equals(password, confirm)) {
                java.util.Arrays.fill(password, '\0');
                java.util.Arrays.fill(confirm, '\0');
                System.out.println("Passwords do not match. Try again.");
                continue;
            }
            try {
                Admin admin = userService.createInitialAdmin(name, phone, username, password);
                java.util.Arrays.fill(password, '\0');
                java.util.Arrays.fill(confirm, '\0');
                System.out.println("Initial administrator created: " + admin.getUsername());
                System.out.println("You can now use Admin Login.");
                return;
            } catch (IllegalArgumentException e) {
                java.util.Arrays.fill(password, '\0');
                java.util.Arrays.fill(confirm, '\0');
                System.out.println("Could not create administrator: " + e.getMessage());
                System.out.println("Please enter the details again.");
            }
        }
    }

    private void showMainMenu() {
        System.out.println();
        System.out.println("=============================================");
        System.out.println("       SMART CANTEEN MANAGEMENT SYSTEM       ");
        if (loggedInCustomer != null) {
            System.out.println("Logged in as: " + loggedInCustomer.getFullName() + " (" + loggedInCustomer.getUsername() + ")");
        }
        System.out.println("=============================================");
        System.out.println("1. Customer Registration");
        System.out.println("2. Customer Login");
        System.out.println("3. Admin Login");
        System.out.println("4. View Food Menu");
        System.out.println("5. Place Order");
        System.out.println("6. View My Orders");
        System.out.println("7. Cancel Order (only if eligible)");
        System.out.println("8. Exit");
        if (loggedInCustomer != null) {
            System.out.println("9. Customer Logout");
        }
    }

    private void registerCustomer() {
        System.out.println("\n--- Customer Registration ---");
        String name = InputUtil.readText(scanner, "Full name: ");
        String phone = InputUtil.readText(scanner, "Phone number: ");
        String username = InputUtil.readText(scanner, "Username (4-40 letters/numbers/underscore/dot): ");
        char[] password = InputUtil.readPassword(scanner, "Password (8-128 characters): ").toCharArray();
        char[] confirm = InputUtil.readPassword(scanner, "Confirm password: ").toCharArray();
        if (!java.util.Arrays.equals(password, confirm)) {
            java.util.Arrays.fill(password, '\0');
            java.util.Arrays.fill(confirm, '\0');
            System.out.println("Registration failed: passwords do not match.");
            return;
        }
        try {
            Customer customer = userService.registerCustomer(name, phone, username, password);
            System.out.println("Registration successful. Your customer ID is " + customer.getUserId() + ". Please log in.");
        } catch (IllegalArgumentException e) {
            System.out.println("Registration failed: " + e.getMessage());
        } catch (SQLException e) {
            printDatabaseError(e);
        } finally {
            java.util.Arrays.fill(password, '\0');
            java.util.Arrays.fill(confirm, '\0');
        }
    }

    private void customerLogin() {
        System.out.println("\n--- Customer Login ---");
        String username = InputUtil.readText(scanner, "Username: ");
        char[] password = InputUtil.readPassword(scanner, "Password: ").toCharArray();
        try {
            User user = userService.login(username, password);
            if (user instanceof Customer) {
                loggedInCustomer = (Customer) user;
                System.out.println("Welcome, " + loggedInCustomer.getFullName() + ".");
            } else if (user instanceof Admin) {
                System.out.println("This is an administrator account. Choose Admin Login instead.");
            } else {
                System.out.println("Invalid username or password.");
            }
        } catch (SQLException e) {
            printDatabaseError(e);
        } finally {
            java.util.Arrays.fill(password, '\0');
        }
    }

    private void adminLogin() {
        System.out.println("\n--- Admin Login ---");
        String username = InputUtil.readText(scanner, "Administrator username: ");
        char[] password = InputUtil.readPassword(scanner, "Password: ").toCharArray();
        try {
            User user = userService.login(username, password);
            if (user instanceof Admin) {
                System.out.println("Welcome, " + user.getFullName() + ". Administrator access granted.");
                loggedInCustomer = null;
                adminMenu((Admin) user);
            } else {
                System.out.println("Invalid administrator credentials.");
            }
        } catch (SQLException e) {
            printDatabaseError(e);
        } finally {
            java.util.Arrays.fill(password, '\0');
        }
    }

    private void displayFoodItems(boolean includeUnavailable) {
        try {
            List<FoodItem> foods = includeUnavailable ? foodService.getAllFoods() : foodService.getAvailableFoods();
            if (foods.isEmpty()) {
                System.out.println("No food items found.");
                return;
            }
            System.out.println();
            System.out.printf("%-8s %-25s %-18s %-12s %-12s %-12s%n", "ID", "Food", "Category", "Type", "Price (Rs)", "Availability");
            System.out.println("--------------------------------------------------------------------------------------");
            for (int i = 0; i < foods.size(); i++) {
                FoodItem food = foods.get(i);
                System.out.printf("%-8d %-25s %-18s %-12s %-12s %-12s%n",
                        food.getFoodId(), truncate(food.getName(), 24), truncate(food.getCategory(), 17),
                        food.getFoodTypeLabel(), MoneyUtil.format(food.getPrice()), food.isAvailable() ? "Available" : "No");
            }
        } catch (SQLException e) {
            printDatabaseError(e);
        }
    }

    private void placeOrder() {
        if (loggedInCustomer == null) {
            System.out.println("Please use Customer Login before placing an order.");
            return;
        }
        try {
            List<FoodItem> foods = foodService.getAvailableFoods();
            if (foods.isEmpty()) {
                System.out.println("There are no available food items to order.");
                return;
            }
            Map<Integer, FoodItem> catalog = new HashMap<Integer, FoodItem>();
            for (int i = 0; i < foods.size(); i++) { catalog.put(foods.get(i).getFoodId(), foods.get(i)); }
            displayFoodsFromList(foods);

            Map<Integer, Integer> cart = new LinkedHashMap<Integer, Integer>();
            System.out.println("Enter a Food ID to add an item. Enter 0 when the cart is complete.");
            while (true) {
                int foodId = InputUtil.readInt(scanner, "Food ID (0 = done): ", 0, Integer.MAX_VALUE);
                if (foodId == 0) { break; }
                if (!catalog.containsKey(foodId)) {
                    System.out.println("That food ID is not available. Choose an ID from the menu.");
                    continue;
                }
                int quantity = InputUtil.readInt(scanner, "Quantity (1-100): ", 1, 100);
                int previous = cart.containsKey(foodId) ? cart.get(foodId).intValue() : 0;
                if (previous + quantity > 100) {
                    System.out.println("The maximum quantity per food item is 100. Existing cart quantity was kept.");
                    continue;
                }
                cart.put(foodId, Integer.valueOf(previous + quantity));
                System.out.println(catalog.get(foodId).getName() + " added. Cart quantity: " + cart.get(foodId));
            }
            if (cart.isEmpty()) {
                System.out.println("The cart is empty. No order was created.");
                return;
            }
            System.out.println("\n--- Order Summary (menu estimate) ---");
            BigDecimal estimate = BigDecimal.ZERO;
            for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
                FoodItem food = catalog.get(entry.getKey());
                BigDecimal subtotal = food.getPrice().multiply(new BigDecimal(entry.getValue().intValue()));
                estimate = estimate.add(subtotal);
                System.out.println(food.getName() + " x " + entry.getValue() + " @ Rs. "
                        + MoneyUtil.format(food.getPrice()) + " = Rs. " + MoneyUtil.format(subtotal));
            }
            System.out.println("Estimated total: Rs. " + MoneyUtil.format(estimate));
            if (!InputUtil.readYesNo(scanner, "Confirm this order?")) {
                System.out.println("Order cancelled before saving.");
                return;
            }

            System.out.println("Payment method: 1. Cash  2. UPI (simulation only)");
            int paymentChoice = InputUtil.readInt(scanner, "Choose payment method: ", 1, 2);
            String method = paymentChoice == 1 ? "CASH" : "UPI";
            List<OrderItem> requestedItems = new ArrayList<OrderItem>();
            for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
                requestedItems.add(new OrderItem(entry.getKey().intValue(), entry.getValue().intValue()));
            }
            Order order = orderService.placeOrder(loggedInCustomer, requestedItems, method);
            System.out.println("\nOrder saved with ID " + order.getOrderId() + ". Current prices were rechecked in the database.");
            printOrderDetails(order);

            boolean paymentSucceeded;
            if ("CASH".equals(method)) {
                paymentSucceeded = InputUtil.readYesNo(scanner, "Simulate that cash was received successfully?");
            } else {
                paymentSucceeded = InputUtil.readYesNo(scanner, "Simulate a successful UPI payment?");
            }
            boolean updated = paymentService.completeSimulatedPayment(order.getOrderId(), paymentSucceeded);
            if (!updated) {
                System.out.println("Payment state could not be updated. Please review this order in order history.");
                return;
            }
            Order finalOrder = orderService.getCustomerOrderDetails(order.getOrderId(), loggedInCustomer.getUserId());
            System.out.println(paymentSucceeded ? "Simulated payment successful." : "Simulated payment failed; no payment was recorded as successful.");
            printOrderDetails(finalOrder);
        } catch (IllegalArgumentException e) {
            System.out.println("Order could not be placed: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Order could not be placed: " + e.getMessage());
        }
    }

    private void displayFoodsFromList(List<FoodItem> foods) {
        System.out.printf("%-8s %-25s %-18s %-12s %-12s%n", "ID", "Food", "Category", "Type", "Price (Rs)");
        System.out.println("-------------------------------------------------------------------------------");
        for (int i = 0; i < foods.size(); i++) {
            FoodItem food = foods.get(i);
            System.out.printf("%-8d %-25s %-18s %-12s %-12s%n", food.getFoodId(), truncate(food.getName(), 24),
                    truncate(food.getCategory(), 17), food.getFoodTypeLabel(), MoneyUtil.format(food.getPrice()));
        }
    }

    private void viewMyOrders() {
        if (loggedInCustomer == null) {
            System.out.println("Please use Customer Login to view your orders.");
            return;
        }
        try {
            List<Order> orders = orderService.getCustomerOrders(loggedInCustomer.getUserId());
            printOrderList(orders);
            if (orders.isEmpty()) { return; }
            if (InputUtil.readYesNo(scanner, "View the details of one order?")) {
                long orderId = InputUtil.readLong(scanner, "Order ID: ", 1, Long.MAX_VALUE);
                Order order = orderService.getCustomerOrderDetails(orderId, loggedInCustomer.getUserId());
                if (order == null) {
                    System.out.println("No order with that ID belongs to your account.");
                } else {
                    printOrderDetails(order);
                }
            }
        } catch (SQLException e) {
            printDatabaseError(e);
        }
    }

    private void cancelOrder() {
        if (loggedInCustomer == null) {
            System.out.println("Please use Customer Login before cancelling an order.");
            return;
        }
        long orderId = InputUtil.readLong(scanner, "Order ID to cancel: ", 1, Long.MAX_VALUE);
        try {
            Order order = orderService.getCustomerOrderDetails(orderId, loggedInCustomer.getUserId());
            if (order == null) {
                System.out.println("No order with that ID belongs to your account.");
                return;
            }
            if (!"PLACED".equals(order.getOrderStatus())) {
                System.out.println("This order cannot be cancelled. Customer cancellation is allowed only while status is PLACED.");
                return;
            }
            if (!InputUtil.readYesNo(scanner, "Cancel order " + orderId + "? A successful payment will be marked REFUNDED in this simulation")) {
                System.out.println("Cancellation skipped.");
                return;
            }
            if (orderService.cancelCustomerOrder(orderId, loggedInCustomer.getUserId())) {
                System.out.println("Order cancelled. Any successful payment is marked REFUNDED; no real funds are moved.");
            } else {
                System.out.println("Order could not be cancelled. It may have changed status or may not belong to you.");
            }
        } catch (SQLException e) {
            printDatabaseError(e);
        }
    }

    private void adminMenu(Admin admin) {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("============= ADMIN MENU =============");
            System.out.println("Administrator: " + admin.getFullName());
            System.out.println("1. Add Food Item");
            System.out.println("2. View All Food Items");
            System.out.println("3. Update Food Price");
            System.out.println("4. Update Food Availability");
            System.out.println("5. Delete Food Item Safely");
            System.out.println("6. View All Orders");
            System.out.println("7. View Order Details");
            System.out.println("8. Update Order Status");
            System.out.println("9. View Sales Report");
            System.out.println("10. Logout");
            int choice = InputUtil.readInt(scanner, "Choose an option: ", 1, 10);
            try {
                switch (choice) {
                    case 1: addFoodItem(); break;
                    case 2: displayFoodItems(true); break;
                    case 3: updateFoodPrice(); break;
                    case 4: updateFoodAvailability(); break;
                    case 5: deleteFoodItem(); break;
                    case 6: printOrderList(orderService.getAllOrders()); break;
                    case 7: viewAnyOrderDetails(); break;
                    case 8: updateOrderStatus(); break;
                    case 9: reportService.displaySalesReport(); break;
                    case 10: running = false; System.out.println("Administrator logged out."); break;
                    default: System.out.println("Invalid option.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Operation failed: " + e.getMessage());
            } catch (SQLException e) {
                printDatabaseError(e);
            }
        }
    }

    private void addFoodItem() throws SQLException {
        System.out.println("\n--- Add Food Item ---");
        String name = InputUtil.readText(scanner, "Food name: ");
        String category = InputUtil.readText(scanner, "Category (e.g. Breakfast, Main Course, Beverage): ");
        int typeChoice = InputUtil.readInt(scanner, "Type: 1. Veg  2. Non-veg: ", 1, 2);
        BigDecimal price = InputUtil.readDecimal(scanner, "Price (Rs): ", new BigDecimal("0.01"), new BigDecimal("99999999.99"));
        boolean available = InputUtil.readYesNo(scanner, "Available now?");
        FoodItem food;
        if (typeChoice == 1) {
            food = new VegFood(0, name, category, price, available);
        } else {
            food = new NonVegFood(0, name, category, price, available);
        }
        int id = foodService.addFood(food);
        System.out.println("Food item added successfully. Food ID: " + id);
    }

    private void updateFoodPrice() throws SQLException {
        int foodId = InputUtil.readInt(scanner, "Food ID: ", 1, Integer.MAX_VALUE);
        BigDecimal price = InputUtil.readDecimal(scanner, "New price (Rs): ", new BigDecimal("0.01"), new BigDecimal("99999999.99"));
        if (foodService.updatePrice(foodId, price)) {
            System.out.println("Price updated. Existing order bills retain their saved historical unit prices.");
        } else {
            System.out.println("No food item found with that ID.");
        }
    }

    private void updateFoodAvailability() throws SQLException {
        int foodId = InputUtil.readInt(scanner, "Food ID: ", 1, Integer.MAX_VALUE);
        boolean available = InputUtil.readYesNo(scanner, "Mark this item available?");
        if (foodService.updateAvailability(foodId, available)) {
            System.out.println("Food availability updated.");
        } else {
            System.out.println("No food item found with that ID.");
        }
    }

    private void deleteFoodItem() throws SQLException {
        int foodId = InputUtil.readInt(scanner, "Food ID to delete: ", 1, Integer.MAX_VALUE);
        FoodItem existing = foodService.getFoodById(foodId);
        if (existing == null) {
            System.out.println("No food item found with that ID.");
            return;
        }
        if (!InputUtil.readYesNo(scanner, "Delete '" + existing.getName() + "'?")) {
            System.out.println("Delete cancelled.");
            return;
        }
        if (foodService.deleteSafely(foodId)) {
            System.out.println("Food item deleted.");
        } else {
            System.out.println("This item is referenced by historical orders and cannot be deleted. Mark it unavailable instead.");
        }
    }

    private void viewAnyOrderDetails() throws SQLException {
        long orderId = InputUtil.readLong(scanner, "Order ID: ", 1, Long.MAX_VALUE);
        Order order = orderService.getOrderDetailsForAdmin(orderId);
        if (order == null) {
            System.out.println("Order not found.");
        } else {
            printOrderDetails(order);
        }
    }

    private void updateOrderStatus() throws SQLException {
        long orderId = InputUtil.readLong(scanner, "Order ID: ", 1, Long.MAX_VALUE);
        System.out.println("1. PREPARING  2. READY  3. COMPLETED  4. CANCELLED");
        System.out.println("Allowed transitions: PLACED -> PREPARING/CANCELLED; PREPARING -> READY/CANCELLED; READY -> COMPLETED.");
        int choice = InputUtil.readInt(scanner, "New status: ", 1, 4);
        String status = choice == 1 ? "PREPARING" : choice == 2 ? "READY" : choice == 3 ? "COMPLETED" : "CANCELLED";
        if (orderService.updateOrderStatusForAdmin(orderId, status)) {
            System.out.println("Order status updated to " + status + ".");
            if ("CANCELLED".equals(status)) {
                System.out.println("Any successful payment is marked REFUNDED in the simulation.");
            }
        } else {
            System.out.println("Status was not changed. Check that the order exists and the requested transition is allowed.");
        }
    }

    private void printOrderList(List<Order> orders) {
        System.out.println();
        if (orders == null || orders.isEmpty()) {
            System.out.println("No orders found.");
            return;
        }
        System.out.printf("%-10s %-20s %-20s %-14s %-18s %-12s%n", "Order ID", "Customer", "Order Date", "Total (Rs)", "Payment", "Status");
        System.out.println("------------------------------------------------------------------------------------------------");
        for (int i = 0; i < orders.size(); i++) {
            Order order = orders.get(i);
            Payment payment = order.getPayment();
            String paymentStatus = payment == null ? "N/A" : payment.getStatus();
            System.out.printf("%-10d %-20s %-20s %-14s %-18s %-12s%n", order.getOrderId(),
                    truncate(order.getCustomerName(), 19), order.getOrderDate() == null ? "" : order.getOrderDate().toString(),
                    MoneyUtil.format(order.getTotalAmount()), paymentStatus, order.getOrderStatus());
        }
    }

    private void printOrderDetails(Order order) {
        if (order == null) {
            System.out.println("Order not found.");
            return;
        }
        System.out.println();
        System.out.println("================ ORDER BILL ================");
        System.out.println("Order ID       : " + order.getOrderId());
        System.out.println("Customer       : " + order.getCustomerName() + " (ID " + order.getCustomerId() + ")");
        System.out.println("Order date     : " + order.getOrderDate());
        System.out.println("Order status   : " + order.getOrderStatus());
        System.out.printf("%-25s %-8s %-14s %-14s%n", "Food", "Qty", "Unit (Rs)", "Subtotal (Rs)");
        System.out.println("---------------------------------------------------------------");
        List<OrderItem> items = order.getItems();
        for (int i = 0; i < items.size(); i++) {
            OrderItem item = items.get(i);
            System.out.printf("%-25s %-8d %-14s %-14s%n", truncate(item.getFoodName(), 24), item.getQuantity(),
                    MoneyUtil.format(item.getUnitPrice()), MoneyUtil.format(item.getSubtotal()));
        }
        System.out.println("---------------------------------------------------------------");
        System.out.println("TOTAL          : Rs. " + MoneyUtil.format(order.getTotalAmount()));
        Payment payment = order.getPayment();
        if (payment != null) {
            System.out.println("Payment method : " + payment.getMethod());
            System.out.println("Payment amount : Rs. " + MoneyUtil.format(payment.getAmount()));
            System.out.println("Payment status : " + payment.getStatus());
            if (payment.getTransactionReference() != null) {
                System.out.println("Reference      : " + payment.getTransactionReference());
            }
            if (payment.getPaidAt() != null) {
                System.out.println("Paid at        : " + payment.getPaidAt());
            }
        }
        System.out.println("============================================");
    }

    private String truncate(String value, int max) {
        if (value == null) { return ""; }
        if (value.length() <= max) { return value; }
        return value.substring(0, max - 1) + "…";
    }

    private void printDatabaseError(SQLException e) {
        String message = e.getMessage() == null ? "Unknown database error." : e.getMessage();
        System.out.println("Database operation failed: " + message);
        String lower = message.toLowerCase();
        if (lower.indexOf("access denied") >= 0) {
            System.out.println("Fix: check the MySQL database username and password. The database user is separate from the Smart Canteen admin username.");
            System.out.println("Recommended database username: canteen_app. If its password is unknown, reset it in MySQL Workbench and enter the new password when run.bat prompts.");
        } else if (lower.indexOf("public key retrieval") >= 0) {
            System.out.println("Fix: use the supplied local URL containing allowPublicKeyRetrieval=true, and make sure scripts\\run.bat is the launcher you started.");
        } else if (lower.indexOf("unknown database") >= 0) {
            System.out.println("Fix: open SQL\\smart_canteen.sql in MySQL Workbench and execute it against your local server.");
        } else if (lower.indexOf("connector/j") >= 0 || lower.indexOf("driver not found") >= 0) {
            System.out.println("Fix: run scripts\\download-driver.ps1, then start the application again.");
        } else {
            System.out.println("Check that MySQL80 is running, the smart_canteen schema exists, the JDBC JAR is in JAVA\\lib, and the database credentials are correct.");
        }
        if (e.getSQLState() != null) {
            System.out.println("SQLState: " + e.getSQLState());
        }
    }
}
