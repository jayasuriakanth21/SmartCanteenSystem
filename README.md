# Smart Canteen Management System

A Java console-based canteen management application built with **Java, JDBC, and MySQL**. It helps manage food menus, customer orders, billing, simulated payments, and sales reports through separate customer and administrator workflows.

## Features

### Customer
- Register and log in securely
- Browse available food items
- Place orders with multiple items and quantities
- View itemized bills and order history
- Simulate Cash or UPI payments
- Cancel eligible orders

### Administrator
- Manage food items, prices, and availability
- View orders and update order statuses
- Access sales summaries, daily revenue, and popular food reports

## Tech Stack

- **Language:** Java
- **Database:** MySQL
- **Connectivity:** JDBC (MySQL Connector/J)
- **Concepts:** Object-Oriented Programming, DAO and Service layers, SQL transactions

## Project Structure

```text
SmartCanteenSystem/
├── JAVA/
│   ├── src/
│   │   ├── main/         # Application entry point
│   │   ├── model/        # User, food, order and payment models
│   │   ├── dao/          # Database access operations
│   │   ├── service/      # Application and business logic
│   │   ├── database/     # Database connection
│   │   └── util/         # Helper utilities
│   ├── lib/              # MySQL JDBC driver
│   └── scripts/          # Windows compile and run scripts
├── SQL/
│   ├── smart_canteen.sql
│   └── setup_app_user.sql
└── DOCUMENTATION/
    ├── PROJECT_REPORT.md
    ├── SAMPLE_SESSIONS.md
    ├── TEST_CASES.md
    └── VIVA_QUESTIONS.md
```

## Requirements

- Windows 10/11
- JDK 8 or newer
- MySQL Server 8.0.x
- MySQL Workbench
- MySQL Connector/J 26.10.0 (recommended for MySQL Server 8.0)

## Setup and Run

### 1. Set up the database

1. Start MySQL Server and open MySQL Workbench.
2. Execute `SQL/smart_canteen.sql` to create the `smart_canteen` database, tables, and sample food items.
3. Open `SQL/setup_app_user.sql`.
4. Replace `CHANGE_THIS_TO_A_UNIQUE_PASSWORD` in **both** statements with a strong password, then execute the script using your MySQL administrator account.
5. Do not commit or share a file containing your real database password. Close the SQL file without saving the password change.

### 2. Install the JDBC driver

Download [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/).

Alternatively, open PowerShell in the `JAVA` directory and run:

```powershell
.\scripts\download-driver.ps1
```

The downloaded JAR should be placed in `JAVA/lib`.

### 3. Launch the application

Open PowerShell in the `JAVA` directory and run:

```powershell
.\scripts\run.bat
```

The launcher compiles the Java source, asks for the MySQL database username (press Enter to use `canteen_app`), securely prompts for its password, and starts the application.

To compile without launching:

```powershell
.\scripts\compile.bat
```

**Note:** The MySQL database account (`canteen_app`) is separate from the administrator account used to log in to the Smart Canteen application. On the first launch, the application guides you through creating an administrator account if one does not already exist.

## Database

The `smart_canteen` database contains five main tables:

- `users`
- `food_items`
- `orders`
- `order_items`
- `payments`

The schema uses primary and foreign keys, constraints, and indexes to maintain data relationships.

## Implementation Highlights

- Uses Java OOP concepts such as inheritance, abstraction, encapsulation, and polymorphism.
- Organizes application code into Model, DAO, Service, Database, and Utility layers.
- Uses JDBC `PreparedStatement` for parameterized database operations.
- Uses transactions for order processing.
- Stores passwords as salted hashes.
- Uses `BigDecimal` for monetary calculations and preserves item prices in order records.

## Important Notes

- This is an educational console-based project; it does not include a graphical user interface.
- Cash and UPI payments are **simulated**. No real payment or money transfer takes place.
- The default database connection is intended for local development.

## Documentation

Additional project details are available in the `DOCUMENTATION` folder, including the project report, sample sessions, test cases, and viva questions.
