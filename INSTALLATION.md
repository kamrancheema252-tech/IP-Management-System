# Installation & Setup Guide

This guide takes you from a fresh computer to a running **IP Management System** in about ten minutes.
It covers the desktop application and the web console, database setup, configuration and the most
common problems.

---

## 1. Requirements

| Requirement | Minimum | Notes |
|-------------|---------|-------|
| Operating system | Windows 10 / 11 | Scripts are `.bat`. Linux/macOS instructions are in section 7. |
| Java JDK | 8 | JDK 17+ recommended; tested on **JDK 25** |
| MySQL Server | 8.0 | Must be running on `localhost:3306` |
| Disk space | ~15 MB | Excluding the JDK and MySQL |
| Browser | Any modern browser | Only for the web console |

Both libraries are already included, so **no Maven/Gradle download is needed**:

- `lib/mysql-connector.jar` — MySQL JDBC driver
- `lib/flatlaf-3.8.jar` — FlatLaf look and feel for the desktop UI

---

## 2. Install Java

1. Download a JDK (Temurin, Oracle JDK or Microsoft OpenJDK).
2. Install it and make sure **"Add to PATH"** is selected.
3. Open a new terminal and verify:

```bat
java -version
javac -version
```

Both commands must print a version. If `javac` is not recognised, the JDK is missing or not on `PATH`.

---

## 3. Install and start MySQL

1. Install **MySQL Server 8.x** (MySQL Installer for Windows).
2. During setup choose a root password — remember it, you will need it in section 4.
3. Check that the service is running:

```powershell
Get-Service MySQL80
```

Expected `Status: Running`. Start it if needed:

```powershell
Start-Service MySQL80
```

---

## 4. Create the database

Open a terminal in the project folder and run:

```bat
mysql -u root -p < sql\setup_database.sql
```

Enter the root password when prompted. The script creates:

- database `ip_management`
- table `records` (with three sample rows)
- table `users` (with the default account `admin` / `123123`)

> Prefer a GUI? Open `sql/setup_database.sql` in **MySQL Workbench** and click ⚡ Execute.

Verify it worked:

```bat
mysql -u root -p -e "USE ip_management; SHOW TABLES; SELECT * FROM records;"
```

---

## 5. Set the database password

`src/Database.java` uses this order:

1. the `MYSQL_PASS` environment variable, if it exists;
2. otherwise the fallback value `123123`.

**Option A — environment variable (recommended, keeps the password out of the code):**

```bat
set MYSQL_PASS=your_root_password
```

To make it permanent:

```powershell
setx MYSQL_PASS "your_root_password"
```

(Open a new terminal afterwards.)

**Option B — edit the source:** change the fallback string in `src/Database.java`:

```java
private static final String PASS = System.getenv().getOrDefault("MYSQL_PASS", "your_root_password");
```

> If your root password happens to be `123123`, nothing needs to be changed.

---

## 6. Run the application

### 6.1 Desktop application

```bat
run.bat
```

The script compiles everything from `src/` into `out/` and starts the Swing GUI.
Log in with:

```
Username: admin
Password: 123123
```

### 6.2 Web console

```bat
run-web.bat
```

This builds the project, starts the built-in HTTP server and opens
**http://localhost:8080** automatically. Keep the console window open while you use it;
close it (or press <kbd>Ctrl</kbd>+<kbd>C</kbd>) to stop the server.

If port 8080 is already in use, the server automatically tries 8081, 8082, … and prints
the address it actually bound to.

### 6.3 Manual build (optional)

```bat
javac -encoding UTF-8 -cp "lib\*" -d out src\*.java

:: desktop
java -cp "out;lib\*" MainApp

:: web console
java -cp "out;lib\*" WebServer --open
```

---

## 7. Linux / macOS

The `.bat` scripts are Windows-only; the Java commands are identical apart from the
classpath separator (`:` instead of `;`).

```bash
# 1. database
mysql -u root -p < sql/setup_database.sql

# 2. password (or edit src/Database.java)
export MYSQL_PASS=your_root_password

# 3. build
javac -encoding UTF-8 -cp "lib/*" -d out src/*.java

# 4. run
java -cp "out:lib/*" MainApp
java -cp "out:lib/*" WebServer --open
```

---

## 8. Troubleshooting

| Symptom | Cause | Fix |
|---------|-------|-----|
| `javac is not recognized` | JDK missing or not on `PATH` | Install a JDK, enable "Add to PATH", reopen the terminal |
| `Access denied for user 'root'@'localhost'` | Wrong MySQL password | Set `MYSQL_PASS`, or edit `src/Database.java` |
| `Unknown database 'ip_management'` | Setup script not executed | Run `sql/setup_database.sql` (section 4) |
| `Communications link failure` | MySQL service is stopped | `Start-Service MySQL80` |
| `Public Key Retrieval is not allowed` | Old JDBC URL | Already handled: the URL contains `allowPublicKeyRetrieval=true` |
| `Port 8080 already in use` | Another server is running | The app picks the next free port automatically; check the console output |
| Login fails with correct password | Rows missing from `users` | Re-run the setup script; it re-inserts `admin` / `123123` |
| Table is empty after login | No records in the database | Add one from the UI, or run `sql/database_backup.sql` |
| `Duplicate entry ... for key 'ip_address'` | That IP is already assigned | Each IP must be unique — edit or delete the existing record |
| Web page loads but shows "offline" | Server started from the wrong folder | Run `run-web.bat` from the project root so `web/` is found |

### Reset the root password (Windows helper)

If the root password is unknown, `sql/reset-root.sql` plus an elevated command prompt can be
used. Editing `my.ini` to add `skip-grant-tables`, restarting MySQL, running the `ALTER USER`
statement and removing the flag again is the safe manual procedure.

---

## 9. Uninstall / clean build

- Delete the `out/` folder to remove compiled classes — `run.bat` rebuilds them.
- To drop the database:

```sql
DROP DATABASE ip_management;
```
