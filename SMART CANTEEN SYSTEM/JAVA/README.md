# Java Application — Smart Canteen Management System

This folder contains the Java console app, JDBC setup, and Windows run scripts.

## Run with the guided launcher (recommended)

1. Make sure MySQL Server is running and `SQL/smart_canteen.sql` has been executed in MySQL Workbench.
2. Open PowerShell in this `JAVA` folder.
3. If you need the driver, run `.\scripts\download-driver.ps1` (or use `scripts\run.bat`, which prints a helpful error if the driver is missing).
4. Start the app with:

   ```powershell
   .\scripts\run.bat
   ```

   The launcher compiles the project automatically, asks for the **MySQL database username** (press Enter to use `canteen_app`), securely prompts for its password, and starts Java. The password input is hidden and is not saved with `setx`.

## JDBC driver

Recommended driver for MySQL Server 8.0+: Connector/J 26.10.0. Connector/J 26.7.0 is documented for MySQL Server 8.4+; it is not the recommended pairing for MySQL Server 8.0. The launcher accepts a JDBC JAR directly in this folder and prioritizes compatible versions if multiple JARs are present.

Manual download: https://dev.mysql.com/downloads/connector/j/

## Compile only

```powershell
.\scripts\compile.bat
```

Compilation does not require the JDBC JAR because the code imports only Java JDBC interfaces. The driver is required to run the program. The compiler uses `-sourcepath src` so the project works when its folder path contains spaces.

## Database account

Use the separate MySQL account `canteen_app`, not the Smart Canteen administrator username (for example, `admin`). To create/reset the account, open `../SQL/setup_app_user.sql` in MySQL Workbench, replace the password placeholder in both statements with one unique password, and execute it. Then enter that same password when the launcher prompts.

The default URL targets `localhost:3306/smart_canteen` and enables public-key retrieval for this local development connection. Do not use this unencrypted local configuration over an untrusted network.
