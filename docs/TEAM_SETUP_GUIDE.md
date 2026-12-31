# Cold Assurance Automation — Team Setup Guide

From **clone → first test run → Teams report**.  
Use this when joining the project for the first time.

| Item | Value |
|---|---|
| **GitHub repo** | https://github.com/ravikantpathak007/cold-assurance-automation |
| **Default branch** | `main` |
| **QA app** | https://coldchain-qa.kadellabs.com/ |
| **Deeper docs** | [`FRAMEWORK_GUIDE.md`](FRAMEWORK_GUIDE.md) |

---

## 1. Prerequisites

Install and verify on your machine:

| Tool | Check |
|---|---|
| **Git** | `git --version` |
| **JDK 17** | `java -version` → 17.x |
| **Maven 3.9+** | `mvn -version` |
| **Google Chrome** | Latest stable (Selenium Manager downloads the driver) |
| Network | Access to QA (`coldchain-qa.kadellabs.com`) and Cognito login |

Optional: IntelliJ IDEA / VS Code / Cursor with Java support.

---

## 2. Clone the repository

```bash
git clone https://github.com/ravikantpathak007/cold-assurance-automation.git
cd cold-assurance-automation
git checkout main
git pull
```

HTTPS (above) is fine. If your org uses SSH:

```bash
git clone git@github.com:ravikantpathak007/cold-assurance-automation.git
```

Ask the repo owner for **read access** if clone returns 404 / permission denied.

---

## 3. Create your local secrets file

Secrets are **not** in Git. Each teammate creates their own file.

```bash
# Windows (PowerShell / CMD) — from project root
copy local.secrets.properties.example local.secrets.properties

# macOS / Linux
cp local.secrets.properties.example local.secrets.properties
```

Edit `local.secrets.properties` and fill values (ask the lead for approved QA Cognito users):

```properties
# Required for authenticated UI tests
auth.production_head.username=YOUR_QA_USERNAME
auth.production_head.password=YOUR_QA_PASSWORD

auth.org_superadmin.username=YOUR_ORG_ADMIN_USERNAME
auth.org_superadmin.password=YOUR_ORG_ADMIN_PASSWORD

# Required to POST suite summaries into the team Teams chat
teams.webhook.url=PASTE_TEAM_WEBHOOK_URL_HERE

# Optional — clickable HTML for teammates (see section 6)
# Override only if you use a different share folder than qa.properties
# teams.report.share.folder=C:/Users/YOU/OneDrive - Kadel Labs/Cold Assurance Report
# teams.report.share.url.base=https://.../Documents/Cold%20Assurance%20Report/
```

**Never commit** `local.secrets.properties`. It is gitignored.

You can also use environment variables instead of the file:

| Purpose | Env var |
|---|---|
| Production Head user | `CA_AUTH_PRODUCTION_HEAD_USERNAME` |
| Production Head password | `CA_AUTH_PRODUCTION_HEAD_PASSWORD` |
| Org Superadmin user | `CA_AUTH_ORG_SUPERADMIN_USERNAME` |
| Org Superadmin password | `CA_AUTH_ORG_SUPERADMIN_PASSWORD` |
| Teams webhook | `CA_TEAMS_WEBHOOK_URL` |

---

## 4. Open the project and compile

```bash
# From project root
mvn -q -DskipTests compile test-compile
```

Prefer **not** running `mvn clean` repeatedly if the folder is under OneDrive (file locks).

---

## 5. Run tests

### 5.1 First run (recommended) — BVT, headed

Watch the browser once so Cognito login is easy to verify:

```bash
mvn test -Pbvt -Denvironment=qa -Dheadless=false
```

### 5.2 Full regression (headless)

```bash
mvn test -Pregression -Denvironment=qa -Dheadless=true
```

### 5.3 Re-run only latest failures

After a run that had failures, project-root `testng-failed.xml` is created:

```bash
mvn test -Pfailed -Denvironment=qa -Dheadless=true
```

If that file is missing, either the last suite was fully green or you have not run a failing suite yet.

### Suite cheat sheet

| Goal | Command |
|---|---|
| Build verification | `mvn test -Pbvt -Denvironment=qa -Dheadless=true` |
| Full coverage | `mvn test -Pregression -Denvironment=qa -Dheadless=true` |
| Failure re-run | `mvn test -Pfailed -Denvironment=qa -Dheadless=true` |
| One module group | `mvn test -Pregression -Dgroups=assets -Dheadless=false` |

---

## 6. Where to find reports

### Local HTML (always)

After a suite finishes:

| Suite | Typical file |
|---|---|
| BVT | `reports/Cold_Assurance_BVT_Suite-report.html` |
| Regression | `reports/Cold_Assurance_Regression_Suite-report.html` |

Open the HTML in Chrome/Edge.  
Failure re-runs update the **full** regression HTML (not a one-case card).

### Microsoft Teams (workflow card)

`qa.properties` already has `teams.report.enabled=true`. When your run finishes:

1. The framework copies the HTML into the configured **share folder** (OneDrive/SharePoint sync path).
2. It posts a **summary Adaptive Card** to the Teams chat via `teams.webhook.url`.
3. The card shows pass / fail / skip and an **Open HTML report** button (when share URL is configured).

#### What you need from the team lead

1. **Access to the Teams group chat** that receives automation cards.  
2. The **webhook URL** for that chat’s Workflow (paste into your `local.secrets.properties` as `teams.webhook.url`).  
3. **Access to the shared OneDrive/SharePoint folder** used for HTML reports (so the Open button works for everyone).

Default share settings live in `src/test/resources/config/qa.properties`:

- `teams.report.share.folder` — local synced path where HTML is copied  
- `teams.report.share.url.base` — SharePoint/OneDrive Documents folder URL (file name is appended)

If you run tests on your machine and want clickable links for the team:

- Prefer using the **same shared folder** the team already syncs (ask lead for path + SharePoint URL), **or**
- Override both keys in your `local.secrets.properties` to your own synced share, and share that folder with the chat members.

#### Verify Teams delivery

1. Ensure `teams.webhook.url` is set.  
2. Run a short suite:  
   `mvn test -Pbvt -Denvironment=qa -Dheadless=true`  
3. In the console / log, look for:  
   `Suite summary posted to Teams`  
4. Open the Teams chat → card with P/F/S → **Open HTML report**.

If the card is missing: check webhook URL, network, and that the suite recorded results (total ≠ 0).  
If the card appears but the link fails: check share folder sync + `teams.report.share.url.base` and folder permissions.

---

## 7. Safety rules (shared QA)

Before writing or running exploratory scripts:

- Do **not** save policies, create/edit employees, plants, or tenants without approval.  
- Do **not** publish MQTT to the shared QA broker.  
- Do **not** commit secrets, `.env`, or webhook URLs.  
- Prefer read-only / visibility assertions.

Full rules: [`FRAMEWORK_GUIDE.md`](FRAMEWORK_GUIDE.md) §16.

---

## 8. Day-2: pull latest and continue

```bash
cd cold-assurance-automation
git pull origin main
mvn test -Pregression -Denvironment=qa -Dheadless=true
```

Framework deep dive: [`FRAMEWORK_GUIDE.md`](FRAMEWORK_GUIDE.md)  
Shared constants (enums): `src/main/java/com/coldassurance/constants/FrameworkEnums.java` — see also README § Framework enums  
AI prompt to add + run new cases: [`PROMPT_AUTOMATE_AND_RUN_NEW_TESTS.md`](PROMPT_AUTOMATE_AND_RUN_NEW_TESTS.md)

---

## 9. Troubleshooting

| Problem | What to do |
|---|---|
| Clone / 404 | Request GitHub repo access from the owner |
| Tests **skipped** (auth) | Fill Cognito users in `local.secrets.properties` |
| Cognito login fails | Run headed (`-Dheadless=false`); verify password manually on QA |
| No Teams card | Set `teams.webhook.url`; confirm `teams.report.enabled=true` |
| Card OK, HTML link broken | Sync/share folder + correct `teams.report.share.url.base`; get folder access |
| `-Pfailed` blocked | No `testng-failed.xml` — run a full suite with failures first |
| OneDrive / file lock | Avoid `mvn clean`; close open report files; retry |

---

## 10. Quick checklist

- [ ] JDK 17, Maven, Git, Chrome installed  
- [ ] Cloned https://github.com/ravikantpathak007/cold-assurance-automation  
- [ ] Created `local.secrets.properties` with Cognito users  
- [ ] Added `teams.webhook.url` from the team Workflow  
- [ ] Joined the Teams chat + have access to the shared report folder  
- [ ] Ran `mvn test -Pbvt -Denvironment=qa -Dheadless=false`  
- [ ] Opened local HTML under `reports/`  
- [ ] Confirmed a suite summary card appeared in Teams  

Welcome aboard.
