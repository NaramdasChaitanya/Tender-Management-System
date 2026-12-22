<p align="center"><img src="docs/diagrams/logo.svg" alt="TenderNova" width="300"></p>

# TenderNova Procurement Portal — Bidding and Award

A complete, working procurement portal for public tenders: suppliers register and bid, administrators
publish tenders and award contracts, evaluators score and compare bids, and a scheduled service closes
tenders the moment their deadline passes. Bids stay **sealed** until the tender closes, and every
privileged action lands in an audit trail.

This project extends the original Java Servlet/JSP **Tender Management System** submission (kept intact
at the repository root as the baseline) into a layered, test-covered application in
[`tendernova/`](tendernova). The analysis of the legacy code and the gaps it left is documented in
[docs/legacy-analysis.md](docs/legacy-analysis.md).

> **Course project** — UEL Tender Management System · submission **20 December 2026**.
>
> | Member | Student ID | Role |
> |---|---|---|
> | Chaitanya Naramdas | 4100992 | Group Leader & Product Owner |
> | Akhiranandh Reddy Peddi | 4098703 | Scrum Master |
> | Vishnuvardhan Thigulla | 4092939 | Metrics & Code Reviewer |
>
> Who did what, the challenges each member faced and the commit log: [CONTRIBUTION_LOG.md](CONTRIBUTION_LOG.md).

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

Full traceability from use case to code and tests: [docs/traceability.md](docs/traceability.md).

---

## Screenshots and diagrams

| Use case diagram | Class diagram |
|---|---|
| ![Use cases](docs/diagrams/use-case.png) | ![Classes](docs/diagrams/class-diagram.png) |

| ER diagram | Layered architecture |
|---|---|
| ![ER](docs/diagrams/er-diagram.png) | ![Architecture](docs/diagrams/architecture.png) |

Sequence diagrams: [submit a sealed bid](docs/diagrams/sequence-submit-bid.png) ·
[close at deadline](docs/diagrams/sequence-close-deadline.png) ·
[evaluate and award](docs/diagrams/sequence-evaluate-award.png).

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

| Sign in | Administrator dashboard |
|---|---|
| ![Sign in](docs/screenshots/login.png) | ![Admin](docs/screenshots/admin-dashboard.png) |
| **Supplier dashboard** | **Evaluator comparison** |
| ![Supplier](docs/screenshots/supplier-dashboard.png) | ![Evaluator](docs/screenshots/evaluator-compare.png) |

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
| Security | PBKDF2-HMAC-SHA256 passwords, CSRF tokens, role filter, sealed bids | see [docs/security.md](docs/security.md) |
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

Connection settings live in [`tendernova/src/main/resources/db.properties`](tendernova/src/main/resources/db.properties); the database password goes in `db.local.properties`, which Git ignores.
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
├── tendernova/                ← the new application
│   ├── pom.xml
│   ├── db/schema.sql
│   └── src/
│       ├── main/java/com/hit/{model,dao,service,web,util,seed}
│       ├── main/resources/db.properties
│       ├── main/webapp/{WEB-INF/views,assets}
│       └── test/java/com/hit/{service,util}
├── docs/                      ← documentation pack + PlantUML sources and rendered PNGs
├── scripts/                   ← build, deploy and smoke-test helpers
└── legacy baseline files      ← original Servlet/JSP submission, preserved unchanged
```

The original submission is preserved at the repository root so the evolution is reviewable.
No legacy file was deleted or rewritten in place.

---

## Sealed-bid design in one paragraph

A bid stores `sealed_amount`, `is_sealed` and a SHA-256 `submission_hash` over
`tenderId|supplierId|amount|timestamp`. Supplier-facing pages may show their own amount; evaluator and
administrator views render `SEALED` until the tender closes. The scheduler flips `is_sealed = 0` at the
deadline immediately after setting the tender status to CLOSED, then runs eligibility validation. Every
revision writes a `bid_revisions` row (amount, hash, author, time), so the audit trail survives edits.
See [docs/architecture.md](docs/architecture.md#sealed-bids).

---

## Documentation pack

| Document | Contents |
|---|---|
| [docs/README.md](docs/README.md) | Index and reading order |
| [docs/legacy-analysis.md](docs/legacy-analysis.md) | What the original app did, its defects, gap analysis |
| [docs/requirements.md](docs/requirements.md) | Actors, functional and non-functional requirements |
| [docs/use-cases.md](docs/use-cases.md) | Fully dressed use-case descriptions |
| [docs/traceability.md](docs/traceability.md) | Use case → controller → service → table → test |
| [docs/domain-model.md](docs/domain-model.md) | Class responsibilities and invariants |
| [docs/architecture.md](docs/architecture.md) | Layers, request lifecycle, sealed bids, scheduler |
| [docs/security.md](docs/security.md) | Threat model and controls |
| [docs/testing.md](docs/testing.md) | Unit tests, smoke suite, results |
| [docs/deployment.md](docs/deployment.md) | Local install, configuration, troubleshooting |
| [docs/team-workflow.md](docs/team-workflow.md) | Roles, branches, commit conventions |

---

## Status

The application builds (`mvn package`), passes its unit tests, deploys on Tomcat 9 and the full HTTP
smoke suite passes against seeded data. See [docs/testing.md](docs/testing.md) for the latest run.
