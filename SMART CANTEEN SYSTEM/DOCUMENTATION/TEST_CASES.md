# Test Cases and Expected Results

Run these tests against a dedicated local/demo database, not a production database. Start with the SQL script, then create an administrator and a customer using the console.

| ID | Scenario / input | Expected result |
|---|---|---|
| TC-01 | Register a customer with a valid name, phone, unique username, and password of at least 8 characters. | User row is saved with a salt and derived password hash; registration succeeds. Password itself is not stored. |
| TC-02 | Log in with the correct customer username and password. | Customer session is established and customer actions are available. |
| TC-03 | Log in with an incorrect password or unknown username. | Login fails with a generic invalid-credentials message. No session is established. |
| TC-04 | Register another account with an existing username. | Registration is rejected; unique constraint protects the table. |
| TC-05 | Register another account with an existing phone number. | Registration is rejected; unique constraint protects the table. |
| TC-06 | Enter a food ID that is not in the available menu while building a cart. | The ID is rejected and no invalid line is added. If an item is removed/unavailable between preview and saving, the order transaction rejects it and rolls back. |
| TC-07 | Enter quantity `0`, a negative quantity, a non-number, or quantity above `100`. | Console input validation repeats the prompt or the service/DAO rejects the invalid quantity; no bad order is stored. |
| TC-08 | Try ordering a food item marked unavailable in MySQL after the menu is loaded but before order creation. | `OrderDAO` rechecks availability under a row lock, raises a clear SQL error, and rolls back the order transaction. |
| TC-09 | Order two Idlis at Rs. 30 each and one Coffee at Rs. 18. | Bill calculates Idli subtotal Rs. 60.00, Coffee subtotal Rs. 18.00, total Rs. 78.00. DB stores all line subtotals and the total. |
| TC-10 | Temporarily cause an insert failure during order creation (for example, in a disposable test copy, add a deliberately invalid constraint for an item insert, or simulate a failure while inserting order items). | `OrderDAO` rolls back order header, lines, and payment row; no partial order remains. Remove the test-only constraint after testing. |
| TC-11 | Stop MySQL or use an invalid database password, then start the program. | Connection fails with a database error plus configuration guidance; the application does not claim it is connected. |
| TC-12 | Log in as a customer and try entering Admin Login with the customer credentials. | Admin login refuses access; only a valid `Admin` account enters the admin menu. |
| TC-13 | Customer A enters Customer B's order ID in order details. | DAO query includes both order ID and Customer A's ID, returning no record. Customer A cannot view Customer B's details. |
| TC-14 | Confirm a simulated Cash/UPI payment with `Y`. | Payment becomes `SUCCESS`, order becomes `PLACED`, a simulation transaction reference is saved, and sales report includes the amount. |
| TC-15 | Answer `N` at the simulated payment prompt. | Payment becomes `FAILED`, order becomes `PAYMENT_FAILED`; report does not count that amount as successful sales. |
| TC-16 | Administrator checks the sales report before any successful payment. | Total orders and sales display accurately; popular-items and daily-sales sections report that no successful sales exist instead of failing. |
| TC-17 | Customer cancels their own `PLACED` order. | Order becomes `CANCELLED`; successful payment, if present, is changed to `REFUNDED` in the simulation and excluded from net sales. |
| TC-18 | Customer tries cancelling a `PREPARING`, `READY`, `COMPLETED`, failed, or nonexistent order. | Cancellation is refused. Only `PLACED` orders are eligible for customer cancellation. |
| TC-19 | Admin attempts `READY` directly from `PLACED`, or `COMPLETED` directly from `PREPARING`. | Transition is rejected; only documented order-state transitions are accepted. |
| TC-20 | Admin tries deleting a food item used in an existing order. | Item is not deleted. The admin is told to mark it unavailable, preserving historical bill references. |
| TC-21 | Admin creates a new food with a duplicate `(name, category)` pair. | MySQL unique constraint rejects the duplicate. The application shows the database error; original row remains intact. |
| TC-22 | Update a food price after an order was placed. | Existing `order_items.unit_price` and `food_name_snapshot` remain unchanged; new orders use the new menu price. |

## Suggested database verification queries

```sql
USE smart_canteen;
SELECT user_id, username, role, password_salt, password_hash FROM users;
SELECT * FROM orders ORDER BY order_id DESC;
SELECT * FROM order_items ORDER BY order_item_id DESC;
SELECT * FROM payments ORDER BY payment_id DESC;
```

Do not inspect/export password hashes for routine work; the first query is included only to show that stored credential columns are salt/hash fields, not plain passwords.

For rollback testing, never modify constraints in a database containing important data. Make a disposable database copy first, perform the test, then recreate it from `smart_canteen.sql`.
