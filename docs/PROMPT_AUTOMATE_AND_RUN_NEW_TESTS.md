# Prompt: Automate and execute new test cases

Copy the block below into Cursor (Agent mode) or another coding agent.  
Replace the **NEW TEST CASES** section with the scenarios you want automated.

Also read before running: [`FRAMEWORK_GUIDE.md`](FRAMEWORK_GUIDE.md), [`README.md`](../README.md), and [`ui-exploration-gap-analysis.md`](ui-exploration-gap-analysis.md).

---

## Copy-paste prompt

```text
You are working in the Cold Assurance QA Automation repo (Java 17, Maven, TestNG, Selenium 4, Page Object Model).

Goal: automate the NEW TEST CASES listed below, then compile and EXECUTE them against QA.

## Context — read first
- Framework guide: docs/FRAMEWORK_GUIDE.md
- Quick start / suites: README.md
- Confirmed SPA routes / shared constants: com.coldassurance.constants.FrameworkEnums (AppRoute, ApiEndpoint, … — do not invent routes)
- UI base: com.coldassurance.tests.base.BaseUiTest + com.coldassurance.pages.BasePage
- Login: requireAuthenticatedSession(TestRole) → GatewayLoginFlow (Cognito only)
- Element inventory: pages.inventory.PageElementCatalogs + tests.coverage.PageElementCoverageTest
- Gaps / missing cases: docs/ui-exploration-gap-analysis.md and docs/*.csv
- Secrets: local.secrets.properties (gitignored) — never commit, never print passwords

## NEW TEST CASES
(Replace this section with your scenarios. Be specific: module, role, steps, expected result.)

1) [Module] — [What to verify]
   Role: Production Head | Org Superadmin
   Steps: …
   Expected: …
   Safety: read-only / visibility only unless explicitly approved for mutation

2) …

## Hard rules
1. Shared-QA safety: do NOT click Save/Create/Update for policies, employees, plants, tenants; do NOT ack production alarms; do NOT publish MQTT to shared QA; do NOT run destructive DB SQL.
2. Cognito interactive login only — no invented session injection, cookies, or fake tokens.
3. Reuse existing Page Objects; extend them with helpers. Add a new page class only if the screen does not exist yet.
4. Do not invent API bodies, MQTT fields, DB tables, or hash routes. If unknown, inspect live QA or mark blocked/skipped with a clear reason.
5. Prefer no `mvn clean` (OneDrive locks). Use `mvn test …`.
6. Match project style:
   - camelCase method names
   - @Test(description = "Verify …")
   - groups including "regression" and "ui" (add "bvt" only if truly build-critical; add module group e.g. "assets")
   - Clear Assert messages
   - Allure @Epic/@Feature/@Story when sibling tests use them
7. Update PageElementCatalogs + docs/ui-element-inventory.md if you add required visible controls.
8. Do not commit secrets or rewrite unrelated files.

## Implementation steps (do in order)
1. Map each case to an existing package under src/test/java/com/coldassurance/tests/… and the matching page under src/main/java/com/coldassurance/pages/.
2. Add/extend page methods (locators + waits via BasePage; use jsClick when overlays intercept).
3. Add @Test methods extending BaseUiTest; call requireAuthenticatedSession with the correct TestRole.
4. Compile: mvn -q -DskipTests test-compile
5. Execute ONLY the new/related coverage first, headed if debugging:
   mvn test -Pregression -Denvironment=qa -Dheadless=false -Dgroups=<module-or-custom-group>
   Or run the specific test class if using IDE/Surefire class filter.
6. If anything fails, fix flaky locators/waits once, then re-run:
   mvn test -Pfailed -Denvironment=qa -Dheadless=true
   (requires project-root testng-failed.xml from the prior failing run)
7. Confirm HTML report under reports/ (failure re-run must update the full Cold_Assurance_Regression_Suite-report.html, not a 1-case card).
8. Summarize for me: files changed, tests added (name + description), command(s) run, pass/fail/skip counts, and any cases left blocked with why.

## Done criteria
- New tests compile and run against QA
- No safety-rule violations
- Descriptions start with "Verify …"
- Report path and results shared in the final reply
```

---

## Short variant (when cases are already listed elsewhere)

```text
Using docs/FRAMEWORK_GUIDE.md and existing POM/BaseUiTest patterns in this Cold Assurance repo:
automate the missing cases from docs/ui-exploration-gap-analysis.md (or the list I paste next),
keep shared-QA read-only (no policy/employee/tenant/plant saves, no MQTT publish to shared QA),
Cognito login only, camelCase + @Test(description="Verify …"), groups regression+ui(+module),
then mvn test-compile and execute the new tests with -Pregression -Dgroups=<module> -Dheadless=true.
If failures occur, fix once and mvn test -Pfailed. Report files changed, results, and blocked items.
```

---

## Tips for the person filling the prompt

| Tip | Example |
|---|---|
| Name the module + route | Assets (`#/assets`), Administration (`#/setup`) |
| Name the role | Production Head vs Org Superadmin |
| State expected UI | “Heading visible”, “empty state or table”, “filter chip appears” |
| Mark mutations explicitly | “BLOCKED — needs approved write tenant” |
| Point at gap IDs if you have them | GAP-012 from `docs/ui-exploration-gap-analysis.md` |

### Example filled “NEW TEST CASES” block

```text
1) History — Verify applying a date-range control refreshes the insights list or empty state
   Role: Production Head
   Steps: Login → open #/insights → interact with safe date/filter control (no export/delete)
   Expected: List/empty state still shown; no navigation error
   Safety: read-only

2) Reports — Verify reports catalog section heading is visible
   Role: Production Head
   Steps: Login → open #/insights?section=reports
   Expected: Reports heading/catalog shell visible
   Safety: do not download/delete reports
```
