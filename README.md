# Cold Assurance QA Automation Framework

Enterprise Java automation for the **Cold Assurance** IoT cold-chain platform.

| Item | Value |
|---|---|
| QA URL | https://coldchain-qa.kadellabs.com/ |
| Language | Java 17 |
| Build | Maven |
| UI | Selenium 4 + TestNG + Page Object Model |
| API | REST Assured |
| MQTT | Eclipse Paho (isolated broker only) |
| DB | JDBC read-only |
| Reporting | HTML suite report + Allure + Log4j2 (optional email) |
| CI/CD | Azure DevOps (`azure-pipelines.yml`) |
| Auth | Cognito gateway (`idp: cognito` via `GET /auth/session`) |

**New teammate? Start here:**  
[`docs/TEAM_SETUP_GUIDE.md`](docs/TEAM_SETUP_GUIDE.md) — clone → secrets → run tests → Teams workflow reports.

**Framework deep dive:**  
[`docs/FRAMEWORK_GUIDE.md`](docs/FRAMEWORK_GUIDE.md) — project structure, how layers work, writing tests, safety rules.

**Automate + run new cases (AI prompt):**  
[`docs/PROMPT_AUTOMATE_AND_RUN_NEW_TESTS.md`](docs/PROMPT_AUTOMATE_AND_RUN_NEW_TESTS.md) — copy-paste prompt for Cursor/Agent to implement and execute new tests safely.

**Repo:** https://github.com/ravikantpathak007/cold-assurance-automation

---

## Quick start

```bash
# JDK 17 + Maven 3.9+ required

# BVT — critical build verification only (HTML report → reports/)
mvn clean test -Pbvt -Denvironment=qa -Dheadless=true

# Regression — full automated coverage (HTML report → reports/)
mvn test -Pregression -Denvironment=qa -Dheadless=true

# Failure re-run — only the latest failed cases (from project-root testng-failed.xml)
mvn test -Pfailed -Denvironment=qa -Dheadless=true
```

Equivalent suite XML overrides:

```bash
mvn test -DsuiteXmlFile=testng-bvt.xml -Dheadless=true
mvn test -DsuiteXmlFile=testng-regression.xml -Dheadless=true
mvn test -DsuiteXmlFile=testng-failed.xml -Dheadless=true
```

Other group filters: `-Dgroups=smoke|ui|api|mqtt|database|navigation`

### Failed-case re-run

1. A full **regression** (or BVT) run publishes **`testng-failed.xml`** at the project root when anything fails (always **replaces** the previous file).
2. If the suite is fully green, `testng-failed.xml` is **deleted** so a stale suite cannot be re-run.
3. Run **`mvn test -Pfailed`** to execute only that latest failed suite.
4. When the failure run finishes:
   - `testng-failed.xml` is replaced again with any **remaining** failures (or removed if all pass).
   - The **full** regression HTML report is updated in place and is what Teams/email publish
     (`reports/Cold_Assurance_Regression_Suite-report.html`) — e.g. 97 pass / 1 fail → **98 pass / 0 fail**
     for the whole suite, not a one-case “Failed suite” card.
     Baseline comes from `reports/last-regression-snapshot.json` (data-provider rows keep unique keys).

### Suite mapping

| Suite | Intent | Includes |
|---|---|---|
| **BVT** | New build not broken | Config load, landing, Sign in, `/auth/session`, anonymous profile 401, Cognito login, Triage board |
| **Regression** | Full coverage | All BVT + remaining modules, org isolation, unauth gates, MQTT/DB guards, foundation extras |
| **Failed** | Re-run latest failures | Methods listed in project-root `testng-failed.xml` only |

HTML report path: `reports/<SuiteName>-report.html`

### Report delivery

**Teams (recommended while M365 SMTP AUTH is disabled)**

1. In a Teams **group chat** (selected members) → **Workflows** → **Send webhook alerts to a chat** → copy the URL.
2. Put it in `local.secrets.properties` (gitignored):

```properties
teams.webhook.url=https://...
```

3. Keep `teams.report.enabled=true`. The card shows **summary only** (P/F/S, env) plus an **Open HTML reports** button.
4. **Clickable HTML for others** — copy reports into a shared OneDrive/SharePoint folder:

```properties
teams.report.share.folder=C:/Users/You/OneDrive - Kadel Labs/Cold Assurance Report
# Documents folder URL — file name is appended so the button opens the HTML directly
teams.report.share.url.base=https://tenant-my.sharepoint.com/personal/you/Documents/Cold%20Assurance%20Report/
```

Share that folder with the chat members. Re-run BVT; look for `Suite summary posted to Teams` and **Open HTML report**.

**Email (SMTP)** — blocked until IT enables Authenticated SMTP (or you move to Graph `sendMail`).

1. Enable + SMTP in `qa.properties` (`email.report.enabled=true`, host/from/username; password via `CA_EMAIL_SMTP_PASSWORD`).
2. Select recipients:

```properties
# Direct list (comma-separated)
email.to=alice@company.com,bob@company.com
email.cc=manager@company.com

# Or named groups (define once, select by name)
email.group.qa=alice@company.com,bob@company.com
email.group.leads=manager@company.com
email.to.groups=qa,leads
```

3. Or pick at run time:

```bash
mvn clean test -Pbvt -Dheadless=true -Demail.report.enabled=true -Demail.to=you@company.com,peer@company.com
mvn clean test -Pregression -Dheadless=true -Demail.report.enabled=true -Demail.to.groups=qa,leads
```

---

## Confirmed SPA routes (from QA bundle)

| Module | Hash route |
|---|---|
| Triage board | `#/operations` |
| Assets | `#/assets` |
| Alarms | `#/incidents` |
| Incidents & QA | `#/assurance` |
| History | `#/insights` |
| Reports | `#/insights?section=reports` |
| Maintenance | `#/reliability` |
| Map | `#/map` |
| Administration | `#/setup` |
| Org tenant preview | `#/tenant-preview` / `#/tenants` |

Landing Sign in: `button.lp-landing-signin` → modal `div.auth-modal-panel` → gateway CTA `button.auth-sign-in`.

---

## Confirmed API (live-verified)

| Method | Path | Notes |
|---|---|---|
| GET | `/auth/session` | 200; `{authenticated, authMode:requireAuth, idpConfigured, idp:cognito}` |
| GET | `/api/v1/me/profile` | 401 anonymous; auth required |
| Header | `x-request-id` | Correlation ID on responses |

Additional paths exist in the SPA bundle (`/api/v1/plants`, `/api/v1/tenants`, …) but are not smoke-tested until authenticated contracts are approved.

---

## Secrets (never commit)

Copy `local.secrets.properties.example` → `local.secrets.properties` (gitignored), or use env vars:

| Variable / key | Purpose |
|---|---|
| `auth.production_head.username` / `CA_AUTH_PRODUCTION_HEAD_USERNAME` | Production Head Cognito user |
| `auth.production_head.password` / `CA_AUTH_PRODUCTION_HEAD_PASSWORD` | Production Head password |
| `auth.org_superadmin.username` / `CA_AUTH_ORG_SUPERADMIN_USERNAME` | Organisation Superadmin Cognito user |
| `auth.org_superadmin.password` / `CA_AUTH_ORG_SUPERADMIN_PASSWORD` | Organisation Superadmin password |
| `CA_AUTH_TOKEN` | Optional bearer token for API-only auth |
| `CA_DB_PASSWORD` | DB password (JDBC URL via `db.jdbc.url`) |
| `CA_MQTT_PASSWORD` | Isolated MQTT broker only |

Interactive UI login drives Cognito hosted UI (`*.amazoncognito.com`): Username → Next → Password → callback.

---

## Architecture

```
constants/       FrameworkEnums — all shared constants as nested enums
config/          Environment + AuthSession + TestRole (+ deprecated bridges)
driver/          ThreadLocal WebDriver factory
pages/           POM (Login + operational modules + Org Admin)
api/             REST Assured client (confirmed endpoints only)
mqtt/            Paho publisher/subscriber with QA-broker refusal
database/        Read-only JDBC
listeners/       TestNG + screenshots
reporting/       HTML / Teams / Allure
```

Config layering: classpath properties → `-D` system properties → `CA_*` env vars. Sensitive keys are stripped from committed files.

### Framework enums (`FrameworkEnums`)

All shared string constants live in one place:

[`src/main/java/com/coldassurance/constants/FrameworkEnums.java`](src/main/java/com/coldassurance/constants/FrameworkEnums.java)

| Nested enum | Purpose | Example |
|---|---|---|
| `Project` | Project name, default env, config resource naming | `Project.DEFAULT_ENVIRONMENT.value()` |
| `ConfigKey` | Property / env keys | `ConfigKey.BASE_URL.key()` → `base.url` |
| `ArtifactDir` | Local dirs (`screenshots`, `logs`, `reports`) | `ArtifactDir.SCREENSHOTS.path()` |
| `AppRoute` | SPA hash routes + nav labels | `AppRoute.ASSETS.path()` / `.displayName()` / `.asHash()` |
| `ApiEndpoint` | Confirmed API paths | `ApiEndpoint.AUTH_SESSION.path()` |
| `HttpHeader` | Response headers used in asserts | `HttpHeader.REQUEST_ID.value()` |
| `TriageColumn` | Triage board column titles | `TriageColumn.NEEDS_ACK.title()` |
| `ReportType` | Reports catalog type labels | `ReportType.labels()` |

**Auth roles** remain a dedicated enum: `com.coldassurance.config.TestRole` (`PRODUCTION_HEAD`, `ORG_SUPERADMIN`).

**Usage in new code:**

```java
import com.coldassurance.constants.FrameworkEnums.AppRoute;
import com.coldassurance.constants.FrameworkEnums.ApiEndpoint;

navigateToHash(AppRoute.ASSETS.asHash());
Assert.assertEquals(page.moduleDisplayName(), AppRoute.ASSETS.displayName());
RequestBuilder.get(ApiEndpoint.AUTH_SESSION.path());
```

Do **not** invent new `AppRoute` / `ApiEndpoint` values — add them only after confirming the live QA SPA or API contract.

Deprecated bridges (`AppRoutes`, `ApiEndpoints`, `FrameworkConstants`) still compile and delegate to these enums; prefer `FrameworkEnums` for all new work.

---

## Azure DevOps

See `azure-pipelines.yml`. Required before enabling:

1. Agent pool with JDK 17, Maven, Chrome (UI)
2. Secret variable group for `CA_AUTH_TOKEN` (and optional DB/MQTT secrets)
3. Artifact publish permissions
4. Network access to `coldchain-qa.kadellabs.com`

---

## Dependencies needing developer confirmation

| Area | Status |
|---|---|
| Cognito IdP / approved test identity | **Required** for authenticated UI + `/api/v1/*` |
| Session injection contract (cookie/storage/token → SPA) | **Required** |
| MQTT isolated broker + topics + payload schema | **Required** before publish/subscribe tests |
| DB engine, JDBC URL, read-only account, table names | **Required** before DB validation tests |
| OpenAPI for remaining `/api/v1/*` bodies | Recommended |
| Azure agent pool + variable group | **Required** for CI |

---

## Implemented vs pending

| Feature | Status |
|---|---|
| Maven / TestNG / Log4j2 / Allure | Implemented |
| Config + secret isolation | Implemented |
| Selenium DriverFactory / BasePage / waits / screenshots | Implemented |
| Landing + Sign-in smoke (executed) | Implemented |
| Page objects + confirmed routes | Implemented |
| Unauthenticated nav gate smoke | Implemented |
| Authenticated module load tests | Skipped until `CA_AUTH_TOKEN` + session injection |
| REST Assured + `/auth/session` smoke (executed) | Implemented |
| MQTT foundation + safety guard | Implemented |
| JDBC read-only foundation | Implemented |
| Azure Pipelines YAML | Implemented |
| MQTT publish to shared QA | **Blocked by design** |
| DB truncate/update | **Blocked by design** |

---

## Safety rules

- Do not publish MQTT to shared QA.
- Do not mutate tenant data, policies, plants, or users without approval.
- Do not treat unauthenticated landing as authenticated success.
- Do not invent API bodies, MQTT fields, or DB tables.
