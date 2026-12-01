# Smart Canteen Management System — Mini-Project Report

## Title
Smart Canteen Management System using Java, JDBC and MySQL

## Abstract
The Smart Canteen Management System is a Java console application designed to simplify common canteen activities. Customers can create accounts, view food availability, place multi-item orders, review itemized bills, simulate Cash/UPI payment, and view or cancel eligible orders. Administrators can manage the menu, monitor order progress, and review sales reports. MySQL stores users, food records, orders, item-level price snapshots, and payment states. JDBC connects Java to MySQL with prepared statements and transactions. Customer passwords are stored as salted password hashes, not plain text.

## Existing system
A small canteen may handle food orders and bills verbally or on paper. This can lead to calculation mistakes, inconsistent price records, difficulty retrieving past orders, and limited visibility into popular items and daily sales. This paragraph describes the common manual approach for the purposes of this mini-project; it is not a survey of a specific institution.

## Proposed system
The proposed system centralizes menu data and order records in a relational MySQL database. A console menu guides customers and administrators through operations. Each order has one order row, multiple order-item rows, and a payment row. A transaction protects order creation, and the unit price/name are saved with each order line to preserve the historical bill. The program limits access to each role and restricts customers to their own order records.

## Objectives
1. Implement an interactive terminal-based canteen application.
2. Demonstrate Java classes, inheritance, abstraction, encapsulation, constructors, overriding, and polymorphism in real code.
3. Use JDBC prepared statements for safe database access.
4. Persist customers, menu data, orders, order lines, and simulated payment status in MySQL.
5. Calculate item subtotals and totals accurately with `BigDecimal`/`DECIMAL`.
6. Provide administrator menu controls and sales summaries.

## Modules

### 1. User registration and authentication
Customers register with name, phone, username, and password. Unique database constraints prevent duplicate phone numbers and usernames. Password hashing uses a random salt and PBKDF2. The first administrator is created interactively when the application finds no admin account.

### 2. Food menu management
Users can view available food. Administrators can add items, update prices, change availability, and delete an unused item. Historical food cannot be physically deleted when order lines reference it; such a food should be marked unavailable.

### 3. Order and billing
The customer builds a cart containing multiple items and quantities. The application validates the cart, confirms the order, reloads current availability and prices inside a transaction, and stores an order total, line-level price snapshots, and a pending payment. The final bill shows names, quantities, unit prices, subtotals, and total.

### 4. Payment simulation
The user chooses Cash or UPI. A yes/no prompt simulates whether payment succeeded. A confirmed payment is marked `SUCCESS` and the order becomes `PLACED`; a declined simulation marks the payment `FAILED` and order `PAYMENT_FAILED`. No actual money is transferred.

### 5. Order history and cancellation
The customer can view their previous orders and request their details. Customer order lookup includes their `customer_id` in the SQL predicate. A customer can cancel a `PLACED` order; a simulated successful payment is marked `REFUNDED`. The application does not support real refunds.

### 6. Administrator operations and sales reporting
Only an authenticated `Admin` reaches the admin menu. The administrator can manage the menu, view all orders and order details, and change status through allowed transitions. Sales reports include order count, revenue from successful non-cancelled payments, popular food, daily sales, active/pending order counts, and completed orders.

## Database design
The database is named `smart_canteen` and contains `users`, `food_items`, `orders`, `order_items`, and `payments`. The SQL script defines primary keys, foreign keys, uniqueness, indexes, non-null fields, monetary `DECIMAL` columns, and relevant `CHECK` constraints. Run `database/smart_canteen.sql` in MySQL Workbench. See the root `README.md` for relationship details and driver configuration.

## Software and hardware requirements
- MySQL Server 8.0.x (8.0.16 or newer in the 8.0 series), MySQL Workbench, and MySQL Connector/J 5.1.49.
- JDK 7-compatible source/runtime; Java 7-era syntax is used. Recent JDKs may no longer accept a request to compile specifically with `-source 7`; use JDK 7 if exact class-file targeting is required.
- IDE or command prompt; an ordinary PC that can run Java and a local MySQL service.

## OOP concepts used
- **Class and object:** `Customer`, `Admin`, `FoodItem`, `Order`, `OrderItem`, and `Payment` define object types used while the program runs.
- **Inheritance:** `Customer` and `Admin` extend `User`. `VegFood` and `NonVegFood` extend `FoodItem`.
- **Abstraction:** `User` and `FoodItem` are abstract classes with methods implemented by subclasses.
- **Encapsulation:** Model fields are private and are accessed using getters/setters where suitable.
- **Method overriding:** `Customer`/`Admin` return different role values; `VegFood`/`NonVegFood` return different food type codes.
- **Polymorphism:** The menu can hold a list of `FoodItem` references even though concrete instances can be `VegFood` or `NonVegFood`; a `User` reference can represent either a customer or administrator at login.
- **Constructors:** Model constructors initialize objects with their initial state.

## Security and reliability
SQL with user-provided values uses `PreparedStatement`. Database credentials come from environment variables. Order creation and payment-state finalization use transactions with commit/rollback. Passwords are salted and hashed. The application separates DAO (data access), service (business rules), model (data objects), utility, and main-menu responsibilities. This is an educational mini-project, not a production payment or identity platform; production deployment would require stricter secret management, rate limits, audit logs, authorization review, and a modern supported driver/runtime.

## Advantages
- Reduces manual billing mistakes.
- Provides consistent menu and order storage.
- Supports multi-item orders and repeatable historical bills.
- Protects passwords from plain-text storage.
- Enforces role-based access and customer order ownership.
- Offers simple sales and item-popularity reporting.

## Limitations
- Console-only interface.
- Payment is simulated; there is no live UPI/payment-gateway integration.
- The selected Connector/J 5.1.49 is a legacy driver chosen for the Java 7 compatibility requirement; use a current Java/driver stack for a new production application.
- No ingredients, stock, tax, discount, online notifications, or real-time kitchen display functionality.
- Password entry may be visible in some IDE consoles because the portable fallback uses `Scanner`.

## Future enhancements
1. Upgrade to a current supported JDK and MySQL Connector/J release.
2. Integrate a secure payment gateway after adding proper server-side payment verification.
3. Add food inventory, stock deduction, tax, coupons, and digital receipts.
4. Add a GUI or web front end if project requirements change.
5. Add password reset, login throttling, audit logging, configurable cancellation windows, and refund workflows.
6. Add reports with CSV export and automated tests against a dedicated test database.

## Conclusion
The project demonstrates an end-to-end Java/JDBC/MySQL application with object-oriented models, role-aware menus, safe SQL parameterization, order transactions, historical price snapshots, simulated payments, order history, and sales reports. After importing the SQL and configuring the driver and environment variables, it can be run as a local console mini-project.
