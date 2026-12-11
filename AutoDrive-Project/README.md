# AutoDrive

AutoDrive is a Java Swing desktop application for managing a car rental operation. Its
dashboard supports vehicle and customer management, rental contracts, returns, payments,
and live fleet statistics through MySQL. The original console workflow is also available
through `ConsoleMain`.

## Project structure

```text
src/com/autodrive/
  Main.java                 Desktop GUI entry point
  ConsoleMain.java          Console entry point and menu
  dao/                      JDBC database operations
  models/                   Domain models and validation
  services/                 Business-rule validation
  utils/                    Password hashing utilities
  views/                    Swing login and operations dashboard
lib/
  mysql-connector-j-26.10.0.jar
  jbcrypt-0.4.jar
out/                        Compiled classes (generated locally)
```

## Prerequisites

- Java JDK 17 or newer
- MySQL 8 or a compatible MySQL server
- A database and account with permissions to read and write the `cars`, `customers`,
  `rentals`, `payments`, and `users` tables

## Database configuration

When omitted or blank, connection settings default to `localhost:3306`, database
`autodrive`, user `root`, and an empty password. No environment setup is required for a
local XAMPP MySQL installation configured with those defaults.

Override any setting when needed by defining environment variables before launch:

```powershell
$env:DB_HOST = "localhost"
$env:DB_PORT = "3306"
$env:DB_NAME = "autodrive"
$env:DB_USER = "<database-user>"
$env:DB_PASSWORD = "<database-password>"
```

The empty password is intended only for local development. Use a dedicated database
account and protected password outside local development. Do not commit credentials.

### First-time XAMPP setup

1. Open the XAMPP Control Panel and click **Start** next to **MySQL**. If MySQL uses a
   port other than `3306`, set `DB_PORT` to that port before continuing.
2. Compile the project using the command in the Compile section.
3. From PowerShell in the project root, run the setup wizard:

   ```powershell
   java -cp "out;lib\mysql-connector-j-26.10.0.jar;lib\jbcrypt-0.4.jar" com.autodrive.DatabaseSetup
   ```

4. Enter a username and choose a password in the wizard. It creates the `autodrive`
   database, all five required tables, and an administrator account. The password is
   stored as a BCrypt hash; the setup wizard does not save the plain-text password.
5. Launch `com.autodrive.Main` as described below and sign in with the username and
   password you just chose.

The XAMPP defaults are `DB_HOST=localhost`, `DB_PORT=3306`, `DB_NAME=autodrive`,
`DB_USER=root`, and an empty `DB_PASSWORD`. If you configured a MySQL root password,
set `DB_PASSWORD` in the same PowerShell window before running both setup and the app:

```powershell
$env:DB_PASSWORD = "your-mysql-root-password"
```

The setup uses `CREATE TABLE IF NOT EXISTS` and does not erase existing data. The
username entered in setup must be new; choose a different one if it already exists.

The database schema must provide these column names:

- `cars`: `Car_ID`, `Plate_Number`, `Brand_Model`, `Daily_Rate`, `Current_Mileage`, `Status`
- `customers`: `Customer_ID`, `National_ID`, `Full_Name`, `Phone_Number`, `License_Number`
- `rentals`: `Rental_ID`, `Customer_ID`, `Car_ID`, `User_ID`, `Planned_Pickup_At`,
  `Planned_Return_At`, `Actual_Pickup_At`, `Actual_Return_At`, `Start_Mileage`,
  `End_Mileage`, `Agreed_Daily_Rate`, `Rental_Status`
- `payments`: `Payment_ID`, `Rental_ID`, `Amount`, `Late_Fee`, `Payment_Date`,
  `Payment_Method`, `Payment_Status`
- `users`: `User_ID`, `Username`, `Password_Hash`, `Role`

## Compile

From the project root:

```powershell
javac -encoding UTF-8 -Xlint:all -cp "lib/mysql-connector-j-26.10.0.jar;lib/jbcrypt-0.4.jar" -d out (Get-ChildItem -Path src -Filter *.java -Recurse).FullName
```

## Run

Launch the desktop application:

```powershell
java -cp "out;lib/mysql-connector-j-26.10.0.jar;lib/jbcrypt-0.4.jar" com.autodrive.Main
```

Or launch the console application:

```powershell
java -cp "out;lib/mysql-connector-j-26.10.0.jar;lib/jbcrypt-0.4.jar" com.autodrive.ConsoleMain
```

Sign in with a username and password already stored in the `users` table. Passwords must
match the hash format verified by the application; the GUI does not create a default user.

## Database backups

After signing in, use **Back up database** in the top bar and choose a destination folder.
The app writes a timestamped `.sql` dump there using the `mysqldump` utility, including
the database schema and data. XAMPP installations under `C:\xampp` or `D:\xampp` are
detected automatically. For a custom XAMPP folder, set `MYSQLDUMP_PATH` to its
`mysql\bin\mysqldump.exe` before launching the app.

Treat backup files as sensitive: they contain customer and business data. Keep them in a
private folder and do not commit them to source control.