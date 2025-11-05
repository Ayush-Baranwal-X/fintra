# Fintra - Finance Tracking App (Backend)

Fintra is a modern finance tracking application that helps users manage their expenses and budgets effectively.  
This repository contains the **backend** of the application built using **Spring Boot**. It provides RESTful APIs for authentication, budget management, expense tracking, reporting, and email notifications, and connects seamlessly with the Fintra React frontend.

---

## 🚀 Features

### 🧾 User Authentication
- Implemented using **Spring Security** with **Basic Auth**.
- Secure login and session management.
- Role-based admin portal for user and role management.

### 💰 Budget Management
- Create and manage multiple budget categories.
- Assign and update budget limits for each category.

### 💸 Expense Tracking
- Add, update, view, and delete expenses under specific categories.
- Track category-wise spending with detailed expense records.

### 📊 Reports
- Generate expense reports based on date ranges.
- View category-wise aggregation and totals with detailed breakdowns.

### 🔔 Notifications
- Sends **SMTP email alerts** when a category budget is exceeded.
- Uses Gmail SMTP with app-specific passwords for secure delivery.

### ⚙️ Environment Configuration
- Uses separate configuration files:
    - `application.yml` for general app settings and active profile.
    - `application-dev.yml` for development environment setup.
- Easily switch between environments (e.g., dev/prod) by changing the active profile.

---

## 🛠️ Getting Started

### 1. Clone the Repository
```bash
git clone https://github.com/your-username/fintra-backend.git
cd fintra-backend
```

### 2. Configure Application Files

#### `application.yml`
```yaml
spring:
  application:
    name: fintra
  profiles:
    active: dev
```

#### `application-dev.yml`
```yaml
server:
  port: 8080
  servlet:
    context-path: /

spring:
  data:
    mongodb:
      uri: mongodb+srv://<username>:<password>@cluster.ym1n8gg.mongodb.net/?retryWrites=true&w=majority&appName=Cluster
      database: fintra
      auto-index-creation: true
  mail:
    host: smtp.gmail.com
    port: 587
    username: <gmail_address>        # Gmail address from which emails are sent
    password: <app_password>         # App password for the Gmail account
    properties:
      mail:
        smtp:
          auth: true
          starttls:
            enable: true
```

### 3. Build and Run the Application
```bash
mvn clean install
mvn spring-boot:run
```

Once started, the backend runs at:  
👉 **http://localhost:8080**

## 🧱 Tech Stack

- **Backend:** Spring Boot
- **Database:** MongoDB
- **Authentication:** Spring Security (Basic Auth)
- **Mail Service:** JavaMail (SMTP)
- **Build Tool:** Maven

---

## 💻 Frontend Repository

The frontend for this project is available here:  
👉 [Fintra Frontend](https://github.com/Ayush-Baranwal-X/fintra-frontend)
