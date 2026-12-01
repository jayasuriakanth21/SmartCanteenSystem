-- Smart Canteen: create or reset the JDBC database account.
-- BEFORE RUNNING: replace CHANGE_THIS_TO_A_UNIQUE_PASSWORD in BOTH statements below
-- with the same strong password you choose. Do not keep the example password.
-- Run using a MySQL administrator account in MySQL Workbench.

CREATE USER IF NOT EXISTS 'canteen_app'@'localhost'
  IDENTIFIED BY 'CHANGE_THIS_TO_A_UNIQUE_PASSWORD';

ALTER USER 'canteen_app'@'localhost'
  IDENTIFIED BY 'CHANGE_THIS_TO_A_UNIQUE_PASSWORD';

GRANT SELECT, INSERT, UPDATE, DELETE
  ON smart_canteen.* TO 'canteen_app'@'localhost';

FLUSH PRIVILEGES;
SHOW GRANTS FOR 'canteen_app'@'localhost';
