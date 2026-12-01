MySQL JDBC driver location
==========================

Recommended for MySQL Server 8.0+: MySQL Connector/J 26.10.0 (requires Java 8+).

From a PowerShell terminal in the JAVA folder, run:
  .\scripts\download-driver.ps1

This downloads the official MySQL Connector/J JAR artifact from Maven Central into this folder.

You can also download it manually from:
  https://dev.mysql.com/downloads/connector/j/

Place the mysql-connector-j-*.jar file directly in this lib folder. Do not place only the downloaded ZIP here.
The launcher selects one connector JAR and supports modern com.mysql.cj.jdbc.Driver and legacy com.mysql.jdbc.Driver.
Connector/J 26.7.0 is documented for MySQL Server 8.4+; use 26.10.0 or 9.7.0 when running MySQL Server 8.0.
