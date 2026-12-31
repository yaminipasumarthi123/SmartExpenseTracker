# Smart Expense Tracker

A desktop-based expense management application developed using **Java Swing, Maven, and MySQL**. Smart Expense Tracker helps users manage their daily income and expenses, monitor spending habits, and track their monthly budgets through a simple and user-friendly interface.

## Project Overview

Managing personal finances manually can be difficult. Smart Expense Tracker provides a centralized application where users can record their income and expenses, organize transactions by category, visualize spending patterns, and monitor their monthly budgets.

The application supports multiple user accounts, ensuring that each user can access and manage their own financial records.

## Key Features

### 1. User Authentication
- User registration with name, email, and password.
- Secure password hashing using BCrypt.
- Login functionality for registered users.
- Separate transaction records for each user.
- Logout functionality.

### 2. Income and Expense Management
- Add new income and expense transactions.
- Select transaction categories.
- Enter amount, description, and transaction date.
- Edit existing transactions.
- Delete individual or multiple transactions.
- View transaction history.

### 3. Transaction Search
- Search transactions using keywords.
- Quickly find specific transaction records.
- View transaction details in a structured table.

### 4. Expense Visualization
- Display expenses by category using a pie chart.
- View how spending is distributed across different categories.
- Understand spending patterns visually.

### 5. Monthly Budget Tracking
- Set a monthly spending budget.
- View total expenses for the current month.
- Calculate the remaining budget.
- Display a warning when expenses exceed the budget.
- Maintain separate monthly budgets for different users.

### 6. User-Friendly Dashboard
- View financial summaries.
- Access transaction management.
- View expense charts.
- Manage monthly budgets.
- Navigate through the application easily.

## Technologies Used

| Technology | Purpose |
|---|---|
| Java 17 | Application development |
| Java Swing | Desktop graphical user interface |
| Maven | Dependency and project management |
| MySQL | Database management |
| JDBC | Database connectivity |
| BCrypt | Password hashing |
| JFreeChart / Java chart library | Expense visualization (if used in the project) |
| IntelliJ IDEA | Development environment |

## Project Architecture

The application follows a layered structure to separate user interface, business logic, database operations, and data models.

```text
SmartExpenseTracker/
│
├── src/
│   └── main/
│       └── java/
│           ├── com/expensetracker/
│           │   ├── config/
│           │   │   └── DBConnection.java
│           │   │
│           │   ├── dao/
│           │   │   ├── BudgetDao.java
│           │   │   ├── TransactionDao.java
│           │   │   └── UserDao.java
│           │   │
│           │   ├── model/
│           │   │   ├── Budget.java
│           │   │   ├── Transaction.java
│           │   │   └── User.java
│           │   │
│           │   ├── service/
│           │   │   └── AuthService.java
│           │   │
│           │   ├── session/
│           │   │   └── UserSession.java
│           │   │
│           │   └── ui/
│           │       ├── AddTransaction.java
│           │       ├── BudgetPanel.java
│           │       ├── Dashboard.java
│           │       ├── ExpenseChartPanel.java
│           │       ├── LoginFrame.java
│           │       ├── RegisterFrame.java
│           │       └── TransactionList.java
│           │
│           └── Main.java
│
├── pom.xml
├── .gitignore
└── README.md
```

## Database Design

The application uses a MySQL database named `expense_tracker`.

Main database tables:

- **users** – Stores registered user information and hashed passwords.
- **transactions** – Stores income and expense records associated with users.
- **monthly_budgets** – Stores monthly budget details for each user.

Each user's transactions and monthly budget are associated with their user ID.

## Installation and Setup

### Prerequisites

Install the following before running the application:

- Java Development Kit (JDK) 17 or later.
- MySQL Server and MySQL Workbench.
- IntelliJ IDEA.
- Maven (or use the Maven support available in IntelliJ IDEA).

### Step 1: Clone the Repository

```bash
git clone https://github.com/yaminipasumarthi123/SmartExpenseTracker.git
```

### Step 2: Open the Project

Open the cloned `SmartExpenseTracker` folder in IntelliJ IDEA.

Allow Maven to download and resolve the required dependencies from `pom.xml`.

### Step 3: Create the Database

Open MySQL Workbench and execute:

```sql
CREATE DATABASE expense_tracker;
USE expense_tracker;
```

Create the required `users`, `transactions`, and `monthly_budgets` tables using the database schema provided with the project.

### Step 4: Configure Database Connection

Open:

`src/main/java/com/expensetracker/config/DBConnection.java`

Configure the MySQL connection URL, username, and password for your local MySQL installation.

**Security note:** Do not commit your actual database password or other private credentials to GitHub. Use local environment variables or an untracked configuration file for credentials.

### Step 5: Run the Application

Locate `Main.java`:

`src/main/java/com/expensetracker/Main.java`

Run the `main()` method from IntelliJ IDEA.

Register a new account and log in to start managing your finances.

## Application Screenshots

Screenshots of the application are provided below.

### 1. Login Page
![Login Page](docs/screenshots/login.png)

### 2. Registration Page
![Registration Page](docs/screenshots/register.png)

### 3. Dashboard
![Dashboard](docs/screenshots/dashboard.png)

### 4. Transaction Management
![Transaction Management](docs/screenshots/transactions.png)

### 5. Add Transaction
![Add Transaction](docs/screenshots/add-transaction.png)

### 6. Expense Chart
![Expense Chart](docs/screenshots/expense-chart.png)

### 7. Monthly Budget Tracking
![Monthly Budget Tracking](docs/screenshots/monthly-budget.png)

## Learning Outcomes

Through this project, I gained practical experience in:

- Developing desktop applications using Java Swing.
- Connecting Java applications with MySQL using JDBC.
- Performing CRUD operations using DAO classes.
- Implementing user authentication and password hashing.
- Managing user-specific data.
- Working with Maven dependencies.
- Designing dashboards and visualizing financial data.
- Implementing monthly budget calculations and tracking.

## Future Enhancements

- Export transactions to PDF or Excel.
- Add monthly and yearly financial reports.
- Add spending notifications and reminders.
- Improve dashboard analytics.
- Add backup and restore functionality.

## Author

**Yamini Pasumarthi**

Computer Science and Engineering Student

GitHub: [@yaminipasumarthi123](https://github.com/yaminipasumarthi123)

---

If you find this project useful, feel free to explore the repository!