# Banking Application System – Java JDBC

A console-based Banking Application developed in Java using JDBC and MySQL.

This project demonstrates backend-oriented Java development by combining Object-Oriented Programming (OOP), database integration, transaction management, and modular application design.

The application allows users to register, create bank accounts, securely perform banking operations, and maintain transaction history through a database-driven system.

---

## Project Overview

Package: `bank`  
Type: Console-Based Java JDBC Application

Purpose:
- Simulate core banking operations
- Practice JDBC and MySQL integration
- Implement transaction-safe database operations
- Design a modular backend-oriented Java application

---

## Features

### User Management
- User Registration
- User Login Authentication
- Unique Email Validation

### Account Management
- Open Bank Account
- Auto-generated Account Number
- Security PIN Verification
- Balance Inquiry

### Banking Operations
- Deposit Money
- Withdraw Money
- Transfer Money Between Accounts

### Transaction System
- Stores complete transaction history
- Tracks sender and receiver accounts
- Displays transaction timestamps
- Dynamic transaction labeling:
    - Money Sent
    - Money Received
    - Self Deposit
    - Self Withdrawal

### Validation & Error Handling
- Input validation using exception handling
- Prevents negative or zero transactions
- Prevents self-transfer
- Handles insufficient balance
- Validates account existence
- Validates security PIN
- Uses SQL transactions with rollback support

---

## Database Design

### Table: `users`

| Column Name | Type | Description |
|-------------|------|-------------|
| user_id | INT | Primary Key, Auto Increment |
| full_name | VARCHAR(255) | User Full Name |
| email | VARCHAR(255) | Unique User Email |
| password | VARCHAR(255) | User Password |

---

### Table: `accounts`

| Column Name | Type | Description |
|-------------|------|-------------|
| account_number | BIGINT | Primary Key, Auto Increment |
| user_id | INT | Foreign Key referencing users |
| balance | DECIMAL(10,2) | Account Balance |
| security_pin | CHAR(4) | 4-Digit Security PIN |

---

### Table: `transactions`

| Column Name | Type | Description |
|-------------|------|-------------|
| transaction_id | INT | Primary Key, Auto Increment |
| sender_account | BIGINT | Sender Account Number |
| receiver_account | BIGINT | Receiver Account Number |
| transaction_type | VARCHAR(50) | Type of Transaction |
| amount | DECIMAL(12,2) | Transaction Amount |
| transaction_time | TIMESTAMP | Auto-generated Timestamp |

---

## Database Relationships

- `accounts.user_id` → references `users.user_id`
- `transactions.sender_account` → references `accounts.account_number`
- `transactions.receiver_account` → references `accounts.account_number`

---

## Project Structure

| Class Name | Responsibility |
|------------|----------------|
| `BankingApp` | Main controller and menu handling |
| `User` | User registration and login |
| `Account` | Account creation and retrieval |
| `Operations` | Deposit, withdrawal, transfer, and balance operations |
| `Transactions` | Transaction logging and history display |
| `LoadingAnimation` | Console loading animation utility |

---

## JDBC Concepts Demonstrated

- JDBC Connection Handling
- PreparedStatement
- ResultSet Processing
- CRUD Operations
- SQL Transaction Management
- Commit & Rollback
- Foreign Key Relationships
- try-with-resources
- Environment Variable Usage

---

## Security & Design Practices

- Uses `PreparedStatement` to prevent SQL Injection
- Database credentials stored using environment variables
- Uses transaction management for atomic operations
- Validates account and transaction operations
- Modular class-based architecture
- Separation of responsibilities across components

---

## Concepts Used

- Object-Oriented Programming (OOP)
- JDBC
- MySQL Database Integration
- Transaction Management
- Exception Handling
- Input Validation
- CRUD Operations
- Foreign Key Relationships
- Modular Design

---

## Learning Outcomes

- Understanding JDBC workflow
- Building database-driven Java applications
- Managing SQL transactions safely
- Designing modular backend systems
- Handling real-world banking logic
- Implementing transaction history systems
- Improving exception handling and validation logic

---

## Author

Name: Aadi Rathod

---

## Note

This project was developed as a learning-focused backend application to strengthen understanding of Java JDBC, MySQL integration, transaction management, and modular application architecture.