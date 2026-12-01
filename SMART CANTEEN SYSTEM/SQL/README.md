# MySQL Database Files

## Files

- `smart_canteen.sql` — creates `smart_canteen`, the five tables and relationships, constraints/indexes, and the nine sample food items.
- `setup_app_user.sql` — template to create or reset the JDBC account used by the Java program.

## First-time setup

1. Start MySQL Server and open MySQL Workbench.
2. Connect to the local server.
3. Open `smart_canteen.sql` using **File → Open SQL Script** and execute it.
4. Open `setup_app_user.sql`, replace `CHANGE_THIS_TO_A_UNIQUE_PASSWORD` in BOTH statements with the same password, and execute it with a MySQL administrator account. Do not save the SQL file after inserting the password; close without saving so the placeholder remains.
5. Verify using:

   ```sql
   USE smart_canteen;
   SHOW TABLES;
   SELECT food_id, name, category, food_type, price, is_available FROM food_items;
   SHOW GRANTS FOR 'canteen_app'@'localhost';
   ```

Do not paste the Smart Canteen console administrator username into JDBC settings. `canteen_app` is the database account; the admin username is stored separately in the `users` table. Never keep an actual password in a shared SQL file.
