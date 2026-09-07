# Order Fulfillment System (OFS)

A full-stack, enterprise-grade web application to manage customers, products, inventory, orders, and shipments. Built with a modern microservice-ready architecture.

## 🚀 Tech Stack

### Backend
- **Java 17+**
- **Spring Boot 3.x**
- **Spring Data JPA** & **Hibernate**
- **Spring Security** & **JWT Authentication**
- **MySQL 8** (with support for H2 In-Memory DB for dev)

### Frontend
- **Angular 17+**
- **Angular Material**
- **RxJS**
- **Vanilla SCSS** (Glassmorphism & Dark Theme UI)

---

## 🛠️ Features

- **Role-Based Access Control (RBAC):** Admin, Staff, and Customer roles.
- **Inventory Management:** Pessimistic locking for concurrent order protection.
- **Order Processing:** End-to-end status tracking (Pending → Confirmed → Packed → Shipped → Delivered).
- **Dashboard Analytics:** Live KPIs and low-stock alerts.
- **Shipment Tracking:** Generate tracking numbers and manage carriers.
- **API Documentation:** Auto-generated Swagger/OpenAPI documentation.

---

## 🐳 Quick Start (Docker)

The easiest way to run the application is using Docker Compose.

1. Ensure you have Docker and Docker Compose installed.
2. Copy the example environment file:
   ```bash
   cp .env.example .env
   ```
3. Build and start the containers:
   ```bash
   docker-compose up --build
   ```
4. Access the application:
   - **Frontend UI:** [http://localhost](http://localhost)
   - **Backend API:** [http://localhost:8080/api](http://localhost:8080/api)
   - **Swagger Docs:** [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

---

## 💻 Local Development Setup

If you prefer to run the application natively without Docker, follow these steps:

### 1. Backend

The backend is built with Maven and currently defaults to using an H2 in-memory database for immediate development ease, though it is fully configured for MySQL in production.

1. Navigate to the backend directory:
   ```bash
   cd backend
   ```
2. Build the project:
   ```bash
   mvn clean install
   ```
3. Run the Spring Boot application:
   ```bash
   mvn spring-boot:run
   ```
   *The backend will start on `http://localhost:8080`.*

### 2. Frontend

The frontend requires Node.js (v20+ recommended) and the Angular CLI.

1. Navigate to the frontend directory:
   ```bash
   cd frontend
   ```
2. Install dependencies:
   ```bash
   npm install
   ```
3. Run the development server:
   ```bash
   npm start
   ```
   *The frontend will be available at `http://localhost:4200`.*

---

## 🔐 Default Credentials

Upon startup, the database is automatically seeded with initial data, including a demo administrator account.

**Username:** `admin`  
**Password:** `admin`

*Note: For security reasons, please change this password or disable the seeder before deploying to a production environment.*

---

## 📂 Project Structure

```
order-fulfillment/
├── backend/                 # Spring Boot application
│   ├── src/main/java/       # Java source code
│   ├── src/main/resources/  # Configuration files (application.yml)
│   └── pom.xml              # Maven dependencies
├── frontend/                # Angular application
│   ├── src/app/             # Components, Services, Guards
│   ├── src/styles.scss      # Global styles & themes
│   └── package.json         # NPM dependencies
├── docker-compose.yml       # Orchestration configuration
├── .env.example             # Environment variables template
└── README.md                # Project documentation
```

---
*Built autonomously by Antigravity AI.*
