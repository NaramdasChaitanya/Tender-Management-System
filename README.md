<p align="center"><img src="tendernova/src/main/webapp/assets/logo.svg" alt="TenderNova" width="300"></p>

# TenderNova Procurement Portal — Bidding and Award

A complete, working procurement portal for public tenders: suppliers register and bid, administrators
publish tenders and award contracts, evaluators score and compare bids, and a scheduled service closes
tenders the moment their deadline passes. Bids stay **sealed** until the tender closes, and every
privileged action lands in an audit trail.

This repository contains the implementation of **TenderNova**, a layered, test-covered Java
Servlet/JSP application in [`tendernova/`](tendernova), together with the reusable UI component
library in [`component-library/`](component-library) and Playwright browser tests in [`e2e/`](e2e).

> **Course project** — UEL Tender Management System · submission **20 December 2026**.
>
> | Member | Student ID | Role |
> |---|---|---|
> | Chaitanya Naramdas | 4100992 | Group Leader & Product Owner |
> | Akhiranandh Reddy Peddi | 4098703 | Scrum Master |
> | Vishnuvardhan Thigulla | 4092939 | Metrics & Code Reviewer |
>

---

## Why this is more than the original

The legacy application implemented roughly one use case end to end. TenderNova implements all of them,
including the two actors the original diagram left out (Evaluator and Scheduler):

| Actor | Capability | Status |
|---|---|---|
| Supplier | Register and apply for empanelment | ✅ |
| Supplier | View empanelment status | ✅ |
| Supplier | Browse and search published tenders | ✅ |
| Supplier | Download tender documents | ✅ |
| Supplier | Submit a sealed bid with documents | ✅ |
| Supplier | Edit / revise a bid before the deadline | ✅ |
| Supplier | Withdraw a bid before the deadline | ✅ |
| Supplier | View own bid history and revisions | ✅ |
| Supplier | View award result and notifications | ✅ |
| All roles | Edit profile and change password | ✅ |
| Evaluator | View supplier empanelment status (read-only) | ✅ |
| Evaluator | Open the evaluation board for a closed tender | ✅ |
| Evaluator | Score bids against weighted criteria | ✅ |
| Evaluator | Compare bids and generate a ranking report | ✅ |
| Administrator | Create, edit and publish tenders | ✅ |
| Administrator | Upload tender documents | ✅ |
| Administrator | Review supplier empanelment | ✅ |
| Administrator | Suspend or blacklist suppliers | ✅ |
| Administrator | Close a tender manually | ✅ |
| Administrator | Award a tender to the winning bid | ✅ |
| Administrator | Publish notices, view audit trail | ✅ |
| Scheduler | Close tenders automatically at the deadline | ✅ |
| — | Validate bid eligibility (shared `«include»`) | ✅ |
| — | Authenticate request (shared `«include»`) | ✅ |

---

## Visual identity

The **"Seal & Nova"** theme: deep teal for trust and integrity, gold for the award.

| Token | Hex | Use |
|---|---|---|
| Brand 900 | `#062e2c` | Sidebar, sign-in hero |
| Brand 600 | `#0f766e` | Links, primary buttons |
| Brand 400 | `#2db3a9` | Focus rings, highlights |
| Gold 500 | `#e0a020` | Logo star, active navigation, award actions |
| Gold 400 | `#f2bf4e` | "Nova" wordmark on dark backgrounds |

The logo is a hexagonal **seal** (the sealed bid) holding a four-point **nova** star (the award).
Files: `tendernova/src/main/webapp/assets/logo.svg` (light backgrounds), `logo-light.svg` (dark backgrounds),
`logo-mark.svg` (symbol only) and `favicon.svg`. All colours are CSS variables at the top of
`assets/app.css`, so the palette can be changed in one place.

---

## Tech stack

| Concern | Choice | Notes |
|---|---|---|
| Language | Java 17 | `maven.compiler.release=17` |
| Web layer | Servlet 4.0 / JSP 2.3 / JSTL 1.2 | Tomcat 9 (`javax.servlet`) — same family as the legacy app |
| Build | Maven, WAR packaging | `tendernova/target/tendernova.war` |
| Database | MySQL 8 / MariaDB 10.4 | schema in [`tendernova/db/schema.sql`](tendernova/db/schema.sql) |
| Persistence | Plain JDBC with a small helper (`com.hit.util.Db`) | one connection per operation, prepared statements only |
| Security | PBKDF2-HMAC-SHA256 passwords, CSRF tokens, role filter, sealed bids | server-side controls in `tendernova/` |
| Scheduling | `ScheduledExecutorService` + `deadline_jobs` table | survives restarts because due jobs are persisted |
| Tests | JUnit 5 | 11 unit tests + a 55-check HTTP smoke suite |

---

## Quick start

Prerequisites: JDK 17+, Maven 3.9+, MariaDB/MySQL (XAMPP works), Tomcat 9.

### One command

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\run.ps1           # start, keep data
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\run.ps1 -Reset    # wipe and reseed
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\run.ps1 -Reset -Smoke   # + 55-check smoke suite
```

`run.ps1` finds a JDK, starts MariaDB if it is not listening, creates the `tendernova` database user,
loads the schema on first run, builds, deploys to `tools\tomcat` (or `%CATALINA_HOME%`) and waits until
`http://localhost:8080/tendernova/` answers. Use `-MysqlBin` if MySQL is not under `C:\xampp\mysql\bin`.

### Manual steps

```powershell
# 1. Database (drops and recreates the tendernova schema)
mysql -uroot < tendernova\db\schema.sql
mysql -uroot -e "CREATE USER IF NOT EXISTS 'tendernova'@'localhost' IDENTIFIED BY 'tendernova'; GRANT ALL PRIVILEGES ON tendernova.* TO 'tendernova'@'localhost'; FLUSH PRIVILEGES;"

# 2. Build and test
mvn -f tendernova/pom.xml clean package

# 3. Deploy
copy tendernova\target\tendernova.war %CATALINA_HOME%\webapps\tendernova.war
%CATALINA_HOME%\bin\startup.bat

# 4. Open http://localhost:8080/tendernova/
```

On first start the application seeds demo accounts and a realistic tender portfolio
(published, closed, under evaluation, awarded and draft tenders). Seeding is idempotent.

Connection settings live in [`tendernova/src/main/resources/db.properties`](tendernova/src/main/resources/db.properties).
Uploads default to `%TEMP%\tendernova-uploads` and can be redirected with `app.uploadDir`.

### Demo accounts

| Role | Email | Password |
|---|---|---|
| Administrator | `admin@tendernova.test` | `Admin@123` |
| Evaluator (Highways) | `evaluator1@tendernova.test` | `Eval@123` |
| Evaluator (Commercial) | `evaluator2@tendernova.test` | `Eval@123` |
| Supplier — approved | `acme@supplier.test` | `Supplier@123` |
| Supplier — approved | `zenith@supplier.test` | `Supplier@123` |
| Supplier — pending empanelment | `nova@supplier.test` | `Supplier@123` |
| Supplier — suspended | `orbit@supplier.test` | `Supplier@123` |
| Scheduler (secondary actor) | `scheduler@tendernova.test` | `Sched@123` |

---

## Repository layout

```
/
├── README.md                  ← this file
├── tendernova/                ← the TenderNova web application
│   ├── pom.xml
│   ├── db/schema.sql
│   └── src/
│       ├── main/java/com/hit/{model,dao,service,web,util,seed}
│       ├── main/resources/db.properties
│       ├── main/webapp/{WEB-INF/views,assets}
│       └── test/java/com/hit/{service,util}
├── component-library/         ← reusable "Seal & Nova" UI components and page templates
├── e2e/                       ← Playwright end-to-end browser tests
└── scripts/                   ← build, deploy, run and smoke-test helpers
```

---

## Sealed-bid design in one paragraph

A bid stores `sealed_amount`, `is_sealed` and a SHA-256 `submission_hash` over
`tenderId|supplierId|amount|timestamp`. Supplier-facing pages may show their own amount; evaluator and
administrator views render `SEALED` until the tender closes. The scheduler flips `is_sealed = 0` at the
deadline immediately after setting the tender status to CLOSED, then runs eligibility validation. Every
revision writes a `bid_revisions` row (amount, hash, author, time), so the audit trail survives edits.

---

## Status

The application builds (`mvn package`), passes its unit tests, deploys on Tomcat 9 and the full HTTP
smoke suite passes against seeded data.
