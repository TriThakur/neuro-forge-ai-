# Implementation Guide

This document explains how MSI Roofings ERP is implemented across packages, modules, database workflows, and build/run tooling.

---

## 1. Technology Stack & Dependencies

- **Language:** Java (tested compiling with JDK 26 / `javac 26.0.1`)
- **UI Framework:** Java Swing & AWT (`javax.swing.*`, `java.awt.*`)
- **Database:** MySQL via JDBC
- **Driver:** `lib/mysql-connector-j-9.7.0.jar`

---

## 2. Package & Module Breakdown

| Package | Key Classes | Responsibility |
| :--- | :--- | :--- |
| `config` | `DatabaseConnection`, `TestConnection` | Manages MySQL JDBC connection (`jdbc:mysql://localhost:3306/msi_stock`) and provides a CLI connectivity check. |
| `model` | `Stock`, `Production` | Plain Java domain objects representing steel coils and production records. |
| `dao` | `StockDAO`, `ProductionDAO`, `ProductionQueueDAO`, `DispatchDAO`, `CustomerDAO`, `FinancialDAO` | Executes parameterized JDBC queries, batch inserts, and transactions against MySQL. |
| `service` | `StockManagement` | Service layer used by the CLI (`app.Main`) for adding, dispatching, and viewing stock. |
| `app` | `Main` | Console entry point providing a `Scanner`-based CLI menu. |
| `ui` | `Login`, `Dashboard` | GUI entry point, role-based authentication, sidebar navigation, live KPI cards, and notification bell. |
| `ui.stock` | `AddStockForm`, `ViewStock`, `SaleForm`, `LowStockCenter`, `GlobalSearchDialog` | Purchase entry, stock listing, direct coil sale/dispatch, low-stock alerts (`balance_weight < 500`), and search dialog. |
| `ui.production` | `ProductionForm`, `ProductionPanel`, `ProductionQueue`, `Productionhistory` | Cut-to-size production entry, active queue status management, and historical production records. |
| `ui.dispatch` | `DispatchQueue`, `DispatchForm`, `Dispatchhistory` | Vehicle arrival queue (`Waiting` -> `Completed`), production-to-vehicle dispatch entry, and dispatch logs. |
| `ui.customers` | `CustomerManagement`, `AddCustomerDialog` | Customer directory table and customer creation dialog (GST, phone, address, customer type). |
| `ui.finance` | `FinancialDashboard`, `ExportReports` | Revenue/purchase/profit overview and report export launcher. |
| `ui.components` | `BusinessOverviewPanel`, `GlassPanel`, `HeroPanel`, `ModernCard`, `ModernScrollPane`, `ModernTable`, `RecentActivityPanel`, `ShadowPanel`, `SidebarPanel` | Reusable custom Swing panels, cards, scroll panes, and table styling components. |
| `util` | `PDFExporter` | `JFileChooser`-backed report exporter (`exportReport(String)`). |

---

## 3. Core Functional Implementations

### 3.1 Authentication & Role-Based Dashboard (`ui.Login`, `ui.Dashboard`)
- `Login` validates username/password combinations for four roles: `ADMIN`, `OWNER`, `PRODUCTION`, and `OPERATOR`, then opens `new Dashboard(username, role)`.
- `Dashboard` checks `fullAccess` (`ADMIN` or `OWNER`). When `false`, it hides stock entry, production history, dispatch form, dispatch & sale, dispatch history, and view stock buttons in the sidebar.
- `Dashboard.loadDashboardStatistics()` runs on the Swing Event Dispatch Thread (`SwingUtilities.invokeLater`) and queries MySQL for:
  - Total coils, sealed coils (`coil_status = 'SEALED COIL'`), loose coils (`coil_status <> 'SEALED COIL'`), partially used (`PARTIALLY USED`), finished coils (`FINISHED COIL`), and low stock (`balance_weight < 500`).
  - Sealed, loose, and total tonnage (converted from kg to tons via `/ 1000.0`).
  - Today's production count, today's dispatch count, today's dispatch tonnage, pending dispatch count (`production_history` rows not yet in `dispatch_history`), and waiting vehicles (`dispatch_queue` where `status = 'Waiting'`).
  - Production schedule alerts from `production_queue`: overdue (`dispatch_due_date < CURDATE()`), due today, and due within 2 days.
- Dashboard card icons (`assets/icons/icon_*.png`) and optional branding images (`msi_logo.png`, `hero_bg.png`) are loaded via `Dashboard.resolveAssetFile(String)`, which checks `assets/icons/`, `assets/`, and the project root, falling back to emoji icons if an image file is missing.

### 3.2 Stock Purchase & Coil Lifecycle (`ui.stock.AddStockForm`, `dao.StockDAO`)
- `AddStockForm` records purchase date, party name, vehicle number, and a multi-row coil table (coil number, brand, thickness, colour, weight, meter, coil average, rate, and total amount).
- Each saved `Stock` initializes `originalWeight = weight`, `balanceWeight = weight`, and `coilStatus = "SEALED COIL"`.
- `StockDAO.insertStock(...)` inserts all coil attributes into `stock` and verifies the inserted record.

### 3.3 Direct Coil Dispatch & Sale (`ui.stock.SaleForm`, `dao.StockDAO`)
- `SaleForm` searches available coils (`balance_weight > 0`) by weight or `coil_no` / `coil_id`.
- After entering customer name, selling rate, weighbridge weight, and dispatch weight, it updates `balance_weight` and `coil_status` in `stock` (`PARTIALLY USED` or `FINISHED COIL`) and inserts a transaction row into `sales_history`.

### 3.4 Production Entry & Queue (`ui.production.ProductionForm`, `dao.ProductionDAO`, `dao.ProductionQueueDAO`)
- `ProductionDAO.generateNextProductionNumber()` generates sequential daily bill numbers formatted as `MSI-YYYYMMDD-XXXX`.
- `ProductionDAO.insertProduction(...)` runs inside a manual JDBC transaction (`conn.setAutoCommit(false)`):
  1. Inserts header order details into `production_queue` with `status = 'STARTED'` and retrieves the generated `queue_id`.
  2. Batch-inserts line items (`size`, `pieces`, `running_feet`, `approx_weight`) into `production_queue_items`.
  3. Inserts a corresponding entry into `production_history` so dashboard statistics update immediately.
  4. Commits on success or rolls back on `SQLException`.
- `ProductionQueue` + `ProductionQueueDAO.updateStatus(id, status)` updates queue status and sets `completed_at = CURRENT_TIMESTAMP` when marked `COMPLETED`.

### 3.5 Vehicle Queue & Production Dispatch (`ui.dispatch.DispatchQueue`, `ui.dispatch.DispatchForm`, `dao.DispatchDAO`)
- `DispatchQueue` registers arriving vehicles (`vehicle_number`, `driver_name`, `party_name`, `status = 'Waiting'`) in `dispatch_queue`.
- `DispatchForm` selects waiting vehicles and pending production records (`production_history` left-joined with `dispatch_history` where `d.production_id IS NULL`).
- `DispatchDAO.dispatchProduction(productionId, vehicleNumber)` runs transactionally:
  1. Checks `dispatch_history` to prevent duplicate dispatch of the same `production_id`.
  2. Fetches the row from `production_history`.
  3. Inserts the dispatch record into `dispatch_history` and commits.

### 3.6 Financials, Customers & Reports
- `FinancialDAO` queries `dispatch_history` (`weight * rate`) and `stock` (`total_amount` with `weight * rate` fallback) for overall and today's sales, purchases, and profit.
- `CustomerDAO` lists and inserts customer records in `customers`.
- `PDFExporter.exportReport(String)` prompts for a destination file (`<reportName>.pdf`) via `JFileChooser` and currently writes a plain-text report summary header using `FileWriter` (intended as an initial placeholder before rich PDF library integration).

---

## 4. Build & Run Instructions

### Prerequisites
- JDK installed (compiled with JDK 26)
- MySQL running locally on port `3306` with database `msi_stock`
- Database credentials configured in `src/config/DatabaseConnection.java`

### Compile
```zsh
mkdir -p out
javac -d out -cp "lib/*" $(find src -name "*.java")
```

### Run GUI Application
```zsh
java -cp "out:lib/*" ui.Login
```

### Run CLI Application
```zsh
java -cp "out:lib/*" app.Main
```

### Test Database Connection
```zsh
java -cp "out:lib/*" config.TestConnection
```

