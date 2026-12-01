# Viva Questions and Answers

## Java and OOP

**1. What is a class?**  
A class is a definition of state and behavior used to create objects. `Customer`, `FoodItem`, `Order`, and `Payment` are classes in this project.

**2. What is an object?**  
An object is an instance of a class. A logged-in customer, one menu food, or one order is represented by an object while the application runs.

**3. What is encapsulation?**  
Encapsulation keeps data fields private and exposes controlled access through public methods. Model fields use private access and getters/setters where appropriate.

**4. What is inheritance?**  
Inheritance lets one class reuse and specialize another class. `Customer` and `Admin` extend `User`; `VegFood` and `NonVegFood` extend `FoodItem`.

**5. What is abstraction?**  
Abstraction exposes necessary behavior and hides implementation details. `User` and `FoodItem` are abstract classes with methods that their concrete subclasses implement.

**6. What is method overriding?**  
A subclass provides its own implementation of a method declared in a parent class. `Customer`/`Admin` override role methods, and food subclasses override `getFoodTypeCode()`.

**7. What is polymorphism in this project?**  
A `List<FoodItem>` holds `VegFood` and `NonVegFood` instances, and a `User` reference may refer to a `Customer` or `Admin`. The appropriate overridden method runs for the actual object.

**8. Why use constructors?**  
Constructors initialize objects into a valid starting state, such as the food name/price or order ID/status.

**9. Why are service classes separate from DAO classes?**  
Services validate business rules and coordinate work; DAOs contain SQL and database operations. This separation makes the program easier to maintain and test.

**10. Why use `BigDecimal` for money rather than `double`?**  
Binary floating point cannot represent many decimal fractions exactly. `BigDecimal` and MySQL `DECIMAL(10,2)` provide predictable decimal calculations for bills.

## JDBC and security

**11. What is JDBC?**  
Java Database Connectivity is the Java API for connecting to relational databases, executing SQL, and reading results.

**12. What is a JDBC driver?**  
The driver implements the JDBC API for a specific database. Connector/J enables Java to communicate with MySQL.

**13. What does `DBConnection` do?**  
It reads the JDBC URL and credentials from environment variables, loads the MySQL driver, and returns a JDBC `Connection`.

**14. Why use `PreparedStatement`?**  
It binds values separately from SQL text, improves safe handling of user input, and reduces SQL-injection risk.

**15. What is SQL injection?**  
It is an attack where input changes the meaning of an SQL statement. Parameterized queries help prevent this for user-provided values.

**16. Why use try-with-resources?**  
It automatically closes JDBC resources such as connections, statements, and result sets, including when exceptions occur.

**17. What is a transaction?**  
A transaction groups database operations into one unit. This project's order insert, order lines, and pending payment are committed together or rolled back if a step fails.

**18. What do `commit()` and `rollback()` do?**  
`commit()` makes the current transaction changes permanent. `rollback()` discards uncommitted changes.

**19. Why should passwords not be stored in plain text?**  
A leaked user table would immediately reveal the passwords. This application uses a unique random salt and PBKDF2-derived hash so the original password is not stored.

**20. What is the difference between encryption and password hashing?**  
Encryption is designed to be reversed with a key. Password hashing is one-way; verification derives a hash again and compares it with the saved value.

**21. Why are database credentials read from environment variables?**  
This keeps credentials out of source code and version control. Local environment variables are still secrets and should not be shared or logged.

## MySQL and database design

**22. What is a primary key?**  
A primary key uniquely identifies a table row. `user_id`, `food_id`, `order_id`, and other IDs are primary keys.

**23. What is a foreign key?**  
A foreign key ensures a reference points to an existing row in another table. For example, `orders.customer_id` references `users.user_id`.

**24. Why separate `orders` and `order_items`?**  
One order can contain many products. Storing each line in `order_items` avoids repeating the order header and supports an arbitrary number of selected foods.

**25. Why store price snapshots in `order_items`?**  
A menu price may change later. Saving the item's name and unit price at the time of ordering preserves the historical invoice.

**26. What is normalization?**  
Normalization organizes related data into tables to reduce unnecessary duplication and update anomalies. Users, foods, order headers, order lines, and payments are separated here.

**27. What is a unique constraint?**  
It prevents duplicate values for selected columns. Usernames, phone numbers, and one payment row per order are unique in this schema.

**28. What is an index?**  
An index helps the database locate rows efficiently. Indexes support common lookups on usernames, availability, customer/order date, status, and payment state/date.

**29. Why use `DECIMAL` for price?**  
It stores decimal monetary values at fixed precision, avoiding floating-point rounding errors.

**30. What is a `CHECK` constraint?**  
It rejects rows whose values violate a specified condition, such as a non-positive food price or an unsupported order status. MySQL enforces check constraints starting with 8.0.16.

## Project behavior

**31. How does the app identify an administrator?**  
After authentication, the stored role is mapped to an `Admin` object. Only the successful admin-login path opens the administrator menu.

**32. Can a customer view another customer's order?**  
No. The SQL for customer order detail requires both the requested order ID and the logged-in customer's ID.

**33. How does payment work?**  
The app creates a `PENDING` payment row with the order. A yes/no interaction simulates the result, then one transaction updates payment state and order state. It is not a real payment.

**34. How is revenue calculated?**  
Sales queries sum only `SUCCESS` payments attached to orders not marked `CANCELLED`; failed and refunded payments are excluded.

**35. Why can't all foods be deleted?**  
Order lines refer to the food row through a foreign key. Deleting referenced food would break history, so the app refuses and recommends setting availability to false.

**36. What happens when a payment fails?**  
The payment is marked `FAILED` and the order is `PAYMENT_FAILED`. The amount is not included in successful sales.

**37. What is the role of `PasswordUtil`?**  
It creates random salts, computes the PBKDF2-derived password hash, and verifies a login attempt by comparing the derived hash.

**38. Why does the order code read prices again from MySQL?**  
The menu might have changed after it was displayed. The order transaction checks availability and uses database-current prices as the authoritative price snapshots.

**39. What are the main limitations?**  
It is console-only, uses simulated payment, and was structured for Java 7 compatibility with a legacy JDBC driver. It is a teaching project, not a production payment system.

**40. What could be future enhancements?**  
A current JDK/driver upgrade, live payment gateway with server-side verification, stock tracking, tax/discount handling, notifications, exports, password-reset flows, audit logs, and automated integration tests.
