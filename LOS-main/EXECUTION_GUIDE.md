# Execution Guide — Mini Loan Origination System

This guide is for **Windows**. It tells you exactly what to install, in what order, and how to run
the **frontend** separately to check that it works.

The project is now split into two source folders:

```
backend/    model, DAO, service, util classes + tests
frontend/   Swing UI (com.lending.ui), console UI (com.lending.console), Main.java, SwingMain.java
```

Maven still builds **one jar** containing both. You do not need two builds.

---

## Step 1 — Install Java JDK 17

1. Download **Eclipse Temurin JDK 17** (Windows x64 MSI) from https://adoptium.net or use Oracle JDK 17.
2. Run the installer. Accept defaults.
3. Open a **new** Command Prompt and check:

```bat
java -version
javac -version
```

You must see version **17** or newer. If `java` is not recognised, restart Command Prompt or add the
JDK `bin` folder to `PATH`.

## Step 2 — Install Maven

1. Download Maven 3.9.x binary zip from https://maven.apache.org/download.cgi
2. Extract it somewhere simple, for example `C:\tools\apache-maven-3.9.9`
3. Add `C:\tools\apache-maven-3.9.9\bin` to your Windows `PATH`.
4. Open a **new** Command Prompt and check:

```bat
mvn -version
```

You must see Maven 3.8 or newer.

## Step 3 — Install MySQL 8

1. Download MySQL Installer or MySQL Server 8.x for Windows from https://dev.mysql.com/downloads/mysql/
2. Install **MySQL Server** and **MySQL Shell/Workbench** if offered.
3. During setup, set a **root password** and remember it.
4. Make sure the MySQL service is running (Windows Services → MySQL80 → Running).
5. Check from Command Prompt:

```bat
mysql --version
mysql -u root -p
```

Type your root password when prompted. You should see the `mysql>` prompt. Type `exit` to leave.

## Step 4 — Create the database

In Command Prompt, inside the project folder. On this PC the exact path is:

```bat
cd /d C:\Users\bhatt\Downloads\LOS-main\LOS-main
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS lending_db"
mysql -u root -p lending_db < sql\schema.sql
```

Optional demo data (run only once, or after resetting):

```bat
mysql -u root -p lending_db < sql\seed.sql
```

To reset later:

```bat
mysql -u root -p -e "DROP DATABASE lending_db; CREATE DATABASE lending_db"
mysql -u root -p lending_db < sql\schema.sql
mysql -u root -p lending_db < sql\seed.sql
```

## Step 5 — Configure the app password

```bat
copy application-local.properties.example application-local.properties
```

Open `application-local.properties` in Notepad and set:

```properties
db.url=jdbc:mysql://localhost:3306/lending_db
db.username=root
db.password=YOUR_MYSQL_PASSWORD
```

Do **not** commit this file; it contains your local password.

## Step 6 — Build the project

```bat
mvn clean package
```

Expected output ends with `BUILD SUCCESS` and creates:

```
target\mini-loan-origination.jar
```

This jar contains backend + frontend + MySQL driver + `reports.sql`.

## Step 7 — Run the frontend separately

### Swing desktop UI (recommended)

```bat
java -jar target\mini-loan-origination.jar
```

This opens the main window. If MySQL is running and configured, the Dashboard loads. If MySQL is not
reachable, the app shows a clear database error — that means install/config steps 3–5 need checking.

Optional fixed business date (useful with seed data):

```bat
java -Dbusiness.date=2026-10-26 -jar target\mini-loan-origination.jar
```

### Console UI (legacy, same backend)

```bat
java -cp target\mini-loan-origination.jar com.lending.Main
```

### IntelliJ IDEA

1. Open the project folder containing `pom.xml`.
2. Wait for Maven to download dependencies.
3. Set Project SDK to **17**.
4. Run configuration → Main class `com.lending.SwingMain` → Run.

## Step 8 — Quick smoke test

1. **Customers** → register a customer (mobile must be 10 digits).
2. **Applications** → New Application → choose customer, PERSONAL, ₹1,00,000, 12 months, income ₹30,000,
   obligations ₹5,000 → EMI should be ₹8,884.88 and FOIR about 46.28%.
3. **Save & Submit** → application goes to `UNDER_REVIEW`.
4. **Credit Review** → approve with reviewer code `REV01`.
5. **Credit Approval** → approve with officer code `CRD01`; Application Form file is generated.
6. **Disbursement** → disburse with user code `OPS01`; note the generated reference.
7. **Utilities** → Run CoreDataPush Now → status becomes `EXIT`.
8. **Reports** → run all six reports.

## Troubleshooting

| Problem | Fix |
|---|---|
| `java`/`javac` not recognised | Install JDK 17 and restart Command Prompt; check `java -version`. |
| `mvn` not recognised | Add Maven `bin` folder to `PATH`; check `mvn -version`. |
| MySQL connection refused | Start MySQL service; check `db.url` port is `3306`. |
| Access denied | Check `db.username` / `db.password` in `application-local.properties`. |
| Table doesn't exist | Run `sql\schema.sql` against `lending_db`. |
| Jar won't start | Rebuild with `mvn clean package`; confirm `target\mini-loan-origination.jar` exists. |
| Duplicate mobile / active application | These are business rules; search for the existing customer or wait for the active application to finish. |
| Integration tests skipped | MySQL is not reachable; start MySQL and run `mvn test` again. |

## What runs where

| You run | What happens |
|---|---|
| `mvn clean package` | Compiles `backend/` + `frontend/` and builds the jar |
| `mvn test` | Runs backend unit tests; integration tests need MySQL |
| `java -jar target\mini-loan-origination.jar` | Starts the Swing frontend |
| `java -cp target\mini-loan-origination.jar com.lending.Main` | Starts the console frontend |
