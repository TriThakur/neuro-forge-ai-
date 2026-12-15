# Project Overview — MSI Roofings ERP & Stock Management System

**MSI Roofings ERP** (powered by NeuroForge AI) is a Java Swing + MySQL desktop Enterprise Resource Planning (ERP) and inventory management system built for roofing-sheet manufacturing and steel-coil trading operations.

---

## 1. Problem Statement

Steel roofing manufacturers and coil suppliers manage high-weight raw material (master steel coils across multiple brands, thicknesses, and colours) alongside custom cut-to-length customer production orders and vehicle dispatches. Relying on manual registers or disconnected spreadsheets creates recurring operational problems:

1. **Fragmented Coil Inventory Tracking**
   - Steel coils arrive as **sealed coils** (`SEALED COIL`) and transition to **partially used / loose** (`PARTIALLY USED`) and **finished** (`FINISHED COIL`) as weight is consumed in production or sold directly.
   - Without coil-level balance tracking (`original_weight` vs `balance_weight`), operators lose track of remaining tonnage and encounter unexpected stockouts.
2. **Order & Production Bottlenecks**
   - Customer roofing orders specify multiple sheet sizes, piece counts, running feet, and dispatch due dates.
   - Manual tracking makes it hard to monitor what is currently `STARTED` vs `COMPLETED`, or which orders are overdue, due today, or due within the next 2 days.
3. **Dispatch & Vehicle Coordination Errors**
   - Multiple vehicles arrive for loading (`dispatch_queue`), and finished production batches (`production_history`) must be matched to vehicles without accidentally dispatching the same production batch twice.
4. **Lack of Real-Time Operational & Financial Visibility**
   - Owners and admins need an immediate view of available coils, sealed vs loose tonnage, today's production/dispatch counts, low-stock alerts (`balance_weight < 500` kg), total purchases, and total sales in one place.
5. **No Role Separation**
   - Floor operators and production staff need access to production and dispatch queues without exposing financial summaries, full stock modifications, or administrative reset controls.

---

## 2. Solution

MSI Roofings ERP centralizes raw coil inventory, production batching, dispatch queues, customer records, and financial metrics into a single desktop application backed by a relational MySQL database (`msi_stock`).

### How the System Solves These Problems

| Challenge | Solution Implemented |
| :--- | :--- |
| **Coil & Tonnage Visibility** | Tracks every coil with `coil_no`, `party_name`, `brand`, `thickness`, `colour`, `original_weight`, `balance_weight`, `coil_status`, `meter`, `coil_average`, `rate`, and `total_amount`. |
| **Low-Stock Awareness** | Live dashboard KPIs and a notification bell alert users to coils below `500` kg (`LowStockCenter`), plus overdue and upcoming dispatch due dates. |
| **Production Lifecycle Management** | `ProductionForm` generates sequential `MSI-YYYYMMDD-XXXX` bill numbers, records multi-size sheet breakdowns (`production_queue_items`), and feeds both `production_queue` and `production_history` inside a database transaction. |
| **Controlled Vehicle Dispatch** | `DispatchQueue` manages waiting vehicles; `DispatchDAO` verifies that a `production_id` has not already been dispatched before recording into `dispatch_history`. |
| **Direct Coil Sales & Weighbridge Recording** | `SaleForm` looks up coils by weight or coil number/ID, calculates remaining balance, updates `coil_status` (`PARTIALLY USED` / `FINISHED COIL`), and logs the sale in `sales_history`. |
| **Role-Based Access Control** | `Login` authenticates users into `ADMIN`, `OWNER`, `PRODUCTION`, or `OPERATOR` roles, restricting sidebar actions and administrative controls on the `Dashboard`. |
| **Financial & Customer Visibility** | `FinancialDAO` and `FinancialDashboard` compute total/today sales, purchases, and profit; `CustomerManagement` tracks customer GST, contact, and type details. |

---

## 3. Target Users & Roles

- **`ADMIN` / `OWNER`**: Full access to stock entry, stock viewing, customer management, production entry & history, dispatch & sales, financial dashboard, low-stock center, report exports, and administrative dashboard actions.
- **`PRODUCTION` / `OPERATOR`**: Focused operational access to Production entry, Production Queue, and Dispatch Queue (restricted from stock management, financial/sales forms, and history administration).

---

## 4. Dual Interface Support

1. **Desktop GUI (`ui.Login` -> `ui.Dashboard`)**: Primary Java Swing ERP application with role-based sidebar navigation, KPI summary cards, live clock, and notification menu.
2. **CLI Utility (`app.Main` -> `service.StockManagement`)**: Lightweight console menu for quick stock addition, dispatch, and viewing.

