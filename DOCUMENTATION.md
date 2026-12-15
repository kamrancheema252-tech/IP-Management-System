# Project Documentation — IP Management System

**Author:** Kamran Ilyas
**Project:** IP Management System (IPMS)
**Type:** Semester project
**Date:** December 2026
**License:** MIT

---

## Table of contents

1. [Introduction](#1-introduction)
2. [Problem statement and objectives](#2-problem-statement-and-objectives)
3. [Scope](#3-scope)
4. [Functional requirements](#4-functional-requirements)
5. [Non-functional requirements](#5-non-functional-requirements)
6. [System architecture](#6-system-architecture)
7. [Module design](#7-module-design)
8. [Database design](#8-database-design)
9. [REST API reference](#9-rest-api-reference)
10. [Web front-end design](#10-web-front-end-design)
11. [Desktop UI design](#11-desktop-ui-design)
12. [Validation rules](#12-validation-rules)
13. [Security considerations](#13-security-considerations)
14. [Testing](#14-testing)
15. [Limitations](#15-limitations)
16. [Future enhancements](#16-future-enhancements)
17. [Conclusion](#17-conclusion)
18. [References](#18-references)
19. [Author and signature](#19-author-and-signature)

---

## 1. Introduction

Every device on a TCP/IP network needs a unique IP address. In a lab, office or campus
network the addresses are often handed out informally — written in a notebook, kept in a
spreadsheet, or simply remembered by the person who configured the machine. The result is
predictable: duplicate addresses, "who owns 192.168.1.37?" arguments, and long debugging
sessions caused by an IP conflict.

**IP Management System (IPMS)** is a small, self-contained application that replaces that
paper register with a proper database and a clean interface. An administrator can register a
computer together with its IP address and a status (*Assigned*, *Free* or *Reserved*), search
the register instantly, update a machine's details, and delete records that are no longer
valid.

The distinguishing feature of this project is that it ships **two independent user interfaces
on top of a single data source**:

1. a **Java Swing desktop application** for day-to-day administration on a lab PC, and
2. a **browser-based web console** served by a lightweight HTTP server written in pure Java.

Both clients perform the same operations through JDBC and therefore always show the same data.
The project demonstrates layered application design, database normalisation, prepared
statements, form validation, session handling and responsive front-end development — without
depending on a heavyweight framework.

---

## 2. Problem statement and objectives

### Problem statement

Manual or spreadsheet-based IP tracking is error-prone, has no uniqueness enforcement, no
search, no status history and no single source of truth when more than one person manages the
network.

### Objectives

| # | Objective |
|---|-----------|
| O1 | Store IP allocations in a relational database with a enforced uniqueness constraint. |
| O2 | Provide a secure, database-backed login instead of hard-coded credentials. |
| O3 | Allow administrators to add, view, search, update and delete records. |
| O4 | Present the data through two different clients (desktop and web) sharing one schema. |
| O5 | Validate all user input before it reaches the database. |
| O6 | Keep the deployment simple — JDK and MySQL only, no application server. |

---

## 3. Scope

**In scope**

- Single network / single administrator workflow.
- IPv4 address registration with a computer name and a status flag.
- Search by computer name or IP address, filter by status.
- Web console with CSV export.

**Out of scope**

- Automatic discovery of devices (no SNMP / ARP scanning).
- DHCP server integration.
- Multi-user roles and permissions beyond the single `admin` account.
- IPv6 allocation and subnet calculation beyond display grouping.

---

## 4. Functional requirements

| ID | Requirement | Where implemented |
|----|-------------|-------------------|
| FR-01 | The system shall authenticate a user against the `users` table. | `LoginDialog.java`, `WebServer.validUser()` |
| FR-02 | A failed login shall show an error and shall not open the dashboard. | `LoginDialog.java` |
| FR-03 | The dashboard shall display total, assigned and free record counts. | `MainApp.java` stat cards, `web/app.js` `stats()` |
| FR-04 | The user shall be able to add a record with computer name, IP and status. | `MainApp.addRecord()`, `POST /api/records` |
| FR-05 | The system shall reject duplicate IP addresses. | DB `UNIQUE` + explicit pre-check |
| FR-06 | The user shall be able to search records by name or IP. | `MainApp.search()`, `GET /api/records?q=` |
| FR-07 | The user shall be able to delete a record after confirmation. | `MainApp.deleteRecord()`, `POST /api/records/delete` |
| FR-08 | The web console shall allow editing an existing record. | `POST /api/records/update` |
| FR-09 | The record list shall indicate the database connection state. | Status dot in `MainApp`, `db` flag in `/api/ping` |
| FR-10 | The web console shall export the visible records as CSV. | `exportCsv()` in `web/app.js` |
| FR-11 | The system shall create the schema and sample data on first run. | `WebServer.initDatabase()` |
| FR-12 | The web server shall use the next free port if 8080 is busy. | `WebServer.main()` |

---

## 5. Non-functional requirements

| Aspect | Requirement |
|--------|-------------|
| **Portability** | Runs on any OS with JDK 8+; only the launch scripts are Windows-specific. |
| **Performance** | Search responses are effectively instant for thousands of rows thanks to SQL `LIKE` filtering and a debounced UI (260 ms). |
| **Usability** | Consistent dark theme, clear labels, inline validation messages, toast feedback, keyboard shortcut for delete. |
| **Reliability** | All SQL uses `PreparedStatement`; connections are closed with try-with-resources. |
| **Maintainability** | Layered packages (model / data / UI / web), one responsibility per class, no duplicated SQL strings across layers. |
| **Deployability** | No build tool required; two batch files compile and run everything. |
| **Responsiveness** | Web console adapts from desktop to tablet widths using CSS grid/flex and a collapsible sidebar. |

---

## 6. System architecture

```
                    ┌──────────────────────────┐
                    │      MySQL 8.x           │
                    │   database: ip_management│
                    │   tables: records, users │
                    └────────────▲─────────────┘
                                 │ JDBC (mysql-connector.jar)
              ┌──────────────────┴───────────────────┐
              │                                      │
   ┌──────────┴───────────┐              ┌───────────┴────────────┐
   │  Desktop client      │              │  Web client            │
   │  Java Swing + FlatLaf│              │  index.html/styles.css │
   │  MainApp             │              │  app.js  (fetch API)   │
   │  LoginDialog         │              │         │              │
   │  Theme/Icons/Toast   │              │         │ JSON/HTTP    │
   └──────────────────────┘              │  ┌──────▼───────────┐  │
                                         │  │ WebServer.java   │  │
                                         │  │ com.sun.net.http │  │
                                         │  │ server + REST API│  │
                                         │  └──────────────────┘  │
                                         └────────────────────────┘
```

### Layers

| Layer | Responsibility | Classes / files |
|-------|----------------|-----------------|
| Presentation | Rendering, user interaction | `MainApp`, `LoginDialog`, `Theme`, `Icons`, `StatCard`, `Toast`, `RoundedPanel`, `web/*` |
| Application / API | Request handling, validation, session tokens | `WebServer` |
| Data access | Connections, queries, schema bootstrap | `Database`, SQL inside `MainApp` / `WebServer` |
| Model | Plain data carriers | `IPRecord`, `MainApp.Record` |
| Persistence | Tables, constraints, indexes | MySQL |

### Request flow (web)

1. The browser loads `index.html` from the static handler.
2. `app.js` sends `POST /api/login` with form-encoded credentials.
3. `WebServer` verifies the credentials against `users` and returns a random UUID token.
4. Every later call includes `X-Token`; the server rejects unknown tokens with **401**.
5. Data calls run parameterised SQL and return JSON, which `app.js` renders.

### Request flow (desktop)

1. `LoginDialog` validates credentials, then opens `MainApp`.
2. `MainApp` runs `SELECT` queries directly through `Database.getConnection()`.
3. Inserts and deletes are followed by a `loadAll()` refresh so the table and stat cards stay in sync.

---

## 7. Module design

| File | Lines (approx.) | Purpose |
|------|-----------------|---------|
| `src/MainApp.java` | 787 | Main window: sidebar, KPI cards, quick-add bar, search field, table, delete action, toasts. Contains `Record`, `NavButton`, `StatusRenderer`, `CellRenderer`, `Pill` inner classes. |
| `src/LoginDialog.java` | 311 | Modal login with gradient branding panel, show/hide password, database error handling. |
| `src/Database.java` | 36 | Central JDBC configuration; resolves host, database, user and password (env var `MYSQL_PASS` supported). |
| `src/IPRecord.java` | 24 | Immutable model: `id`, `computerName`, `ipAddress`, `status` with getters/setters. |
| `src/WebServer.java` | 470 | Static file server for `web/`, REST API, token store, schema bootstrap, port fallback, browser auto-open. |
| `src/Theme.java` | 287 | Design tokens (colours, fonts, radii, spacing) and factory methods for styled fields, buttons, labels. |
| `src/Icons.java` | 221 | Vector icons drawn with `Graphics2D` (grid, plus, search, refresh, database, trash, etc.) — no image assets needed. |
| `src/RoundedPanel.java` | 73 | `JPanel` subclass painting an anti-aliased rounded rectangle. |
| `src/StatCard.java` | 38 | KPI tile: icon + value + caption. |
| `src/Toast.java` | 106 | Fade-in/out notification with success/error variants. |
| `web/index.html` | 160 | Login view, app shell, sidebar navigation, modal and toast containers. |
| `web/styles.css` | 608 | Dark theme, CSS variables, cards, tables, badges, responsive breakpoints. |
| `web/app.js` | 674 | API helper, state, view router, renderers, modals, CSV export, subnet grouping. |

### Design patterns used

- **Factory methods** — `Theme.field()`, `Theme.button()`, `Theme.label()` centralise styling.
- **MVC-style separation** — model (`IPRecord`), data/API (`Database`, `WebServer`), view (`MainApp`, `web/*`).
- **Observer** — Swing listeners and DOM event delegation keep UI in sync with state.
- **Template / renderer** — `StatusRenderer` and `recordRow()` map a status value to a coloured badge.

---

## 8. Database design

**Database name:** `ip_management`
**Engine:** InnoDB · **Charset:** utf8mb4 · **Normal form:** 3NF (no repeating groups, no partial or transitive dependencies)

### 8.1 `records`

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | `INT` | PK, AUTO_INCREMENT | Surrogate key |
| `computer_name` | `VARCHAR(100)` | NOT NULL | Hostname of the machine |
| `ip_address` | `VARCHAR(45)` | NOT NULL, **UNIQUE** | IPv4 address (45 chars also allows IPv6 later) |
| `status` | `VARCHAR(50)` | DEFAULT `'Assigned'` | `Assigned`, `Free` or `Reserved` |
| `created_at` | `TIMESTAMP` | DEFAULT CURRENT_TIMESTAMP | Audit timestamp |

### 8.2 `users`

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | `INT` | PK, AUTO_INCREMENT | Surrogate key |
| `username` | `VARCHAR(50)` | UNIQUE | Login name |
| `password` | `VARCHAR(120)` | — | Login password |

### 8.3 Entity relationship

```
   USERS                                  RECORDS
 ┌──────────────┐                     ┌────────────────────┐
 │ id        PK │                     │ id             PK  │
 │ username  UQ │                     │ computer_name      │
 │ password     │                     │ ip_address     UQ  │
 └──────────────┘                     │ status             │
                                      │ created_at         │
                                      └────────────────────┘
```

There is no foreign key between the tables in this version: authentication is global
(one administrator manages the whole register). A `created_by` column referencing
`users.id` is listed as future work.

### 8.4 Seed data

`sql/setup_database.sql` inserts three rows (`PC-LAB-01…03`). The web server additionally
seeds eight representative rows (`SERVER-01`, `PRINTER-01`, `CCTV-NODE-02`, …) on an empty
table so the dashboard and charts are never blank during a demonstration.

### 8.5 Key queries

```sql
-- list / search
SELECT id, computer_name, ip_address, status, created_at
FROM records
WHERE (computer_name LIKE ? OR ip_address LIKE ?)
  AND status = ?
ORDER BY id ASC;

-- duplicate guard
SELECT id FROM records WHERE ip_address = ? AND id <> ?;

-- insert
INSERT INTO records (computer_name, ip_address, status) VALUES (?, ?, ?);
```

All statements are **parameterised**, which prevents SQL injection.

---

## 9. REST API reference

Base URL: `http://localhost:8080`
Request bodies are `application/x-www-form-urlencoded`; responses are JSON.

### 9.1 `GET /api/ping`

```json
{ "ok": true, "db": true, "version": "1.0" }
```

`db` reports whether a JDBC connection could be opened.

### 9.2 `POST /api/login`

| Field | Type | Required |
|-------|------|----------|
| `username` | string | yes |
| `password` | string | yes |

```json
{ "ok": true, "token": "b0f1…-…", "user": "admin" }
```

Failure: **401** `{ "ok": false, "error": "Invalid username or password" }`

### 9.3 `POST /api/logout`

Header `X-Token: <token>`. Removes the token from the in-memory store.

### 9.4 `GET /api/records?q=&status=`

| Query | Meaning |
|-------|---------|
| `q` | substring match on computer name **or** IP |
| `status` | `Assigned`, `Free`, `Reserved` or `all` |

```json
{
  "ok": true,
  "items": [
    {
      "id": 1,
      "computerName": "PC-LAB-01",
      "ipAddress": "192.168.1.10",
      "status": "Assigned",
      "createdAt": "2026-12-13T10:15:30"
    }
  ]
}
```

Requires `X-Token`.

### 9.5 `POST /api/records`

| Field | Type | Required |
|-------|------|----------|
| `computerName` | string (≤100) | yes |
| `ipAddress` | valid IPv4 | yes |
| `status` | `Assigned` / `Free` / `Reserved` | no (default `Assigned`) |

Success: `{ "ok": true, "id": 12 }`
Errors: **400** validation, **409** duplicate IP.

### 9.6 `POST /api/records/update`

Fields: `id`, `computerName`, `ipAddress`, `status`.
Success: `{ "ok": true }` · **404** if the id does not exist · **409** if the new IP belongs to another record.

### 9.7 `POST /api/records/delete`

Field: `id`. Success: `{ "ok": true }` · **404** if not found.

### 9.8 Status codes

| Code | Meaning |
|------|---------|
| 200 | Success |
| 400 | Validation error |
| 401 | Missing / expired token |
| 404 | Unknown endpoint or record |
| 409 | Duplicate IP |
| 500 | Database or server error |

---

## 10. Web front-end design

- **Structure:** a login view and an app shell (sidebar + top bar + view container).
- **Routing:** `setView('overview' | 'records' | 'about')` toggles sections and the active nav item; no page reloads.
- **State:** one `state` object holds the token, the record list and the current view. `render()` is called after every mutation.
- **Overview:** KPI cards (total, assigned, free, reserved), subnet grouping via `subnetOf(ip)` (e.g. `192.168.1.x`) and a recent-records list.
- **Records:** full table with search box, status filter, edit and delete buttons per row.
- **Modals:** `openRecordModal(rec)` handles both create and edit; `confirmDelete(rec)` asks before deleting.
- **CSV export:** `exportCsv()` serialises the *visible* rows (respecting the current filter) and triggers a download via a Blob URL.
- **Accessibility / safety:** all dynamic text passes through `esc()` before being inserted into HTML, preventing XSS.
- **Styling:** CSS custom properties for colours and radii, grid-based layout, breakpoints for narrow screens.

---

## 11. Desktop UI design

- **Login window:** split layout — a branded gradient panel with the product name and a white form card. Inline error label, Enter-to-submit, show/hide password toggle.
- **Main window:** fixed dark sidebar with navigation, a header with a live database dot and timestamp, three stat cards, a quick-add bar (name + IP + Add), a search field with a debounce timer, and a styled `JTable`.
- **Table:** custom header renderer, row height 44 px, alternating row colours, coloured *Pill* badges for status, empty-state panel when there are no rows.
- **Shortcuts:** <kbd>Delete</kbd> removes the selected row, <kbd>Ctrl</kbd>+<kbd>F</kbd> focuses search, <kbd>F5</kbd> refreshes, <kbd>Enter</kbd> in the IP field adds the record.
- **Feedback:** toasts (top-right, auto-dismiss) for success and error messages; `JOptionPane` for destructive confirmations.
- **Icons:** all vector icons are generated at runtime by `Icons.java`, so the project has no external image dependency except the app icon.

---

## 12. Validation rules

| Rule | Desktop | Web / API |
|------|---------|-----------|
| Computer name required | ✔ | ✔ |
| Computer name ≤ 100 chars | — | ✔ |
| IP required | ✔ | ✔ |
| Valid IPv4 format (0–255 per octet) | — (relies on duplicate check) | ✔ regex |
| Status ∈ {Assigned, Free, Reserved} | fixed value | ✔ |
| IP must be unique | ✔ pre-check + DB constraint | ✔ pre-check + DB constraint |
| Login fields non-empty | ✔ | ✔ |

---

## 13. Security considerations

**Implemented**

- Prepared statements everywhere → protection against SQL injection.
- Session tokens for the web API (`UUID`), invalidated on logout; the token is required by every data endpoint.
- Output escaping on the client (`esc()`) → protection against stored XSS.
- Static file handler normalises paths and refuses files outside `web/` (path traversal guard).
- Credentials can be supplied through the `MYSQL_PASS` environment variable instead of being committed.

**Known gaps (documented honestly)**

- Passwords are stored in plain text; production systems must hash them (BCrypt/Argon2) with a per-user salt.
- Tokens live in server memory, so a restart logs everyone out; they also never expire on their own.
- The HTTP server speaks plain HTTP, not HTTPS.
- One role only (administrator); no audit trail.

---

## 14. Testing

### Test environment

| Item | Value |
|------|-------|
| OS | Windows 11 |
| Java | JDK 25.0.4 |
| MySQL | 8.0 |
| Browser | Chrome / Edge |
| Interface | Desktop + Web |

### Test cases

| ID | Scenario | Steps | Expected | Result |
|----|----------|-------|----------|--------|
| T-01 | Valid login | `admin` / `123123` | Dashboard opens | Pass |
| T-02 | Invalid login | `admin` / `wrong` | Error message, no access | Pass |
| T-03 | Empty login fields | Submit blank | Validation message | Pass |
| T-04 | Add record | Name `PC-TEST`, IP `10.0.0.5` | Row appears, counts increase | Pass |
| T-05 | Duplicate IP | Add `10.0.0.5` again | "IP already exists" warning | Pass |
| T-06 | Missing field | Add with blank IP | Warning dialog / 400 | Pass |
| T-07 | Invalid IPv4 (web) | `999.1.1.1` | 400 with format message | Pass |
| T-08 | Search by name | Type `lab` | Only matching rows | Pass |
| T-09 | Search by IP | Type `192.168.1` | Matching subnet rows | Pass |
| T-10 | Delete with confirmation | Select row → Delete | Row removed, counts update | Pass |
| T-11 | Edit record (web) | Change status to `Reserved` | Badge and filter update | Pass |
| T-12 | CSV export | Click Export | File contains visible rows | Pass |
| T-13 | Session expiry | Clear token, call API | 401 "Session expired" | Pass |
| T-14 | DB offline | Stop MySQL, refresh | Error state / `db:false` | Pass |
| T-15 | Port collision | Start two servers | Second uses 8081 | Pass |
| T-16 | Shared data | Add on web, open desktop | Record visible in both | Pass |

### Compilation check

```bat
javac -encoding UTF-8 -cp "lib\*" -d out src\*.java
```

Builds with zero warnings on JDK 25.

---

## 15. Limitations

- IPv4 only in the UI validation.
- No pagination — the table renders every matching row (fine for lab-sized data, not for thousands of entries).
- Passwords are not hashed and there is no password-change screen.
- Web sessions are in-memory and do not survive a server restart.
- The desktop client and web client duplicate some validation logic (two front-ends, one schema).
- `created_at` is displayed only in the web console.
- No automated test suite; testing is manual (table above).

---

## 16. Future enhancements

1. Hash passwords (BCrypt) and add a change-password / user-management screen.
2. Add `created_by` and `updated_at` columns, plus an audit log table.
3. Pagination and server-side sorting for large registers.
4. Subnet planner: suggest the next free host address inside a chosen range.
5. Import/export full database backups from the UI.
6. Device discovery via `ping` sweep or ARP table reading.
7. Role-based access (admin / operator / read-only) and HTTPS support.
8. Unit tests for the validation layer and integration tests for the API.

---

## 17. Conclusion

IP Management System turns a manual, error-prone register into a reliable database-backed
application. It delivers the complete CRUD workflow required for day-to-day IP allocation,
enforces uniqueness and valid input at every entry point, and — most importantly — proves the
value of a layered design: the same schema and the same business rules serve a Swing desktop
client and a modern browser console without duplication of data.

The project strengthened practical skills in JDBC, SQL schema design, Swing custom painting,
HTTP server programming, JSON APIs, and responsive front-end development, and it leaves a
clear, documented path for the enhancements listed above.

---

## 18. References

1. Oracle. *The Java Tutorials — Creating a GUI with Swing.* https://docs.oracle.com/javase/tutorial/uiswing/
2. Oracle. *JDBC API Documentation.* https://docs.oracle.com/javase/8/docs/technotes/guides/jdbc/
3. MySQL. *MySQL 8.0 Reference Manual.* https://dev.mysql.com/doc/refman/8.0/en/
4. FormDev. *FlatLaf — Flat Look and Feel.* https://www.formdev.com/flatlaf/
5. Oracle. *com.sun.net.httpserver package summary.* https://docs.oracle.com/javase/8/docs/jre/api/net/httpserver/spec/
6. MDN Web Docs. *Fetch API.* https://developer.mozilla.org/en-US/docs/Web/API/Fetch_API
7. IEEE. *IEEE 802.3 / RFC 791 — Internet Protocol.* https://www.rfc-editor.org/rfc/rfc791

---

## 19. Author and signature

| | |
|---|---|
| **Project title** | IP Management System (IPMS) |
| **Student name** | **Kamran Ilyas** |
| **Project type** | Semester project |
| **Interfaces** | Java Swing desktop application + web console |
| **Database** | MySQL 8 (`ip_management`) |
| **Submission date** | December 2026 |

**Declaration:** I declare that this project is my own work. The source code, documentation and
user interfaces were designed and implemented by me, and any external libraries used
(MySQL Connector/J, FlatLaf) are credited in the references above.

**Signature:**

```
_______________________________
Kamran Ilyas
December 2026
```
