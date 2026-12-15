# System Architecture

MSI Roofings ERP follows a **layered desktop architecture** separating user interface frames/components, service coordination, data access objects, domain models, and MySQL persistence.

---

## 1. High-Level Layered Architecture

```mermaid
flowchart TD
    subgraph Entry["Entry Points"]
        GUIEntry["ui.Login (Swing GUI)"]
        CLIEntry["app.Main (Console CLI)"]
        DBCheck["config.TestConnection"]
    end

    subgraph UI["Presentation Layer (ui.*)"]
        Dash["ui.Dashboard"]
        StockUI["ui.stock.*\n(AddStockForm, ViewStock, SaleForm,\nLowStockCenter, GlobalSearchDialog)"]
        ProdUI["ui.production.*\n(ProductionForm, ProductionPanel,\nProductionQueue, Productionhistory)"]
        DispUI["ui.dispatch.*\n(DispatchQueue, DispatchForm,\nDispatchhistory)"]
        CustUI["ui.customers.*\n(CustomerManagement, AddCustomerDialog)"]
        FinUI["ui.finance.*\n(FinancialDashboard, ExportReports)"]
        CompUI["ui.components.*\n(ModernCard, HeroPanel, SidebarPanel,\nRecentActivityPanel, etc.)"]
    end

    subgraph ServiceUtil["Service & Utility Layer"]
        Svc["service.StockManagement"]
        Util["util.PDFExporter"]
    end

    subgraph Data["Data Access Layer (dao.*)"]
        SDAO["StockDAO"]
        PDAO["ProductionDAO"]
        PQDAO["ProductionQueueDAO"]
        DDAO["DispatchDAO"]
        CDAO["CustomerDAO"]
        FDAO["FinancialDAO"]
    end

    subgraph Domain["Domain Models & Config"]
        Models["model.Stock, model.Production"]
        DBConn["config.DatabaseConnection"]
    end

    DB[("MySQL Database\n(msi_stock)")]

    GUIEntry --> Dash
    CLIEntry --> Svc
    DBCheck --> DBConn

    Dash --> StockUI
    Dash --> ProdUI
    Dash --> DispUI
    Dash --> CustUI
    Dash --> FinUI
    Dash --> CompUI
    Dash --> DBConn

    FinUI --> Util
    FinUI --> FDAO
    CustUI --> CDAO
    CustUI --> Util
    StockUI --> SDAO
    ProdUI --> PDAO
    ProdUI --> PQDAO
    DispUI --> DDAO
    Svc --> SDAO

    SDAO --> Models
    PDAO --> Models
    Data --> DBConn
    DBConn --> DB
```

---

## 2. Operational Data Flow

```mermaid
flowchart LR
    Purchase["1. Coil Purchase\n(AddStockForm)"] --> StockTbl[("stock\nSEALED COIL -> PARTIALLY USED -> FINISHED COIL")]
    StockTbl --> DirectSale["2a. Direct Coil Sale\n(SaleForm -> StockDAO)"]
    DirectSale --> SalesTbl[("sales_history")]

    StockTbl --> ProdEntry["2b. Production Order\n(ProductionForm -> ProductionDAO)"]
    ProdEntry --> PQueueTbl[("production_queue\n& production_queue_items")]
    ProdEntry --> PHistTbl[("production_history")]

    VehicleIn["3. Vehicle Arrival\n(DispatchQueue)"] --> DQueueTbl[("dispatch_queue\nWaiting -> Completed")]
    PHistTbl --> DispatchExec["4. Dispatch Matching\n(DispatchForm -> DispatchDAO)"]
    DQueueTbl --> DispatchExec
    DispatchExec --> DHistTbl[("dispatch_history")]

    StockTbl --> DashKPI["Dashboard KPIs &\nFinancialDashboard"]
    PQueueTbl --> DashKPI
    PHistTbl --> DashKPI
    DQueueTbl --> DashKPI
    DHistTbl --> DashKPI
```

---

## 3. Directory & Package Structure

```text
.
├── assets/
│   └── icons/               # PNG icons loaded by Dashboard
├── docs/
│   ├── PROJECT_OVERVIEW.md  # Problem, solution, roles, and capabilities
│   ├── IMPLEMENTATION.md    # Package guide, workflows, and build/run steps
│   └── ARCHITECTURE.md      # Layered architecture and database schema
├── lib/
│   └── mysql-connector-j-9.7.0.jar
├── src/
│   ├── app/                 # CLI entry point (Main)
│   ├── config/              # JDBC connection & DB test
│   ├── dao/                 # SQL queries & transactional persistence
│   ├── model/               # POJO domain entities (Stock, Production)
│   ├── service/             # CLI business facade (StockManagement)
│   ├── ui/                  # Swing windows, feature modules & components
│   └── util/                # Report export utilities (PDFExporter)
├── .gitignore
└── README.md
```

---

## 4. Database Schema Overview (`msi_stock`)

Based on SQL statements in `dao.*` and `ui.*`, the application interacts with the following MySQL tables:

| Table | Role | Key Fields Referenced in Code |
| :--- | :--- | :--- |
| `stock` | Raw & remaining coil inventory | `id`, `date`, `party_name`, `brand`, `thickness`, `colour`, `weight`, `original_weight`, `balance_weight`, `coil_status`, `meter`, `coil_average`, `rate`, `total_amount`, `bill_number`, `vehicle_number`, `coil_no` |
| `production_queue` | Active & scheduled production orders | `id`, `party_name`, `bill_number`, `production_date`, `dispatch_due_date`, `brand`, `thickness`, `colour`, `running_feet`, `weight`, `status` (`STARTED`, `COMPLETED`), `created_at`, `completed_at` |
| `production_queue_items` | Cut-sheet line items per production order | `id`, `queue_id`, `size`, `pieces`, `running_feet`, `approx_weight` |
| `production_history` | Production batch log used by dashboard & dispatch | `id`, `party_name`, `bill_number`, `production_date`, `dispatch_due_date`, `brand`, `thickness`, `colour`, `running_feet`, `weight`, `rate` |
| `dispatch_queue` | Vehicles waiting for loading | `id`, `vehicle_number`, `driver_name`, `party_name`, `arrival_time`, `status` (`Waiting`, `Completed`) |
| `dispatch_history` | Completed dispatches tied to production batches | `id`, `production_id`, `party_name`, `brand`, `thickness`, `colour`, `running_feet`, `weight`, `vehicle_number`, `rate`, `total_amount`, `dispatch_date` |
| `sales_history` | Direct coil sales / weighbridge dispatches | `sale_date`, `party_name`, `brand`, `thickness`, `colour`, `dispatch_weight`, `balance_weight`, `coil_status`, `selling_rate`, `weigh_bridge_weight`, `total_amount` |
| `customers` | Customer master records | `customer_name`, `gst_no`, `phone`, `email`, `address`, `city`, `state`, `pincode`, `customer_type`, `created_at` |

---

## 5. Architectural Observations & Recommended Next Steps

1. **Externalize Configuration & Credentials:** `DatabaseConnection` currently holds local MySQL credentials and `Login` uses hardcoded role credentials. Moving DB settings to a `.properties` / environment config and storing hashed user accounts in MySQL would harden security.
2. **Connection Pooling:** DAOs currently open and close a fresh `DriverManager.getConnection(...)` per operation. Introducing a lightweight pool (e.g., HikariCP) would reduce connection overhead on dashboard refreshes.
3. **Background Workers for UI Queries:** `Dashboard.loadDashboardStatistics()` runs SQL queries on the Swing EDT; offloading queries via `SwingWorker` would keep the UI responsive under slower database connections.
4. **True PDF Generation:** `PDFExporter` currently writes plain text to a `.pdf` filename as an initial stub; integrating a library such as Apache PDFBox or OpenPDF would produce valid binary PDF reports.

