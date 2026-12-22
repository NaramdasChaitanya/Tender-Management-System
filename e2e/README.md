# TenderNova end-to-end browser tests

59 Playwright tests that drive the **running** TenderNova portal in Microsoft Edge (already installed on
Windows, so no browser download is needed).

## Run

```powershell
# 1. start the app with fresh demo data (from the repository root)
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\run.ps1 -Reset

# 2. run the suite
cd e2e
npm install
npm test                 # all 59 tests
npm run test:desktop     # 32 functional tests at 1440×900
npm run test:responsive  # 27 layout tests at 390, 768 and 1280 px
npm run report           # open the HTML report
```

The suite changes data (it submits bids, creates tenders and registers suppliers), so reset the data with
`run.ps1 -Reset` before a run that must be repeatable. Use `TN_BASE_URL` to point at another deployment and
`TN_BROWSER_CHANNEL=chrome` to use Chrome instead of Edge.

## Test cases

| ID | File | Scenario | Use case |
|---|---|---|---|
| AUTH-01 | auth.spec.js | Sign-in page shows logo, form, favicon and 4 demo accounts | UC-02 |
| AUTH-02 | auth.spec.js | Clicking a demo account fills email and password | UC-02 |
| AUTH-03 | auth.spec.js | Wrong password is rejected; no session is created | UC-02 |
| AUTH-04 ×4 | auth.spec.js | Each role (admin, evaluator, supplier, scheduler) lands on its own workspace | UC-02 |
| AUTH-05 | auth.spec.js | Sign-out ends the session; protected pages redirect to sign-in | UC-02 |
| AUTH-06 | auth.spec.js | Anonymous access to admin, supplier, evaluator, scheduler and account areas is redirected | UC-02 |
| AUTH-07 | auth.spec.js | A supplier cannot open the administration area | UC-02 |
| AUTH-08 | auth.spec.js | An evaluator cannot open the supplier portal | UC-02 |
| SUP-01 | supplier.spec.js | Supplier dashboard: 4 stats, empanelment APPROVED, active navigation | UC-03 |
| SUP-02 | supplier.spec.js | Browse tenders → detail with documents and eligibility criteria | UC-07 |
| SUP-03 | supplier.spec.js | Download a tender document | UC-07 |
| SUP-04 | supplier.spec.js | **Sealed bid lifecycle**: submit with a file → owner sees amount → revise (revision 2) → withdraw | UC-08, UC-09, UC-18 |
| SUP-05 | supplier.spec.js | Bid history, award result, empanelment and notifications pages | UC-03, UC-10, UC-15 |
| EVAL-01 | evaluator-admin.spec.js | Evaluation queue → bid board, navigation stays on "Evaluation queue" | UC-12 |
| EVAL-02 | evaluator-admin.spec.js | Comparison ranking is sorted by weighted score | UC-13 |
| EVAL-03 | evaluator-admin.spec.js | Evaluator empanelment register is read-only and filterable | UC-19 |
| ADM-01 | evaluator-admin.spec.js | Admin dashboard shows 8 stat tiles and the audit trail | UC-17 |
| ADM-02 | evaluator-admin.spec.js | **Create a draft tender → publish it** | UC-05, UC-06 |
| ADM-03 | evaluator-admin.spec.js | Suppliers, empanelment, awards, notices, audit and jobs pages | UC-04, UC-11, UC-14, UC-16, UC-17 |
| ADM-04 | evaluator-admin.spec.js | Publish a notice | UC-16 |
| SCH-01 | evaluator-admin.spec.js | The deadline service runs due jobs on demand | UC-11 |
| ACC-01 | account.spec.js | **Register → pending empanelment → edit profile (HTML shown as text) → wrong / mismatched / correct password change → old password refused, new accepted** | UC-01, UC-03, UC-20 |
| ACC-02 | account.spec.js | Registration rejects a duplicate email | UC-01 |
| A11Y-01 | accessibility.spec.js | `lang` and viewport meta present | NFR |
| A11Y-02 | accessibility.spec.js | Exactly one `h1` per page; every image has alt text | NFR |
| A11Y-03 | accessibility.spec.js | Current page is announced with `aria-current` | NFR |
| A11Y-04 | accessibility.spec.js | Menu button is labelled and works from the keyboard | NFR |
| A11Y-05 | accessibility.spec.js | Every form control on every form page has a programmatic label | NFR |
| SEC-01 | accessibility.spec.js | A stored XSS payload in supplier name / company is shown as text and never runs | UC-01, UC-20, NFR |
| RESP-01 ×3 | responsive.spec.js | Sign-in and registration fit phone / tablet / laptop | NFR |
| RESP-02 ×12 | responsive.spec.js | Every page of every role (21 pages) fits each viewport with no sideways scroll | NFR |
| RESP-03 ×3 | responsive.spec.js | ≤900 px: menu collapsed, toggles open, Escape closes, links work; wider: sidebar always visible | NFR |
| RESP-04 ×3 | responsive.spec.js | Wide tables scroll inside their card | NFR |
| RESP-05 ×3 | responsive.spec.js | Stat tiles: 4 columns on wide screens, 2 on tablet and phone | NFR |
| RESP-06 ×3 | responsive.spec.js | Full-page screenshots of the supplier dashboard and sign-in page | — |

## Latest run

```
59 passed
```
