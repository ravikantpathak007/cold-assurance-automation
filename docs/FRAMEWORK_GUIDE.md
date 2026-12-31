# Cold Assurance Automation — Framework Guide for New Team Members

This guide explains **what this project is**, **how it is organised**, **how a test runs end-to-end**, and **how you add new coverage**. It is written for beginners who are new to UI automation and to this codebase.

If you only need short commands, start with the root [`README.md`](../README.md). This document is the deeper onboarding walkthrough.

**Joining the team (clone → run → Teams)?** Use:  
[`TEAM_SETUP_GUIDE.md`](TEAM_SETUP_GUIDE.md)

**Automating new cases with an AI agent?** Use the ready-made prompt:  
[`PROMPT_AUTOMATE_AND_RUN_NEW_TESTS.md`](PROMPT_AUTOMATE_AND_RUN_NEW_TESTS.md)

---

## Table of contents

1. [What is this project?](#1-what-is-this-project)
2. [Core concepts (beginner glossary)](#2-core-concepts-beginner-glossary)
3. [Prerequisites](#3-prerequisites)
4. [First-time setup](#4-first-time-setup)
5. [Project structure](#5-project-structure)
6. [How the framework works](#6-how-the-framework-works)
7. [Configuration and secrets](#7-configuration-and-secrets)
8. [Authentication (Cognito)](#8-authentication-cognito)
9. [Page Object Model (POM)](#9-page-object-model-pom)
10. [Writing and organising tests](#10-writing-and-organising-tests)
11. [Suites: BVT, Regression, Failed](#11-suites-bvt-regression-failed)
12. [How to run tests](#12-how-to-run-tests)
13. [Reports (HTML, Teams, Allure)](#13-reports-html-teams-allure)
14. [API, MQTT, and database layers](#14-api-mqtt-and-database-layers)
15. [UI element coverage](#15-ui-element-coverage)
16. [Safety rules (shared QA)](#16-safety-rules-shared-qa)
17. [Step-by-step: add a new UI test](#17-step-by-step-add-a-new-ui-test)
18. [Troubleshooting](#18-troubleshooting)
19. [Where to look next](#19-where-to-look-next)
20. [AI prompt to automate & run new tests](#20-ai-prompt-to-automate--run-new-tests)

---

## 1. What is this project?

**Cold Assurance QA Automation** is an enterprise test framework for the Cold Assurance IoT cold-chain web application (QA: `https://coldchain-qa.kadellabs.com/`).

It automates:

| Area | What we cover |
|---|---|
| **UI flows** | Landing, Cognito sign-in, Triage board, Assets, Alarms, Incidents & QA, History, Reports, Maintenance, Map, Administration, Profile, Org Superadmin platform |
| **Authentication / session** | Cognito gateway login, session hardening, logout / unauth gates, RBAC landing |
| **API smoke** | Confirmed endpoints such as `GET /auth/session`, profile auth checks |
| **MQTT safety** | Guards that refuse unsafe publish to shared QA |
| **Database safety** | Read-only JDBC foundation + guards against destructive SQL |
| **UI element inventory** | Soft-assert that required controls exist on each major page |
| **Reporting** | HTML suite report, optional Teams webhook, Allure, screenshots on failure |

**Stack:** Java 17 · Maven · TestNG · Selenium 4 · REST Assured · Eclipse Paho MQTT · JDBC · Log4j2 · Allure

---

## 2. Core concepts (beginner glossary)

| Term | Meaning in this project |
|---|---|
| **Test** | A method annotated with `@Test` that checks one behaviour (e.g. “Assets heading is visible”). |
| **Suite** | A TestNG XML file that decides *which* tests run (BVT, Regression, Failed). |
| **Group** | A label on a test (`bvt`, `regression`, `ui`, `api`, …). Suites include groups. |
| **Page Object (POM)** | A Java class that represents one screen (locators + actions). Tests call pages; they rarely use raw Selenium. |
| **WebDriver** | The browser controller (Chrome/Edge/Firefox). Created before each UI test, quit after. |
| **Headless** | Browser runs without a visible window (`-Dheadless=true`). Faster for CI; headed is better for debugging. |
| **Soft assert** | Collect several failures and report them all (used in element inventory). |
| **Hard assert** | Fail immediately on first failure (`Assert.assertTrue(...)`). |
| **Skip** | Test does not run (e.g. missing credentials) — counts as skipped, not failed. |
| **SPA / hash route** | Single-page app navigates with `#/assets`, `#/operations`, etc. |

---

## 3. Prerequisites

Install and verify:

1. **JDK 17** — `java -version`
2. **Maven 3.9+** — `mvn -version`
3. **Google Chrome** (default browser; Selenium Manager downloads the matching driver)
4. Network access to **QA**: `https://coldchain-qa.kadellabs.com/`
5. Approved **Cognito test users** (Production Head and/or Org Superadmin) from the team lead

Optional: IntelliJ IDEA / VS Code / Cursor with Java + Maven support.

---

## 4. First-time setup

### 4.1 Clone / open the repo

Open the project root (the folder that contains `pom.xml`).

### 4.2 Create local secrets (required for UI login)

```bash
# From project root — copy the example, then fill in values
copy local.secrets.properties.example local.secrets.properties
```

Edit `local.secrets.properties` (this file is **gitignored** — never commit it):

```properties
auth.production_head.username=YOUR_QA_USERNAME
auth.production_head.password=YOUR_QA_PASSWORD

auth.org_superadmin.username=
auth.org_superadmin.password=

# Optional — Teams suite summary
teams.webhook.url=
```

You can also use environment variables instead (preferred in CI):

| Secret key | Env var |
|---|---|
| `auth.production_head.username` | `CA_AUTH_PRODUCTION_HEAD_USERNAME` |
| `auth.production_head.password` | `CA_AUTH_PRODUCTION_HEAD_PASSWORD` |
| `auth.org_superadmin.username` | `CA_AUTH_ORG_SUPERADMIN_USERNAME` |
| `auth.org_superadmin.password` | `CA_AUTH_ORG_SUPERADMIN_PASSWORD` |

### 4.3 Confirm the project compiles

```bash
mvn -q -DskipTests compile test-compile
```

### 4.4 Run a small smoke check

```bash
# Visible browser (easier first run)
mvn test -Pbvt -Denvironment=qa -Dheadless=false
```

If credentials are missing, authenticated tests will **skip** rather than invent login.

---

## 5. Project structure

```
cold-assurance-automation/
├── pom.xml                          # Maven build, dependencies, profiles (-Pbvt, -Pregression, -Pfailed)
├── README.md                        # Quick start
├── azure-pipelines.yml              # Azure DevOps CI skeleton
├── local.secrets.properties.example # Template for secrets
├── local.secrets.properties         # YOUR secrets (gitignored — do not commit)
├── testng.xml                       # Default suite
├── testng-bvt.xml                   # Build Verification Test suite
├── testng-regression.xml            # Full regression suite
├── testng-failed.xml                # Auto-generated latest failures (gitignored; created after a failing run)
├── reports/                         # HTML suite reports + regression snapshot JSON
├── docs/                            # Guides, gap analysis, coverage matrices
│   ├── FRAMEWORK_GUIDE.md           # This file
│   ├── ui-element-inventory.md
│   ├── ui-exploration-gap-analysis.md
│   └── *.csv
└── src/
    ├── main/java/com/coldassurance/   # Framework code (reusable by tests)
│   ├── api/                       # REST Assured client helpers
│   ├── constants/                 # FrameworkEnums (routes, API, config keys, …)
│   ├── config/                    # Env config, TestRole, AuthSession
│   ├── database/                  # Read-only JDBC helpers
│   ├── driver/                    # WebDriver factory + ThreadLocal manager
│   ├── listeners/                 # TestNG listeners (screenshots, suite reports)
│   ├── models/                    # Shared data models
│   ├── mqtt/                      # MQTT client + safety refusal
│   ├── pages/                     # Page Objects (UI screens)
│   │   └── inventory/             # Element catalogs for coverage asserts
│   ├── reporting/                 # HTML / Teams / email / failed-suite publisher
│   └── utils/                     # Waits, logging, screenshots, etc.
    └── test/
        ├── java/com/coldassurance/tests/  # Actual @Test classes
        │   ├── base/                  # BaseUiTest + foundation / guard tests
        │   ├── smoke/                 # Landing + API session smokes
        │   ├── authentication/
        │   ├── navigation/
        │   ├── assets/ | alarms/ | excursions/ | history/ | reports/
        │   ├── maintenance/ | organisation/ | plant/ | rbac/ | tenant/
        │   ├── telemetry/             # MQTT safety
        │   └── coverage/              # Page element inventory tests
        └── resources/
            ├── config/qa.properties   # Non-secret QA settings
            ├── config/local.properties
            ├── log4j2.xml
            ├── allure.properties
            ├── schemas/               # Optional API JSON schemas
            └── testdata/              # Optional test data files
```

### Mental model

```
┌─────────────────────────────────────────────────────────────┐
│  Test classes (src/test)                                     │
│  “What should happen?” — asserts, groups, descriptions       │
└───────────────────────────┬─────────────────────────────────┘
                            │ uses
┌───────────────────────────▼─────────────────────────────────┐
│  Page Objects + API/MQTT/DB helpers (src/main)               │
│  “How do I interact with the app?”                           │
└───────────────────────────┬─────────────────────────────────┘
                            │ uses
┌───────────────────────────▼─────────────────────────────────┐
│  Driver / Config / Waits / Listeners / Reporting             │
│  Browser lifecycle, settings, screenshots, HTML + Teams      │
└─────────────────────────────────────────────────────────────┘
```

**Rule of thumb:** put reusable UI/API logic in `src/main`; put scenario assertions in `src/test`.

---

## 6. How the framework works

### 6.1 Lifecycle of one UI test

When you run a UI test that extends `BaseUiTest`:

1. **`@BeforeMethod`** (`BaseUiTest.setUpDriver`)
   - Loads `EnvironmentConfig` and `AuthSession`
   - Creates a fresh WebDriver via `DriverFactory`
   - Attaches env info for reporting
2. **Your `@Test` method runs**
   - Often calls `requireAuthenticatedSession(...)` → Cognito login via `GatewayLoginFlow`
   - Opens a page object (`new AssetsPage().open()`)
   - Asserts visible text / controls / behaviour
3. **`@AfterMethod`** (`BaseUiTest.tearDownDriver`)
   - Quits the browser
4. **Listeners**
   - On failure: screenshot (if enabled)
   - On suite finish: HTML report, `testng-failed.xml`, optional Teams/email

### 6.2 End-to-end flow (authenticated UI)

```
Test method
   → requireAuthenticatedSession(PRODUCTION_HEAD)
        → GatewayLoginFlow.signInAs(role)
             → Landing Sign in → auth modal → Cognito hosted UI
             → callback → Cold Assurance workspace shell
   → AssetsPage.open()  (hash navigate to #/assets)
   → Assert heading / toolbar / table
```

### 6.3 Key framework classes

| Class | Package | Role |
|---|---|---|
| `BaseUiTest` | `tests.base` | Parent of UI tests; driver start/stop + login helper |
| `DriverFactory` / `DriverManager` | `driver` | Create browser; store WebDriver in ThreadLocal |
| `ConfigReader` / `EnvironmentConfig` | `config` | Load properties with override layers |
| `FrameworkEnums` | `constants` | All shared constants as nested enums (`AppRoute`, `ApiEndpoint`, `ConfigKey`, …) |
| `AuthSession` / `TestRole` | `config` | Credentials and roles (Production Head, Org Superadmin) |
| `BasePage` | `pages` | Shared waits, clicks, hash navigation |
| `GatewayLoginFlow` | `pages` | Full Cognito login from landing |
| `SuiteReportListener` | `listeners` | HTML report + failed XML + Teams/email |
| `FailedSuitePublisher` | `reporting` | Writes/replaces/deletes root `testng-failed.xml` |
| `RegressionReportStore` | `reporting` | Snapshot merge so `-Pfailed` updates the **full** regression report |

---

## 7. Configuration and secrets

### 7.1 Override order (highest wins for most keys)

1. **Classpath** `src/test/resources/config/qa.properties` (and `local.properties`)
2. **JVM system properties** — e.g. `-Dheadless=true -Denvironment=qa`
3. **Environment variables** — `CA_*` mapped from property keys
4. **`local.secrets.properties`** — sensitive values + auth usernames

Sensitive keys (passwords, tokens, webhook URLs) are **not** read from committed property files.

### 7.2 Important non-secret settings (`qa.properties`)

| Key | Purpose |
|---|---|
| `base.url` | Application under test |
| `api.base.uri` | API host (same origin on QA) |
| `browser` | `chrome` (default), `edge`, `firefox` |
| `headless` | Default false; override with `-Dheadless=true` |
| `explicit.wait` | Explicit wait seconds |
| `teams.report.enabled` | Post suite summary to Teams |
| `email.report.enabled` | Email HTML report (SMTP may be blocked by tenant policy) |

### 7.3 Prefer not to use `mvn clean` on OneDrive

This repo often lives under OneDrive. Prefer:

```bash
mvn test -Pregression -Dheadless=true
```

over frequent `mvn clean test`, which can hit file-lock issues on synced folders.

---

## 8. Authentication (Cognito)

Cold Assurance QA uses **Amazon Cognito** (`idp: cognito` via `GET /auth/session`).

### Roles used in automation

| `TestRole` | Typical landing | When to use |
|---|---|---|
| `PRODUCTION_HEAD` | Tenant workspace (Triage board, Assets, …) | Most module UI tests |
| `ORG_SUPERADMIN` | Platform / organisation home | Org tenant / platform tests |

### How tests request login

```java
requireAuthenticatedSession();                           // default: Production Head
requireAuthenticatedSession(TestRole.ORG_SUPERADMIN);    // org platform
```

If credentials are missing, the test throws `SkipException` with a clear reason.

### Do not

- Hard-code passwords in test or page classes
- Commit `local.secrets.properties`
- Invent a fake “session injection” shortcut unless product engineering provides an approved contract

---

## 9. Page Object Model (POM)

### Why POM?

Keeps locators and clicks in one place. When the UI changes, you update the page class — not every test.

### Pattern used here

```java
// Page (src/main/.../pages/AssetsPage.java)
public class AssetsPage extends BasePage {
    public AssetsPage open() {
        navigateToHash(AppRoute.ASSETS.asHash());  // #/assets
        return this;
    }

    public boolean isHeadingVisible() { /* locator + wait */ }
}

// Test (src/test/.../tests/assets/AssetsModuleTest.java)
public class AssetsModuleTest extends BaseUiTest {
    @Test(groups = {"regression", "ui", "assets"},
          description = "Verify the assets explorer heading and inventory lede are displayed")
    public void assetsExplorerHeadingAndLedeAreDisplayed() {
        requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
        AssetsPage page = new AssetsPage().open();
        Assert.assertTrue(page.isLoaded(), "Assets page should load");
        Assert.assertTrue(page.isHeadingVisible(), "Assets heading should be visible");
    }
}
```

### Shared base helpers (`BasePage`)

- `openBaseUrl()` — open QA landing
- `navigateToHash(...)` — SPA hash navigation (`#/operations`, `#/assets`, …)
- `waitForApplicationShell()` — wait for “Checking signed-in session” splash to clear
- `click` / `jsClick` / `type` / waits — consistent interaction helpers

### Confirmed routes (`FrameworkEnums.AppRoute`)

Only routes verified from the live SPA belong in `FrameworkEnums.AppRoute`. Examples:

| Enum constant | Hash path | Module |
|---|---|---|
| `TRIAGE_BOARD` | `/operations` | Triage board |
| `ASSETS` | `/assets` | Assets |
| `ALARMS` | `/incidents` | Alarms |
| `INCIDENTS_AND_QA` | `/assurance` | Incidents & QA |
| `HISTORY` | `/insights` | History |
| `REPORTS` | `/insights?section=reports` | Reports |
| `MAINTENANCE` | `/reliability` | Maintenance |
| `MAP` | `/map` | Map |
| `ADMINISTRATION` | `/setup` | Administration |
| `PROFILE` | `/profile` | My profile |
| `PLATFORM_*` | `/platform/...` | Org Superadmin |

Use `AppRoute.ASSETS.path()`, `.displayName()`, and `.asHash()`.  
Do **not** invent new routes. Re-inspect the live app, then add a value to `FrameworkEnums.AppRoute`.

All other shared constants (API paths, config keys, triage columns, report types) also live in [`FrameworkEnums`](../src/main/java/com/coldassurance/constants/FrameworkEnums.java).

### Workspace chrome

`WorkspaceChrome` models shared shell UI (global search, account menu, nav, banners) used across modules.

---

## 10. Writing and organising tests

### Conventions (follow existing style)

1. **Extend** `BaseUiTest` for UI tests.
2. **camelCase** method names that describe behaviour:  
   `assetsExplorerHeadingAndLedeAreDisplayed`
3. **`@Test(description = "Verify …")`** — human-readable intent for reports.
4. **Groups** — always include suite tags, e.g.  
   `groups = {"regression", "ui", "assets"}`  
   Add `"bvt"` only for critical build-verification cases.
5. Prefer **Allure** annotations (`@Epic`, `@Feature`, `@Story`) where sibling tests already use them.
6. Assert with clear failure messages:  
   `Assert.assertTrue(condition, "Assets heading should be visible");`

### Test packages (where to put new files)

| Package under `tests.` | Responsibility |
|---|---|
| `smoke` | Landing / API session critical checks |
| `authentication` | Login, session, profile, chrome filters |
| `navigation` | Cross-module nav, map, triage |
| `assets` / `alarms` / `excursions` / … | Module feature tests |
| `organisation` / `plant` / `rbac` / `tenant` | Org / admin / role landing |
| `coverage` | Element inventory asserts |
| `telemetry` | MQTT safety guards |
| `base` | Framework foundation + report merge / DB guards |

---

## 11. Suites: BVT, Regression, Failed

| Suite | Maven profile | XML | Intent |
|---|---|---|---|
| **BVT** | `-Pbvt` | `testng-bvt.xml` | Fast “is the build broken?” — tests tagged `bvt` |
| **Regression** | `-Pregression` | `testng-regression.xml` | Full automated coverage — tests tagged `regression` |
| **Failed** | `-Pfailed` | `testng-failed.xml` | Re-run only the latest failures |

Both BVT and Regression scan the same test packages; **groups** decide what executes.

### Failed-case re-run behaviour

1. After a suite with failures, the framework writes **`testng-failed.xml`** at the project root (replaces any previous file).
2. If the suite is fully green, `testng-failed.xml` is **deleted**.
3. `mvn test -Pfailed` runs only those methods (enforcer fails if the XML is missing).
4. On finish, results are **merged** into the full regression HTML report  
   (`reports/Cold_Assurance_Regression_Suite-report.html`) using  
   `reports/last-regression-snapshot.json`.  
   Teams/email publish the **full suite totals**, not a one-case “Failed suite” card.

---

## 12. How to run tests

### Common commands

```bash
# BVT — critical checks
mvn test -Pbvt -Denvironment=qa -Dheadless=true

# Full regression (preferred day-to-day full run)
mvn test -Pregression -Denvironment=qa -Dheadless=true

# Headed (watch the browser) — good for debugging
mvn test -Pregression -Denvironment=qa -Dheadless=false

# Re-run latest failures only
mvn test -Pfailed -Denvironment=qa -Dheadless=true

# Filter by TestNG group
mvn test -Pregression -Dgroups=assets -Dheadless=true
mvn test -Pui -Denvironment=qa -Dheadless=true
```

### Equivalent without profiles

```bash
mvn test -DsuiteXmlFile=testng-bvt.xml -Dheadless=true
mvn test -DsuiteXmlFile=testng-regression.xml -Dheadless=true
mvn test -DsuiteXmlFile=testng-failed.xml -Dheadless=true
```

### Run a single test class (IDE or Maven)

In IntelliJ/Cursor: open the class → green arrow on the method/class.

Maven example:

```bash
mvn test -DsuiteXmlFile=testng-regression.xml -Dgroups=assets -Dheadless=false
```

---

## 13. Reports (HTML, Teams, Allure)

### HTML suite report

After each suite:

- Path pattern: `reports/<Suite_Name>-report.html`
- Regression: `reports/Cold_Assurance_Regression_Suite-report.html`

Open the HTML file in a browser for pass / fail / skip details.

### Teams webhook (optional)

1. Create a Teams Workflow webhook URL.
2. Put it in `local.secrets.properties` as `teams.webhook.url=...`
3. Keep `teams.report.enabled=true` in `qa.properties`.
4. Optionally configure OneDrive/SharePoint share folder + URL base so the card’s **Open HTML report** button works for teammates (see root README).

### Email

Configured in `qa.properties`. May be blocked until M365 Authenticated SMTP is enabled. Prefer Teams while email is unavailable.

### Allure

Results go under `target/allure-results`. Generate/view with Allure CLI or the Allure Maven plugin when needed:

```bash
mvn allure:serve
```

### Screenshots

On failure (when `screenshot.on.failure=true`), listeners capture evidence for debugging.

---

## 14. API, MQTT, and database layers

### API (`com.coldassurance.api`)

- REST Assured wrappers for **confirmed** endpoints only.
- Smoke examples live under `tests.smoke` (e.g. `/auth/session`, anonymous profile 401).
- Do not invent request/response bodies. Prefer OpenAPI / live-verified contracts.

### MQTT (`com.coldassurance.mqtt`)

- Publisher/subscriber foundation exists.
- **Safety rule:** do not publish to the shared QA broker.
- `MqttSafetyGuardTest` asserts refusal / guard behaviour.
- Isolated broker URL + credentials are required before real pub/sub tests.

### Database (`com.coldassurance.database`)

- JDBC helpers are **read-only** by design.
- Do not truncate, update, or delete shared QA data.
- `DatabaseReadOnlyGuardTest` encodes that safety expectation.
- Fill `db.jdbc.url` / credentials only after development confirms engine and a read-only account.

---

## 15. UI element coverage

**Purpose:** prove that expected controls exist on each major page (not just that one happy path works).

| Piece | Location |
|---|---|
| Specs | `pages.inventory.UiElementSpec` |
| Soft-assert helper | `pages.inventory.ElementCoverage` |
| Per-page catalogs | `pages.inventory.PageElementCatalogs` |
| Tests | `tests.coverage.PageElementCoverageTest` |
| Human inventory notes | [`docs/ui-element-inventory.md`](ui-element-inventory.md) |

- **Required** elements must be visible (soft-assert collects all misses).
- **Optional** elements log when absent (empty-state / data dependent).
- Save / Create / mutate buttons may be checked for **visibility** but must **not** be clicked on shared QA.

---

## 16. Safety rules (shared QA)

These are non-negotiable for team members:

1. **No destructive MQTT publish** to shared QA.
2. **No unapproved mutations** — do not save policies, create/edit employees, plants, tenants, or acknowledge production alarms unless explicitly approved for a dedicated test tenant.
3. **Do not invent** API payloads, MQTT schemas, DB tables, or SPA routes.
4. **Do not commit secrets** (`local.secrets.properties`, tokens, webhook URLs with secrets).
5. Prefer **read-only / UI visibility** assertions on shared environments.
6. Unauthenticated landing ≠ authenticated success.

If a scenario requires a write, document it and get approval first.

---

## 17. Step-by-step: add a new UI test

### Example goal

“Verify the Maintenance page heading is visible for Production Head.”

### Step 1 — Confirm the route and UI

- Use `AppRoute.MAINTENANCE` (`#/reliability`) if already confirmed.
- Inspect the live QA app; note stable locators (text, `aria-label`, CSS).

### Step 2 — Extend or create the page object

In `src/main/java/com/coldassurance/pages/MaintenancePage.java`:

- Add a locator and a method such as `isHeadingVisible()`.
- Reuse `navigateToHash`, waits, and `jsClick` from `BasePage` when needed.

### Step 3 — Add the test

In `src/test/java/com/coldassurance/tests/maintenance/` (new or existing class):

```java
@Test(groups = {"regression", "ui", "maintenance"},
      description = "Verify the maintenance page heading is displayed")
public void maintenanceHeadingIsDisplayed() {
    requireAuthenticatedSession(TestRole.PRODUCTION_HEAD);
    MaintenancePage page = new MaintenancePage().open();
    Assert.assertTrue(page.isLoaded(), "Maintenance page should load");
    Assert.assertTrue(page.isHeadingVisible(), "Maintenance heading should be visible");
}
```

### Step 4 — Run only your area

```bash
mvn test -Pregression -Dgroups=maintenance -Dheadless=false
```

### Step 5 — If it fails once, use failure re-run

```bash
mvn test -Pfailed -Dheadless=true
```

### Step 6 — Update inventory (optional but recommended)

If you introduced new required controls, add them to `PageElementCatalogs` and keep [`ui-element-inventory.md`](ui-element-inventory.md) in sync.

---

## 18. Troubleshooting

| Symptom | Likely cause | What to try |
|---|---|---|
| Tests **skipped** with auth message | Missing secrets | Fill `local.secrets.properties` or set `CA_AUTH_*` env vars |
| Cognito / login timeout | Slow network, wrong password, Cognito down | Run headed (`-Dheadless=false`), verify credentials manually in browser |
| Element not found / stale | SPA timing, overlay intercept | Prefer page waits / `jsClick`; re-check locator on live QA |
| `-Pfailed` enforcer error | No `testng-failed.xml` | Run a full suite that fails first, or all tests already passed (file deleted) |
| Teams shows empty / odd PASSED | Driver/JVM crash mid-suite | Check logs; framework avoids posting PASSED on 0-result suites |
| Chrome crash / invalid session | Browser/driver instability | Re-run failed suite; avoid overlapping Chrome updates mid-run |
| OneDrive file locks | Sync + `clean` | Avoid `mvn clean`; close locked report files; retry |
| Report totals look “small” after `-Pfailed` | Looking at wrong HTML | Open `Cold_Assurance_Regression_Suite-report.html` (merged full suite) |

### Useful log locations

- Console / Surefire: `target/surefire-reports/`
- HTML reports: `reports/`
- Allure raw results: `target/allure-results/`

---

## 19. Where to look next

| Doc / file | When to use it |
|---|---|
| [`README.md`](../README.md) | Quick commands, secrets table, Teams/email setup |
| [`TEAM_SETUP_GUIDE.md`](TEAM_SETUP_GUIDE.md) | Clone → setup → run → Teams report (for teammates) |
| [`PROMPT_AUTOMATE_AND_RUN_NEW_TESTS.md`](PROMPT_AUTOMATE_AND_RUN_NEW_TESTS.md) | Copy-paste AI prompt to add + execute new cases |
| [`docs/ui-element-inventory.md`](ui-element-inventory.md) | Required/optional controls per page |
| [`docs/ui-exploration-gap-analysis.md`](ui-exploration-gap-analysis.md) | Known gaps / what is still missing |
| `docs/*coverage*.csv` / gap CSVs | Coverage matrices for planning new cases |
| `testng-regression.xml` / `testng-bvt.xml` | Exact packages and groups included |
| `FrameworkEnums.java` | Nested enums for routes, API, config keys, triage columns, report types |
| `BaseUiTest`, `BasePage`, `GatewayLoginFlow` | Patterns to copy for new work |
| `azure-pipelines.yml` | CI wiring (needs agent pool + secret variable group) |

---

## 20. AI prompt to automate & run new tests

Use [`PROMPT_AUTOMATE_AND_RUN_NEW_TESTS.md`](PROMPT_AUTOMATE_AND_RUN_NEW_TESTS.md) when asking Cursor (or another agent) to implement missing scenarios.

1. Open that file and copy the **Copy-paste prompt** block.  
2. Replace the **NEW TEST CASES** section with your scenarios (or point at gap IDs).  
3. Paste into Agent mode and let it implement, compile, run, and report results.  

A shorter variant is also in that file for quick gap-driven work.

---

## Quick checklist for new joiners

- [ ] JDK 17 + Maven + Chrome installed  
- [ ] Repo opens; `pom.xml` visible  
- [ ] `local.secrets.properties` created from the example (not committed)  
- [ ] Ran `mvn test -Pbvt -Dheadless=false` successfully (or understood skips)  
- [ ] Opened an HTML report under `reports/`  
- [ ] Read safety rules before writing any “click Save / Create” test  
- [ ] Added first small test by copying an existing module test + page method  

Welcome to the framework — start small, reuse page objects, keep shared QA safe, and prefer clear `Verify …` descriptions on every test.
