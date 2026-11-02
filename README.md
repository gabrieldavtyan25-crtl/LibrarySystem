# Library Management System

A console-based library management application built with Java and PostgreSQL.

## Technologies

- Java 21
- PostgreSQL
- JDBC
- SQL
- Git

## Requirements

Before running the application, make sure you have installed:

1. Java JDK 21 or later.
2. PostgreSQL.
3. IntelliJ IDEA (or another Java IDE).
4. PostgreSQL JDBC Driver.

## Project Structure

```text
LibrarySystem/
├── src/
│   └── Main.java
├── sql/
│   ├── schema.sql
│   └── data.sql
├── .gitignore
└── README.md
```

## 1. Clone the Repository

Clone the repository:

```bash
git clone YOUR_REPOSITORY_URL
```

Open the project in IntelliJ IDEA.

## 2. Create the Database

Open the PostgreSQL terminal and connect to PostgreSQL:

```bash
psql -h localhost -U postgres
```

Create the database:

```sql
CREATE DATABASE library;
```

Connect to it:

```sql
\c library
```

If the database already exists, you do not need to create it again.

## 3. Create Database Tables

From the project directory, run:

```bash
psql -h localhost -U postgres -d library -f sql/schema.sql
```

This script creates the required tables and relationships.

## 4. Insert Sample Data

To insert demonstration authors, genres, and books, run:

```bash
psql -h localhost -U postgres -d library -f sql/data.sql
```

**Important:** Run this script only once on a fresh database to avoid duplicate records.

The sample data does not contain personal user or borrowing records.

## 5. Add PostgreSQL JDBC Driver

Download the PostgreSQL JDBC Driver:

https://jdbc.postgresql.org/download/

In IntelliJ IDEA:

1. Open File → Project Structure.
2. Select Modules → Dependencies.
3. Click the `+` button.
4. Select JARs or Directories.
5. Choose the downloaded JDBC `.jar` file.
6. Select Classes and apply the changes.

## 6. Configure Database Connection

The application uses environment variables instead of storing database credentials directly in the source code.

The following variables are required:

| Variable | Example |
|---|---|
| DB_URL | jdbc:postgresql://localhost:5432/library |
| DB_USER | postgres |
| DB_PASSWORD | Your PostgreSQL password |

### Configure Environment Variables in IntelliJ IDEA

1. Open Run → Edit Configurations.
2. Select the Main application configuration.
3. Find Environment Variables.
4. Add the following variables:

```text
DB_URL=jdbc:postgresql://localhost:5432/library
DB_USER=postgres
DB_PASSWORD=your_actual_password
```

5. Click Apply and OK.

**Security:** Never commit actual database passwords or other private credentials to GitHub.

## 7. Run the Application

After completing the configuration:

1. Open `src/Main.java`.
2. Make sure the database is running.
3. Click the Run button in IntelliJ IDEA.

The application should connect to PostgreSQL and start.

## Database Structure

The database contains five tables:

- `authors` — stores author information.
- `genres` — stores book genres.
- `users` — stores user information.
- `books` — stores book information.
- `borrowings` — stores borrowing records.

## Future Improvements

- Refactor the application into separate Java classes.
- Improve database management.
- Add a graphical user interface.
- Develop a web frontend using HTML, CSS, and JavaScript.
- Connect the frontend to a Java backend.