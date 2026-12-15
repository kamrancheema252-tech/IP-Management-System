# IP Management System

**A dual-interface IP address management solution — Java Swing desktop application + browser-based web console, powered by one MySQL database.**

![Java](https://img.shields.io/badge/Java-8%2B-ED8B00?logo=openjdk&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.x-4479A1?logo=mysql&logoColor=white)
![Swing](https://img.shields.io/badge/UI-Java%20Swing%20%2B%20FlatLaf-4B6BFB)
![Web](https://img.shields.io/badge/Web-HTML%20%7C%20CSS%20%7C%20JS-E34F26)
![License](https://img.shields.io/badge/License-MIT-green)

---

## Overview

**IP Management System (IPMS)** is a semester project that solves a small but very real problem in every computer lab and office network: *who is using which IP address?*

Instead of maintaining a paper register or a spreadsheet, this project gives you a single database with **two front-ends**:

| Interface | Technology | Launch with |
|-----------|------------|-------------|
| **Desktop application** | Java Swing + FlatLaf 3.8 | `run.bat` |
| **Web console** | HTML / CSS / JS + built-in Java HTTP server | `run-web.bat` |

Both interfaces read and write the **same MySQL database**, so a record added on the desktop appears instantly in the browser and vice-versa.

---

## Screenshots

| Login screen | Dashboard |
|---|---|
| ![Login](screenshots/login.png) | ![Dashboard](screenshots/dashboard.png) |

| Web console — Overview | Web console — Records |
|---|---|
| ![Web overview](screenshots/web-overview.png) | ![Web records](screenshots/web-records.png) |

---

## Features

### Desktop application (Java Swing)
- **Database-backed login** — credentials verified against the `users` table, not hard-coded in the UI.
- **Modern dashboard** — dark sidebar, rounded stat cards (total / assigned / free IPs), live database status indicator.
- **Add records** — computer name, IP address and status with input validation.
- **Delete records** — button or the <kbd>Delete</kbd> key on the selected row.
- **Live search** — filters by computer name or IP address as you type (260 ms debounce, no button needed).
- **Styled table** — custom cell renderers with coloured status badges and an empty-state message.
- **Toast notifications** — non-blocking success / error feedback.
- **Custom design system** — `Theme.java` (colors, fonts, spacing, buttons), `Icons.java` (vector icons drawn with Java2D), `RoundedPanel.java`, `StatCard.java`.
- **FlatLaf 3.8** look and feel for a professional flat design.

### Web console (browser)
- **Responsive dark UI** with sidebar navigation: *Overview*, *Records*, *About*.
- **Overview page** — KPI cards, subnet distribution summary and recent activity.
- **Records page** — searchable, sortable table with status filters and per-row actions.
- **Add / edit / delete** through modal dialogs with confirmation before deletion.
- **CSV export** of the current record set.
- **Token-based session** — login returns a token that must be sent with every API call.
- **Zero-setup server** — built-in `com.sun.net.httpserver`, no Tomcat or Spring needed.
- **Self-initialising database** — creates the schema and sample rows automatically, and falls back to the next free port (8080, 8081, …) if 8080 is busy.

---

## Technology stack

| Layer | Technology |
|-------|-----------|
| Desktop UI | Java Swing / AWT, FlatLaf 3.8 |
| Web front-end | HTML5, CSS3, vanilla JavaScript (no framework) |
| Web server | `com.sun.net.httpserver` (JDK built-in) |
| Database access | JDBC (`mysql-connector-j`) |
| Database | MySQL 8.x |
| Build / run | `javac` + `java` (bat scripts provided) |

---

## Quick start

### 1. Prerequisites
- **JDK 8 or newer** (`javac -version` should work) — tested on JDK 25
- **MySQL Server 8.x** running on `localhost:3306`

### 2. Create the database (once)
```bash
mysql -u root -p < sql/setup_database.sql
```

### 3. Configure the password (if it is not `123123`)
`src/Database.java` reads the password from the `MYSQL_PASS` environment variable and falls back to `123123`:
```bat
set MYSQL_PASS=your_password
```
or edit the fallback value directly in `src/Database.java`.

### 4. Run
```bat
run.bat        :: desktop application
run-web.bat    :: web console  ->  http://localhost:8080
```

### Default login

| Username | Password |
|----------|----------|
| `admin` | `123123` |

> Full step-by-step instructions, per-OS notes and troubleshooting: **[INSTALLATION.md](INSTALLATION.md)**

---

## Project structure

```
IP-Management-System/
├── src/                      Java source code
│   ├── MainApp.java          Desktop dashboard (entry point of run.bat)
│   ├── LoginDialog.java      Desktop login screen
│   ├── Database.java         JDBC connection factory
│   ├── IPRecord.java         IP record model
│   ├── WebServer.java        HTTP server + JSON API (entry point of run-web.bat)
│   ├── Theme.java            Design system: colors, fonts, components
│   ├── Icons.java            Vector icons drawn with Java2D
│   ├── RoundedPanel.java     Reusable rounded card panel
│   ├── StatCard.java         Dashboard KPI card
│   └── Toast.java            Toast notification component
├── web/                      Web console front-end
│   ├── index.html            Login screen + app shell
│   ├── styles.css            Dark responsive theme
│   └── app.js                Views, charts, modals, toasts, CSV export
├── sql/
│   ├── setup_database.sql    Schema + default user + sample rows
│   ├── database_backup.sql   Full dump of a populated database
│   └── reset-root.sql        Helper used by the password-fix script
├── lib/
│   ├── mysql-connector.jar   MySQL JDBC driver
│   └── flatlaf-3.8.jar       Modern Swing look and feel
├── docs/
│   ├── IP_Management_Report.pdf           Project report
│   ├── IP_Management_Report_English.pdf   Report (English version)
│   ├── IP_Management_Presentation_v2.pptx Presentation slides
│   ├── IP_Management_Viva_Notes.pdf       Viva / defence notes
│   └── IP_Management_Banner.pdf           Exhibition banner
├── screenshots/              UI screenshots used in this README
├── assets/ip-manager.ico     Application icon
├── run.bat                   Build + launch desktop app
├── run-web.bat               Build + launch web console
├── INSTALLATION.md           Setup guide
├── DOCUMENTATION.md          Detailed project documentation
└── LICENSE                   MIT
```

---

## Database schema

Database: **`ip_management`**

**`records`** — the IP allocation register

| Column | Type | Notes |
|--------|------|-------|
| `id` | INT, AUTO_INCREMENT | Primary key |
| `computer_name` | VARCHAR(100) | NOT NULL |
| `ip_address` | VARCHAR(45) | NOT NULL, UNIQUE |
| `status` | VARCHAR(50) | Default `Assigned` |
| `created_at` | TIMESTAMP | Default `CURRENT_TIMESTAMP` |

**`users`** — login accounts

| Column | Type | Notes |
|--------|------|-------|
| `id` | INT, AUTO_INCREMENT | Primary key |
| `username` | VARCHAR(50) | UNIQUE |
| `password` | VARCHAR(50) | Default account: `admin` / `123123` |

---

## REST API (web console)

| Method | Endpoint | Purpose |
|--------|----------|---------|
| `GET` | `/api/ping` | Health check |
| `POST` | `/api/login` | Authenticate, returns a session token |
| `POST` | `/api/logout` | Invalidate the token (`X-Token` header) |
| `GET` | `/api/records?q=&status=` | List / search records |
| `POST` | `/api/records` | Create a record |
| `POST` | `/api/records/update` | Update a record |
| `POST` | `/api/records/delete` | Delete a record |

Full request/response examples: **[DOCUMENTATION.md](DOCUMENTATION.md#9-rest-api-reference)**

---

## Author

**Kamran Ilyas**  
GitHub: [@kamrancheema252-tech](https://github.com/kamrancheema252-tech)  
Semester Project — IP Management System  
December 2026

> *Signature:* **Kamran Ilyas**

---

## License

This project is released under the **MIT License** — see [LICENSE](LICENSE).
