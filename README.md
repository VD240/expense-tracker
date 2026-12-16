Expense & EMI Tracker

A full-stack expense and loan management application built using Java, Spring Boot, MySQL, HTML, CSS, and JavaScript.

Project Overview

Expense & EMI Tracker helps users manage daily expenses, calculate loan EMIs, track monthly loan payments, and monitor outstanding loan balances from one dashboard.

Features

1. Expense Management

- Add, view, edit, and delete expenses.
- Categorize expenses.
- Calculate annual expenses.
- View a rolling 12-month expense trend.
- View category-wise expense summaries.

2. Loan Management

- Add and manage loan records.
- Update loan details.
- Calculate monthly EMI.
- Delete loans and their associated EMI records.

3. EMI Payment Management

- Generate EMI payment schedules.
- View paid, pending, and overdue EMIs.
- Mark EMIs as paid.
- Automatically record the payment date.
- Track outstanding principal.

4. Dashboard

- Annual expense summary.
- Total loan count.
- Total loan principal.
- Outstanding principal.
- Paid, pending, and overdue EMI summaries.
- Expense trend visualization.

Technologies Used

Backend

- Java 17
- Spring Boot
- Spring Data JPA
- Hibernate
- REST APIs
- Maven

Frontend

- HTML5
- CSS3
- JavaScript

Database

- MySQL

Testing

- JUnit
- Spring Boot Test

Project Structure

expense-tracker/
├── src/
│   ├── main/
│   │   ├── java/com/expensetracker/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   └── ExpenseTrackerApplication.java
│   │   └── resources/
│   │       ├── static/
│   │       └── application.properties
│   └── test/
├── pom.xml
└── README.md

Database Configuration

1. Install MySQL.
2. Create a database:

CREATE DATABASE expense_tracker;

3. Configure your database username and password using environment variables.

Example "application.properties":

spring.datasource.url=jdbc:mysql://localhost:3306/expense_tracker
spring.datasource.username=root
spring.datasource.password=${DB_PASSWORD}

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

server.port=8080

Set the "DB_PASSWORD" environment variable before starting the application.

Running the Application

1. Clone the repository.
2. Open the project in Eclipse or another Java IDE.
3. Configure the MySQL database.
4. Set the "DB_PASSWORD" environment variable.
5. Build the project using Maven:

mvn clean install

6. Run the Spring Boot application:

mvn spring-boot:run

7. Open the frontend using your local development server.

Backend API

Base URL: "http://localhost:8080/api"

Module| Endpoint
Expenses| "/expenses"
Loans| "/loans"
EMI Payments| "/emi-payments"
Dashboard| "/dashboard"

Learning Outcomes

- Building REST APIs using Spring Boot.
- Connecting Java applications with MySQL.
- Implementing CRUD operations.
- Using Spring Data JPA and Hibernate.
- Implementing EMI calculations.
- Managing relational database records.
- Integrating a JavaScript frontend with REST APIs.
- Writing unit tests using JUnit.

Future Improvements

- User authentication and authorization.
- Export expense and payment reports.
- Improved financial analytics.
- Automated payment reminders.

Author

K Vidya

Project: Expense & EMI Tracker## Application Screenshots

### Dashboard
![Dashboard](images/dashboard.jpeg)

### Expense Management
![Expense Management](images/emi-payments.jpeg)

### Loan Management
![Loan Management](images/expenses.jpeg)

### EMI Payment Management
![EMI Payments](images/loans.jpeg)
