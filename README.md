# MSI Roofings ERP / Stock Management System

Desktop ERP & inventory management application built with Java Swing and MySQL (JDBC).

## Documentation

- [Project Overview (Problem & Solution)](docs/PROJECT_OVERVIEW.md)
- [Implementation Guide](docs/IMPLEMENTATION.md)
- [System Architecture](docs/ARCHITECTURE.md)

## Project Structure

```text
.
├── assets/
│   └── icons/               # Dashboard & card PNG icons
├── docs/
│   ├── PROJECT_OVERVIEW.md  # Problem statement, solution & roles
│   ├── IMPLEMENTATION.md    # Modules, workflows & build guide
│   └── ARCHITECTURE.md      # Layered design & database schema
├── lib/
│   └── mysql-connector-j-9.7.0.jar
├── src/
│   ├── app/                 # CLI entry point (Main)
│   ├── config/              # Database connection & connection test
│   ├── dao/                 # Data Access Objects (JDBC queries)
│   ├── model/               # Domain models (Stock, Production)
│   ├── service/             # Business/service layer (StockManagement)
│   ├── ui/                  # Login & Dashboard windows
│   │   ├── components/      # Reusable Swing UI components
│   │   ├── customers/       # Customer management screens
│   │   ├── dispatch/        # Dispatch forms, queue, and history
│   │   ├── finance/         # Financial dashboard & report exports
│   │   ├── production/      # Production forms, panel, queue, and history
│   │   └── stock/           # Stock entry, view, sales, search, and alerts
│   └── util/                # Export helpers (PDFExporter)
├── .gitignore
└── README.md
```

## Build & Run

Compile all sources into `out/`:

```zsh
mkdir -p out
javac -d out -cp "lib/*" $(find src -name "*.java")
```

Run the GUI application (Login -> Dashboard):

```zsh
java -cp "out:lib/*" ui.Login
```

Run the CLI interface:

```zsh
java -cp "out:lib/*" app.Main
```

Test database connectivity:

```zsh
java -cp "out:lib/*" config.TestConnection
```

