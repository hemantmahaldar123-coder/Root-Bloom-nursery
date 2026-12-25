# Root & Bloom Nursery — Plant Nursery Management System

A complete, production-structured **Plant Nursery Management System** built with **Java 17, Java Swing, FlatLaf, JFreeChart, JDBC, and MySQL 8+** using MVC architecture.

## Technology Stack

- **Language:** Java 17
- **Desktop UI:** Java Swing + FlatLaf 3.5.4 (Botanical Warm Ivory, Forest Green & Pale Sage Theme)
- **Analytics & Charts:** JFreeChart 1.5.5
- **Database:** MySQL 8+ / MariaDB (`plant_nursery_db`)
- **Connectivity:** Pure JDBC (`mysql-connector-j` 8.4.0) with `PreparedStatement` & ACID Transactions
- **Build & Test:** Apache Maven + JUnit 5

---

## Project Structure

```text
PlantNurseryManagement/
├── pom.xml
├── README.md
├── database/
│   ├── schema.sql
│   └── seed_data.sql
└── src/
    ├── main/
    │   ├── java/com/plantnursery/
    │   │   ├── Main.java
    │   │   ├── config/DBConnection.java
    │   │   ├── controller/AppController.java
    │   │   ├── dao/
    │   │   ├── model/
    │   │   ├── service/
    │   │   ├── utils/
    │   │   └── view/
    │   │       ├── admin/
    │   │       ├── auth/
    │       │       ├── common/
    │       │       └── customer/
    │   └── resources/
    │       ├── application.properties
    │       ├── icons/
    │       └── images/
    └── test/java/com/plantnursery/
        └── NurserySystemTest.java
```

---

## MySQL Setup Instructions

1. Start your MySQL 8+ (or XAMPP MySQL/MariaDB) server on `localhost:3306`.
2. Import the schema and seed data:
   ```bash
   mysql -u root -p < database/schema.sql
   mysql -u root -p < database/seed_data.sql
   ```
3. Configure database credentials in `src/main/resources/application.properties` or via environment variables:
   - `DB_URL` (default: `jdbc:mysql://localhost:3306/plant_nursery_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata`)
   - `DB_USER` (default: `root`)
   - `DB_PASSWORD` (default: empty)

---

## Running the Application

Compile and run with Maven:

```bash
mvn clean compile
mvn exec:java
```

Run the JUnit 5 integration & unit test suite:

```bash
mvn test
```

---

## Demo Credentials

- **Admin Portal:**
  - Email: `admin@rootandbloom.com`
  - Password: `admin123`
- **Customer Account:**
  - Email: `ananya@example.com`
  - Password: `customer123`
  - *(Or register a new customer account directly in the Sign In / Register dialog.)*

---

## Implemented Features

### Customer Module
- **Landing Page:** Split botanical hero, service highlights, 5 clickable space categories, dynamic "The nursery favourites" cards from MySQL, and beginner promo banner.
- **Authentication:** Salted SHA-256 registration (8 validated fields, duplicate email protection) & customer login.
- **Plant Catalogue & Filters:** Live MySQL search by name/description, category filter (8 categories), price range filter, in-stock filter, wishlist filter, and sorting (price ascending/descending, top rated).
- **Plant Details & Reviews:** Care requirements (watering, sunlight, soil, care tips), stock validation, and verified customer reviews (eligible after order delivery).
- **Cart & Checkout:** Quantity +/- controls, stock-limit enforcement, delivery details, Cash on Delivery / Online Payment (Demo Mode), atomic JDBC transaction for order creation & stock deduction, and order confirmation receipt.
- **Order Tracking:** Customer-scoped order history with visual 5-step progress tracker (`Placed → Confirmed → Packed → Shipped → Delivered`).

### Admin / Nursery Manager Module
- **Separate Admin Login:** Authenticated against the `admins` table.
- **Botanical Dashboard:** 8 dynamic MySQL KPI cards and 4 JFreeChart analytics charts (Monthly Sales Revenue, Order Status Distribution, Most Popular Plants, Inventory by Category).
- **Manage Plants (CRUD):** Add, edit, search, restore, or soft-deactivate plants with historical order protection.
- **Inventory Management:** Real-time stock updates, configurable low-stock alert threshold persisted in `app_settings`, and `stock_logs` audit trail.
- **Order Management:** Order inspection and state-machine status transitions (`Placed → Confirmed → Packed → Shipped → Delivered`, or `Cancelled` with one-time atomic stock restoration).
- **Customer Directory:** Searchable customer list (never exposes password hashes) with per-customer purchase history.
- **Reports & CSV Export:** Daily Sales, Monthly Sales, Most Popular Plants, and Low-Stock reports with date filtering and CSV export.
