# 🏦 Banking Management System

A Java-based banking application built with a layered architecture (Model → DAO → Service) and JDBC database connectivity. It supports customer and account management, deposits, withdrawals, transfers, and transaction history, with a lightweight web server for accessing the system over HTTP.

![Java](https://img.shields.io/badge/Java-17%2B-orange)
![Maven](https://img.shields.io/badge/Build-Maven-blue)
![Database](https://img.shields.io/badge/Database-MySQL-informational)
![License](https://img.shields.io/badge/License-MIT-green)

---

## 📑 Table of Contents

- [Features](#-features)
- [Tech Stack](#-tech-stack)
- [Project Structure](#-project-structure)
- [Prerequisites](#-prerequisites)
- [Getting Started](#-getting-started)
- [Database Setup](#-database-setup)
- [Running the Application](#-running-the-application)
- [Running Tests](#-running-tests)
- [Design Overview](#-design-overview)
- [Exception Handling](#-exception-handling)
- [Future Enhancements](#-future-enhancements)
- [Contributing](#-contributing)
- [License](#-license)
- [Author](#-author)

---

## ✨ Features

- **Customer management**: create, view, update, and delete customers
- **Multiple account types**: Savings and Current accounts via an inheritance-based model
- **Core transactions**: deposit, withdraw, and transfer funds between accounts
- **Transaction history**: every operation is recorded with a type (`DEPOSIT`, `WITHDRAW`, `TRANSFER`, etc.)
- **Custom exceptions**: clear error handling for missing accounts and insufficient balance
- **Web server**: simple HTTP interface to interact with the system
- **Layered architecture**: clean separation of data access, business logic, and models

---

## 🛠 Tech Stack

| Layer          | Technology                |
|----------------|---------------------------|
| Language       | Java 17+                  |
| Build Tool     | Maven                     |
| Database       | MySQL (via JDBC)          |
| IDE            | IntelliJ IDEA             |
| Testing        | JUnit / console test classes |

> Update the Java version and database to match what your project actually uses.

---

## 📂 Project Structure

```
BankingManagementSystem
├── .mvn
├── pom.xml
└── src
    └── main
        ├── java
        │   └── com.bank
        │       ├── dao
        │       │   ├── AccountDAO
        │       │   ├── CustomerDAO
        │       │   └── TransactionDAO
        │       ├── db
        │       │   └── DBConnection
        │       ├── exception
        │       │   ├── AccountNotFoundException
        │       │   └── InsufficientBalanceException
        │       ├── model
        │       │   ├── Account
        │       │   ├── CurrentAccount
        │       │   ├── Customer
        │       │   ├── SavingsAccount
        │       │   ├── Transaction
        │       │   └── TransactionType
        │       ├── service
        │       ├── DAOTest
        │       ├── Main
        │       ├── ServiceTest
        │       └── WebServer
        └── resources
```

| Package     | Responsibility                                                    |
|-------------|-------------------------------------------------------------------|
| `model`     | Domain entities (`Account`, `Customer`, `Transaction`, etc.)      |
| `dao`       | Database access using JDBC                                        |
| `db`        | Database connection management                                    |
| `service`   | Business logic (deposit, withdraw, transfer, validations)         |
| `exception` | Custom checked/unchecked exceptions                               |

---

## ✅ Prerequisites

Make sure you have the following installed:

- [JDK 17 or later](https://adoptium.net/)
- [Apache Maven 3.8+](https://maven.apache.org/download.cgi)
- [MySQL 8+](https://dev.mysql.com/downloads/) (or your chosen database)
- Git

---

## 🚀 Getting Started

**1. Clone the repository**

```bash
git clone https://github.com/<your-username>/BankingManagementSystem.git
cd BankingManagementSystem
```

**2. Build the project**

```bash
mvn clean install
```

---

## 🗄 Database Setup

**1. Create the database**

```sql
CREATE DATABASE bank_db;
USE bank_db;
```

**2. Create the tables** (adjust to match your schema)

```sql
CREATE TABLE customer (
    customer_id INT PRIMARY KEY AUTO_INCREMENT,
    name        VARCHAR(100) NOT NULL,
    email       VARCHAR(100) UNIQUE,
    phone       VARCHAR(15)
);

CREATE TABLE account (
    account_number BIGINT PRIMARY KEY,
    customer_id    INT NOT NULL,
    account_type   VARCHAR(20) NOT NULL,   -- SAVINGS / CURRENT
    balance        DECIMAL(15,2) DEFAULT 0,
    FOREIGN KEY (customer_id) REFERENCES customer(customer_id)
);

CREATE TABLE transaction (
    transaction_id INT PRIMARY KEY AUTO_INCREMENT,
    account_number BIGINT NOT NULL,
    type           VARCHAR(20) NOT NULL,   -- DEPOSIT / WITHDRAW / TRANSFER
    amount         DECIMAL(15,2) NOT NULL,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (account_number) REFERENCES account(account_number)
);
```

**3. Configure the connection**

Update the credentials in `DBConnection.java`:

```java
private static final String URL = "jdbc:mysql://localhost:3306/bank_db";
private static final String USER = "your_username";
private static final String PASSWORD = "your_password";
```

> ⚠️ **Security tip:** avoid committing real credentials. Consider loading them from a properties file in `src/main/resources` and adding that file to `.gitignore`.

---

## ▶️ Running the Application

**Console application**

```bash
mvn exec:java -Dexec.mainClass="com.bank.Main"
```

**Web server**

```bash
mvn exec:java -Dexec.mainClass="com.bank.WebServer"
```

Then open your browser at:

```
http://localhost:8080
```

> Update the port if your `WebServer` uses a different one. You can also run `Main` or `WebServer` directly from IntelliJ IDEA.

---

## 🧪 Running Tests

`DAOTest` and `ServiceTest` verify the data access and business logic layers.

Run them from IntelliJ, or via Maven if configured with JUnit:

```bash
mvn test
```

---

## 🧩 Design Overview

```
┌──────────┐     ┌───────────┐     ┌──────────┐     ┌──────────┐
│  Main /  │ ──▶ │  Service  │ ──▶ │   DAO    │ ──▶ │ Database │
│ WebServer│     │  (logic)  │     │  (JDBC)  │     │  (MySQL) │
└──────────┘     └───────────┘     └──────────┘     └──────────┘
                        │
                        ▼
                 ┌─────────────┐
                 │    Model    │
                 │ (Account,   │
                 │  Customer…) │
                 └─────────────┘
```

**Account hierarchy**

```
Account (abstract)
├── SavingsAccount
└── CurrentAccount
```

**Concepts demonstrated:** OOP (inheritance, polymorphism, abstraction, encapsulation), DAO pattern, JDBC, custom exceptions, enums, and layered architecture.

---

## ⚠️ Exception Handling

| Exception                      | Thrown When                                              |
|--------------------------------|----------------------------------------------------------|
| `AccountNotFoundException`     | The requested account does not exist                     |
| `InsufficientBalanceException` | A withdrawal or transfer exceeds the available balance   |

---

## 🔮 Future Enhancements

- [ ] User authentication and role-based access
- [ ] REST API with JSON responses
- [ ] Interest calculation for savings accounts
- [ ] Overdraft limits for current accounts
- [ ] Downloadable account statements (PDF)
- [ ] Frontend dashboard
- [ ] Docker support

---

## 🤝 Contributing

Contributions are welcome!

1. Fork the repository
2. Create a feature branch: `git checkout -b feature/your-feature`
3. Commit your changes: `git commit -m "Add your feature"`
4. Push to the branch: `git push origin feature/your-feature`
5. Open a Pull Request

---

## 📄 License

This project is licensed under the [MIT License](LICENSE).

---

## 👤 Author

**Madhu**
GitHub: [MadhuriReddy99](https://github.com/MadhuriReddy99)

---

⭐ If you found this project helpful, consider giving it a star!
