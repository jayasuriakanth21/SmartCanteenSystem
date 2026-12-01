# Smart Canteen Management System

A Java console-based college mini-project using OOP, JDBC, and MySQL. The project keeps Java source, SQL, and documentation in separate folders.

## 1. Folder structure

```text
SMART CANTEEN SYSTEM/
├── README.md
├── JAVA/
│   ├── src/             # main, model, dao, database, service, util
│   ├── lib/             # put Connector/J JAR here
│   ├── scripts/
│   │   ├── compile.bat
│   │   ├── run.bat
│   │   ├── run.ps1
│   │   └── download-driver.ps1
│   └── README.md
├── SQL/
│   ├── smart_canteen.sql
│   ├── setup_app_user.sql
│   └── README.md
└── DOCUMENTATION/
    ├── PROJECT_REPORT.md
    ├── SAMPLE_SESSIONS.md
    ├── TEST_CASES.md
    └── VIVA_QUESTIONS.md
```

## 2. Requirements

- Windows 10/11
- MySQL Server 8.0.x and MySQL Workbench
- JDK 8 or newer (`java` and `javac` on PATH)
- MySQL Connector/J 26.10.0 recommended for this package; download script is included

The Java source uses beginner-friendly classes and interfaces without frameworks or a GUI. JDK 8+ is required by the recommended modern JDBC driver and PBKDF2-HMAC-SHA256 password hashing implementation.

## 3. Set up the database

1. Open MySQL Workbench and connect to the running local MySQL Server.
2. Execute `SQL/smart_canteen.sql` to create the database/tables and insert the demo menu.
3. Open `SQL/setup_app_user.sql` in MySQL Workbench. Replace `CHANGE_THIS_TO_A_UNIQUE_PASSWORD` in BOTH occurrences with a strong password you choose, then execute the statements with your MySQL administrator account. Do not save the file after inserting the real password; close without saving so the placeholder remains in the project.
4. Verify:

   ```sql
   USE smart_canteen;
   SHOW TABLES;
   SELECT * FROM food_items;
   SHOW GRANTS FOR 'canteen_app'@'localhost';
   ```

Do not re-run the schema unnecessarily on a database containing important data. The script uses `IF NOT EXISTS`, but the demo menu's `ON DUPLICATE KEY UPDATE` refreshes seeded item prices/types/availability.

## 4. Install Connector/J

Recommended download: [MySQL Connector/J official download page](https://dev.mysql.com/downloads/connector/j/). From PowerShell in the `JAVA` folder, you can also run:

```powershell
.\scripts\download-driver.ps1
```

This fetches Connector/J 26.10.0 from Maven Central and verifies the downloaded JAR. Current Connector/J documentation lists 26.10.0 as supporting MySQL Server 8.0 and higher. Connector/J 26.7.0 specifically documents support for MySQL Server 8.4 and higher, so for MySQL Server 8.0 use 26.10.0 or Connector/J 9.7.0 instead.

## 5. Compile and run

Open PowerShell in the `JAVA` folder. The recommended launcher does all the following: clean compile, selects a driver JAR from `JAVA/lib`, asks for the MySQL user (default `canteen_app`), securely prompts for its password, and launches the console app.

```powershell
.\scripts\run.bat
```

No `setx` commands are needed. The launcher does not save the password; you enter it when asked. Make sure to enter the **MySQL database user** (`canteen_app`) and its password, not the Smart Canteen application's administrator username/password. The app administrator is created separately at first launch and stored in `users`.

To compile only:

```powershell
.\scripts\compile.bat
```

The compile script uses `javac -sourcepath src` and does not depend on source-list argument files, avoiding common problems with spaces in the project folder name. The JDBC driver is needed only at runtime.

## 6. JDBC settings

The default development URL is:

```text
jdbc:mysql://localhost:3306/smart_canteen?useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=UTF-8&serverTimezone=UTC
```

This is intended only for a local college project. Use proper TLS for production or remote database access.

## 7. Common errors

| Error | Fix |
|---|---|
| `javac` not found | Install JDK 8+ and add its `bin` directory to PATH. |
| Connector JAR not found | Run `JAVA/scripts/download-driver.ps1` or copy the JAR into `JAVA/lib`. |
| `Access denied for user` | Check the MySQL account and password. Use `canteen_app`, not the app's `admin` login. Run `SQL/setup_app_user.sql` in Workbench to reset the DB account password. |
| `Public Key Retrieval is not allowed` | The launcher sets a local URL containing `allowPublicKeyRetrieval=true`; launch using `scripts/run.bat`. |
| `Unknown database 'smart_canteen'` | Execute `SQL/smart_canteen.sql` in Workbench. |
| `Communications link failure` | Start the MySQL80 Windows service and verify port 3306. |
| Folder paths containing spaces break compilation | Use the included `scripts/compile.bat` or `scripts/run.bat`; don't use old `sources.txt` or raw `javac @sources.txt`. |
| Driver 26.7 with MySQL Server 8.0 | Install Connector/J 26.10.0 or 9.7.0, which supports MySQL Server 8.0+. |

## 8. Functional overview

Customers can register, log in, browse the menu, create multi-item orders, view bills, simulate Cash/UPI payments, view their own order history, and cancel eligible orders. Admins can manage the menu, inspect orders, update order status, and view sales reports. Passwords are stored as salted hashes; SQL user input is parameterized; order creation uses transactions and item price snapshots.

See `DOCUMENTATION` for the project report, sample sessions, tests, and viva questions.
