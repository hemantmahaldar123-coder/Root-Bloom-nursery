# Root & Bloom Nursery

**Root & Bloom Nursery** is a complete Plant Nursery Management System built with **Java 17, Java Swing, FlatLaf, JFreeChart, JDBC, and MySQL**. It provides a full-featured botanical storefront for customers (registration, login, plant discovery, cart, transactional checkout, live order tracking, and post-delivery reviews) alongside a botanical management console for nursery administrators (KPI analytics, plant CRUD, inventory & low-stock alerts, order fulfillment, customer directory, and CSV reporting).

![Root & Bloom Nursery Customer Landing Page](PlantNurseryManagement/screenshots/01_customer_landing_page.png)

## Run locally

### On the configured Windows PC

Root & Bloom Nursery persists all customers, admins, categories, plants, orders, order items, payments, reviews, and stock logs in the MySQL database `plant_nursery_db` on `localhost:3306`. The seed dataset (`8` categories, `22` plants, `5` customers, `1` admin, `8` sample orders, and `5` reviews) has already been imported.

From a PowerShell terminal in the repository root, launch the Java Swing desktop application:

```powershell
& "C:\tmp\apache-maven-3.9.9\bin\mvn.cmd" -f "PlantNurseryManagement\pom.xml" exec:java
```

If Maven is on your `PATH`:

```powershell
mvn -f PlantNurseryManagement\pom.xml exec:java
```

To inspect live records directly in MySQL:

```powershell
C:\xampp\mysql\bin\mysql.exe -u root plant_nursery_db
```

```sql
SELECT plant_id, name, price, stock_quantity, is_active FROM plants ORDER BY plant_id;
SELECT order_id, customer_id, total_amount, payment_status, order_status FROM orders ORDER BY order_id DESC;
```

### On a fresh installation

Use **JDK 17 or later**, **Apache Maven 3.8+**, and a running **MySQL 8+ / MariaDB** server.

1. Import the database schema and seed data once from the `PlantNurseryManagement` directory:

   ```sql
   SOURCE database/schema.sql;
   SOURCE database/seed_data.sql;
   ```

2. Configure database credentials in `PlantNurseryManagement/src/main/resources/application.properties` or override them via environment variables (`DB_URL`, `DB_USER`, `DB_PASSWORD`). In PowerShell:

   ```powershell
   $env:DB_USER = "root"
   $env:DB_PASSWORD = [System.Net.NetworkCredential]::new('', (Read-Host 'MySQL password' -AsSecureString)).Password
   mvn -f PlantNurseryManagement\pom.xml exec:java
   ```

3. Sign in with the seeded demonstration accounts or register a new customer:
   - **Customer:** `ananya@example.com` / `customer123`
   - **Administrator:** `admin@rootandbloom.com` / `admin123`

## Screenshots

| Customer Shop Catalogue | Admin Analytics Dashboard |
| --- | --- |
| ![Shop Catalogue](PlantNurseryManagement/screenshots/02_customer_shop_catalogue.png) | ![Admin Dashboard](PlantNurseryManagement/screenshots/03_admin_dashboard.png) |

![Modern Sign In & Registration Dialog](PlantNurseryManagement/screenshots/04_login_dialog.png)

## Project report

### Architecture

```mermaid
flowchart LR
    UI["Java Swing + FlatLaf + JFreeChart"] -->|User Actions| C["AppController"]
    C --> S["AuthService & NurseryService"]
    S --> D["JDBC DAOs (PreparedStatement)"]
    D -->|JDBC Transactions| DB[("MySQL: plant_nursery_db")]
```

The application follows a layered **MVC architecture** inside `PlantNurseryManagement/src/main/java/com/plantnursery/`:
- `view/`: Botanical Swing panels and dialogs (`customer/`, `admin/`, `auth/`, `common/`) styled with a unified `#FAF7EF` warm ivory, `#123D25` forest green, and `#E8EEDB` pale sage palette.
- `controller/`: `AppController` routes navigation between the Customer Storefront and Admin Console and coordinates session updates.
- `service/`: `AuthService` and `NurseryService` enforce input validation, salted SHA-256 authentication, and business rules.
- `dao/`: Pure JDBC data access objects (`PlantDAO`, `OrderDAO`, `CustomerDAO`, `AdminDAO`, `CategoryDAO`, `ReviewDAO`, `ReportDAO`) using `PreparedStatement` and explicit transaction boundaries.

### Data model

| Table | Primary key | Stored information |
| --- | --- | --- |
| `customers` | `customer_id` | Name, unique email, phone, salted SHA-256 `password_hash`, address, city, pincode |
| `admins` | `admin_id` | Staff name, unique email, salted SHA-256 `password_hash` |
| `categories` | `category_id` | Unique category name and botanical description |
| `plants` | `plant_id` | Category FK, name, description, `DECIMAL(10,2)` price, stock, image path, care specs, `is_active` |
| `orders` | `order_id` | Customer FK, timestamp, total amount, delivery address, payment method/status, order status |
| `order_items` | `item_id` | Order FK, plant FK, quantity, unit price, subtotal |
| `payments` | `payment_id` | Order FK, method, amount, status, transaction reference, payment timestamp |
| `reviews` | `review_id` | Customer, plant, and order FKs, rating (`1–5`), review text |
| `stock_logs` | `log_id` | Plant FK, previous/new quantity, change reason, actor, timestamp |
| `app_settings` | `setting_key` | Configurable nursery settings (`low_stock_threshold`) |

The following query demonstrates how the storefront aggregates live ratings and review counts per plant:

```sql
SELECT p.plant_id, p.name, c.category_name, p.price, p.stock_quantity,
       COALESCE(AVG(r.rating), 0) AS avg_rating, COUNT(r.review_id) AS review_count
FROM plants p
JOIN categories c ON p.category_id = c.category_id
LEFT JOIN reviews r ON p.plant_id = r.plant_id
WHERE p.is_active = TRUE
GROUP BY p.plant_id, p.name, c.category_name, p.price, p.stock_quantity
ORDER BY p.plant_id ASC;
```

### Modules and workflow

| Module | Screens & capabilities |
| --- | --- |
| **Customer Storefront** | Botanical landing page, full catalogue with search/category/price/stock/sort filters, plant care detail modal, wishlist, cart with stock-limit checks, checkout (COD & Demo Online), live 5-step order tracking, and post-delivery reviews. |
| **Admin Console** | Separate staff login, 8-KPI dashboard with 4 JFreeChart graphs (Monthly Sales, Order Status, Popular Plants, Category Inventory), Plant CRUD with soft-deactivation, Inventory & threshold control with `stock_logs`, Order state-machine transitions, Customer directory, and CSV-exportable reports. |

### Integrity and testing

- **Transactional Stock Locking:** `OrderDAO.placeOrderTransactional` acquires `SELECT ... FOR UPDATE` row locks on every ordered plant inside a single JDBC transaction, validates active status and available stock, deducts inventory, logs to `stock_logs`, and inserts order, item, and payment rows atomically (rolling back on any failure).
- **Order State Machine & Cancellation:** `OrderDAO.updateOrderStatusTransactional` enforces `Placed → Confirmed → Packed → Shipped → Delivered` and allows `Cancelled` only from pre-shipped states, restoring stock once and preventing duplicate stock restoration.
- **History Protection:** Deleting a plant that appears in `order_items` soft-deactivates it (`is_active = FALSE`) instead of breaking historical orders.

Run the JUnit 5 test suite against live `plant_nursery_db`:

```powershell
mvn -f PlantNurseryManagement\pom.xml test
```

#### Verification results

- `NurserySystemTest` (**7/7 passed**): Verified JDBC connectivity, salted SHA-256 hashing, customer/admin authentication, duplicate email rejection, search/filter/sort queries, transactional order placement + insufficient-stock rollback + status transition validation + single-time cancellation stock restoration, and dashboard analytics.
- `ScreenshotGeneratorTest` (**1/1 passed**): Rendered and verified the Customer Landing Page, Shop Catalogue, Admin Dashboard, and Authentication Dialog.

## Five-minute demonstration

1. Launch the application and review the **Root & Bloom Nursery** landing page (*Bring a little more green home*, 5 space categories, and 4 dynamic nursery favourites).
2. Open **Shop Plants**, filter by category (`Succulents` or `Medicinal Plants`), sort by price, and click a plant card to inspect watering, sunlight, and soil instructions.
3. Click the **Profile icon → Customer Sign In / Register**, sign in as `ananya@example.com` / `customer123`, add a plant to the cart, and complete checkout using **Online Payment - Demo Mode**.
4. Open **My Orders & Tracking** from the profile menu to see the newly created order at the `Placed` stage, and submit a **Rate & Review** on an earlier `Delivered` order.
5. Open **Profile icon → Admin / Nursery Manager Login**, sign in as `admin@rootandbloom.com` / `admin123`, inspect the 8 KPI cards and 4 JFreeChart graphs, advance the new order through `Confirmed → Packed → Shipped → Delivered`, and export a sales report to CSV from **Reports**.
