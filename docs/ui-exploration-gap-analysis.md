# Live UI exploration gap analysis

**Date:** 2026-12-29  
**QA:** https://coldchain-qa.kadellabs.com/  
**Roles explored:** Production Head, Organisation Superadmin  
**Other roles (Viewer, Technician, Delivery Manager, Transport Operator, Tenant Technician):** UI option labels seen in Admin create-employee role dropdown, but **no credentials** — cannot explore.

---

## Role: Production Head (Top N Town)

### Global chrome (all modules)
| Control | Automatable? | In suite today? |
|---|---|---|
| Global search `Find asset, incident or alarm` | Yes | Partial (visible only) |
| Facility / fleet filter | Yes (read) | Automated (GAP-001) |
| Period filter | Yes (read) | Automated (GAP-002) |
| Notifications | Yes (open panel) | Automated (GAP-003) |
| Account menu / My profile / Sign out | Yes | Mostly covered |
| Profile banner Open profile settings / Remind me later | Yes | Partial (dismiss only) |
| My profile fields + Save changes | Validation yes; save careful | Automated validation-only (GAP-004) |

### Triage board `#/operations`
Covered: board, 5 columns, KPI text, refresh, Open details (light).  
**Missing automatable:** Facility/Period filter impact; deeper Open details panel content; card temp/humidity/offline badges.  
**Blocked:** Assign / Investigate, acknowledgement (shared mutation).

### Assets `#/assets`
Covered: heading/table/expand + search/location/show filters + Inspect (GAP-005/006).  

### Alarms `#/incidents`
Covered: read-only default policy / WhatsApp / rooms / cases visibility + case state filter (GAP-007/008).  
**Blocked:** Save default policy, Save & apply, Save WhatsApp, Apply default to selected.

### Incidents & QA `#/assurance`
Covered: monitoring status / coverage heading.  
**Still light:** Facility filter effect on facility vs tenant metrics; empty/unavailable API states.

### History `#/insights`
Covered: reporting period / compare-by / metric selects (GAP-009).

### Reports `#/insights?section=reports`
Covered: open each of 4 report type tiles (GAP-010).

### Maintenance `#/reliability`
Covered: equipment dropdown + scope + Sensor details (GAP-011).

### Map `#/map`
Covered: Street/Satellite/Traffic/Fit fleet + site inventory (GAP-012).  
**Conditional:** full route when GPS vehicle available.

### Administration `#/setup`
Covered: section switch + employee/plant form validation without submit (GAP-013/014).  
**Blocked:** Create employee submit, Deactivate plant, Register plant submit.

---

## Role: Organisation Superadmin

### Observed platform (newer than `AppRoutes.TENANT_PREVIEW`)
| Route | Page |
|---|---|
| `#/platform/dashboard` | Platform dashboard KPIs |
| `#/platform/tenants` | Tenants list |
| `#/platform/create` | Create customer tenant |

### Covered today
Platform routes `#/platform/dashboard|tenants|create`, KPI/empty states, tenants search/filter, create-form validation without submit, Facility/fleet disabled (GAP-015…019).

**Blocked:** Create customer tenant submit; activate/provision Production Head without isolated approval.

---

## Roles not explored (no credentials) — GAP-020 Blocked
Admin create-employee role options show: **Tenant Technician, Delivery Manager, Technician, Viewer, Transport Operator**.  
All RBAC landing/permission matrices for these remain **Blocked** until credentials + ACL spec.

---

## Status (2026-12-29)
GAP-001…019 implemented as safe/read-only or validation-without-submit tests.  
GAP-020 remains Blocked (no credentials).

Do **not** automate shared saves/creates/acks/WhatsApp sends without isolated tenant approval.
