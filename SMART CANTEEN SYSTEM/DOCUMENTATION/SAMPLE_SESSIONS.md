# Illustrative Console Sessions

These sessions demonstrate the expected flow. IDs, dates, and transaction references depend on the local database and will differ on an actual run. The sample menu assumes the database was initially empty before `smart_canteen.sql` inserted its nine foods.

## 1. First launch: create administrator

```text
Database connection successful.

No administrator account was found.
Create the first administrator now. The password will be stored as a salted hash.
Administrator full name: Canteen Manager
Phone number: 9876543210
Administrator username (4-40 chars): canteenadmin
Password (8-128 characters): [entered by operator]
Confirm password: [entered by operator]
Initial administrator created: canteenadmin
You can now use Admin Login.
```

## 2. Customer registration and login

```text
SMART CANTEEN MANAGEMENT SYSTEM
1. Customer Registration
2. Customer Login
3. Admin Login
4. View Food Menu
5. Place Order
6. View My Orders
7. Cancel Order (only if eligible)
8. Exit

Choose an option: 1
--- Customer Registration ---
Full name: Ravi Kumar
Phone number: 9000012345
Username (4-40 letters/numbers/underscore/dot): ravi_k
Password (8-128 characters): [entered by customer]
Confirm password: [entered by customer]
Registration successful. Your customer ID is 2. Please log in.

Choose an option: 2
--- Customer Login ---
Username: ravi_k
Password: [entered by customer]
Welcome, Ravi Kumar.
```

## 3. View food menu

Food IDs are allocated by MySQL. The sample seed insert normally allocates IDs 1-9 in insertion order, while the display sorts by category and name.

```text
ID       Food                      Category           Type         Price (Rs)   Availability
--------------------------------------------------------------------------------------
8        Coffee                    Beverage           Veg          18.00        Available
7        Tea                       Beverage           Veg          12.00        Available
2        Dosa                      Breakfast          Veg          50.00        Available
1        Idli                      Breakfast          Veg          30.00        Available
3        Pongal                    Breakfast          Veg          40.00        Available
4        Poori                     Breakfast          Veg          45.00        Available
6        Fried Rice                Main Course        Veg          110.00       Available
5        Meals                     Main Course        Veg          90.00        Available
9        Chicken Fried Rice        Main Course        Non-veg      145.00       Available
```

## 4. Multi-item order, bill, and simulated UPI payment

This example orders two Idlis at Rs. 30 each and one Coffee at Rs. 18. The total is 2 × 30.00 + 1 × 18.00 = Rs. 78.00.

```text
Choose an option: 5
Enter a Food ID to add an item. Enter 0 when the cart is complete.
Food ID (0 = done): 1
Quantity (1-100): 2
Idli added. Cart quantity: 2
Food ID (0 = done): 8
Quantity (1-100): 1
Coffee added. Cart quantity: 1
Food ID (0 = done): 0

--- Order Summary (menu estimate) ---
Idli x 2 @ Rs. 30.00 = Rs. 60.00
Coffee x 1 @ Rs. 18.00 = Rs. 18.00
Estimated total: Rs. 78.00
Confirm this order? (Y/N): Y
Payment method: 1. Cash  2. UPI (simulation only)
Choose payment method: 2

Order saved with ID 1. Current prices were rechecked in the database.
================ ORDER BILL ================
Order ID       : 1
Customer       : Ravi Kumar (ID 2)
Order status   : PENDING_PAYMENT
Food                      Qty      Unit (Rs)     Subtotal (Rs)
---------------------------------------------------------------
Idli                      2        30.00          60.00
Coffee                    1        18.00          18.00
---------------------------------------------------------------
TOTAL          : Rs. 78.00
Payment method : UPI
Payment amount : Rs. 78.00
Payment status : PENDING
============================================
Simulate a successful UPI payment? (Y/N): Y
Simulated payment successful.
================ ORDER BILL ================
Order status   : PLACED
TOTAL          : Rs. 78.00
Payment method : UPI
Payment amount : Rs. 78.00
Payment status : SUCCESS
Reference      : SIM-1-[generated timestamp]
```

The application displays the full bill fields on the actual second print. This payment only changes a database status; it does not call a real UPI service.

If the answer to the payment prompt is `N`, the payment becomes `FAILED` and the order becomes `PAYMENT_FAILED`. It is not counted in successful sales.

## 5. View order history

```text
Choose an option: 6
Order ID  Customer             Order Date           Total (Rs)    Payment            Status
------------------------------------------------------------------------------------------------
1         Ravi Kumar           2026-10-29 ...        78.00         SUCCESS            PLACED
View the details of one order? (Y/N): Y
Order ID: 1
================ ORDER BILL ================
Order ID       : 1
Customer       : Ravi Kumar (ID 2)
Order status   : PLACED
...
TOTAL          : Rs. 78.00
Payment method : UPI
Payment amount : Rs. 78.00
Payment status : SUCCESS
============================================
```

If the customer enters another customer's order ID, the program says that no order with that ID belongs to their account.

## 6. Administrator adds or updates a menu item

```text
Choose an option: 3
--- Admin Login ---
Administrator username: canteenadmin
Password: [entered by administrator]
Welcome, Canteen Manager. Administrator access granted.

============= ADMIN MENU =============
1. Add Food Item
2. View All Food Items
3. Update Food Price
4. Update Food Availability
5. Delete Food Item Safely
6. View All Orders
7. View Order Details
8. Update Order Status
9. View Sales Report
10. Logout
Choose an option: 1
--- Add Food Item ---
Food name: Lemon Juice
Category (e.g. Breakfast, Main Course, Beverage): Beverage
Type: 1. Veg  2. Non-veg: 1
Price (Rs): 25
Available now? (Y/N): Y
Food item added successfully. Food ID: 10
```

An administrator can update a price or availability from the relevant options. The administrator cannot delete a food item referenced in `order_items`; it should be marked unavailable instead.

## 7. Sales report

```text
Choose an option: 9
================ SALES REPORT ================
Total orders created: 1
Net successful sales: Rs. 78.00
Orders awaiting preparation / completion: 1
Completed orders: 0

Most popular food items (paid, non-cancelled orders):
  Idli - 2 sold
  Coffee - 1 sold

Daily sales (most recent 7 sales dates):
  2026-10-29 : Rs. 78.00
===============================================
```

The values shown above are illustrative. If no payment has been marked successful, the report prints zero sales and explains that there are no successful sales/daily sales yet.
