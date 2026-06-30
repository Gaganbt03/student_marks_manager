# Student Result Management System

Java Swing desktop application with JDBC/MySQL for managing student examination results.

## Project Structure

```
hackthon/
├── pom.xml
├── README.md
├── sql/
│   └── schema.sql
└── src/
    ├── model/
    │   ├── ResultOperations.java
    │   └── Student.java
    ├── database/
    │   ├── DatabaseConfig.java
    │   └── DatabaseConnection.java
    ├── service/
    │   └── StudentService.java
    ├── util/
    │   ├── ValidationUtil.java
    │   └── SqlErrorMessages.java
    └── ui/
        └── ResultManagementUI.java
```

## Prerequisites

- JDK 17+
- Maven 3.8+
- MySQL 8.x on `localhost:3306`

## Setup

1. Start MySQL.
2. Run the schema script:

```bash
mysql -u root -p < sql/schema.sql
```

3. Update credentials if needed in `DatabaseConfig.java` or via environment variables:

```powershell
$env:DB_USER = "root"
$env:DB_PASSWORD = "your_password"
```

## Run

```bash
cd f:\hackthon
mvn clean compile exec:java
```

Or run `ui.ResultManagementUI` from your IDE with JDK 17.

## Main Class

`ui.ResultManagementUI`
