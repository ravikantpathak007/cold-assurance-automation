# UI element inventory coverage

**Source:** QA SPA aria-labels / confirmed labels (2026-12-29)  
**Implementation:** `PageElementCatalogs` + `PageElementCoverageTest`  
**Groups:** `coverage`, `regression`, `ui`

## How it works
- Each page has a catalog of **required** and **optional** elements.
- Required elements must be displayed (soft-assert; all failures reported).
- Optional elements log a warning when absent (data / empty-state dependent).
- Catalogs intentionally list Save / Create buttons as **visible** checks only — tests never click shared-QA mutations.

## Pages covered
| Page | Catalog method | Role |
|---|---|---|
| Landing | `landingUnauthenticated` | Anonymous |
| Workspace chrome + nav | `workspaceChromeProductionHead` | Production Head |
| Account menu | `accountMenuOpened` | Production Head |
| My profile | `profilePage` | Production Head |
| Triage board | `triageBoard` | Production Head |
| Assets | `assets` | Production Head |
| Alarms | `alarms` | Production Head |
| Incidents & QA | `incidentsAndQa` | Production Head |
| History | `history` | Production Head |
| Reports | `reports` | Production Head |
| Maintenance | `maintenance` | Production Head |
| Map | `map` | Production Head |
| Administration | `administration` | Production Head |
| Org dashboard | `organisationDashboard` | Org Superadmin |
| Org tenants list | `organisationTenantsList` | Org Superadmin |
| Org create tenant | `organisationCreateTenant` | Org Superadmin |

## Not covered (blocked)
- Viewer / Technician / Delivery Manager / Transport Operator pages (no credentials)
- Mutation flows (ack, save policy, create employee/tenant/plant)
