# Seal & Nova UI — reusable component library

A framework-free component library and page-template kit in the TenderNova **"Seal & Nova"** theme
(deep teal for trust, gold for the award). It is **independent of the TenderNova application**: nothing here
is imported by `tendernova/`, and nothing here depends on it. Use it to build any new portal, admin
console or prototype with the same look.

- **Components are functions** that take plain data and return HTML. Every value is escaped by default.
- **Templates** (`dashboardPage`, `listPage`, `formPage`, `authPage`) assemble whole pages from components.
- **Styles** are two CSS files: `tokens.css` (design tokens) and `components.css` (every class prefixed `nv-`).
- **Behaviour** is one optional script, `browser.js` (mobile menu toggle, dismissible alerts).
- **Tested:** 84 unit tests (Node's built-in test runner, zero dependencies) + 21 browser tests (Playwright).

## Quick start

```powershell
cd component-library
npm install            # only needed for the browser tests (Playwright)
npm run build          # renders the gallery and example pages into dist/
start dist\index.html  # open the component gallery
npm test               # 84 unit tests (no install needed)
npm run test:browser   # build + 21 browser tests in Microsoft Edge
```

## Using it

```js
import { Button, Card, DataTable, Badge, statusTone, dashboardPage } from './component-library/src/index.js';

const tone = statusTone({ PUBLISHED: 'success', DRAFT: 'neutral', AWARDED: 'accent' });

const table = DataTable({
  caption: 'Tenders',
  columns: [
    { key: 'ref', label: 'Reference', mono: true, nowrap: true },
    { key: 'title', label: 'Title' },
    { key: 'status', label: 'Status', render: (r) => Badge({ label: r.status, tone: tone(r.status) }) },
  ],
  rows: [{ ref: 'TND-0001', title: 'Ring Road', status: 'PUBLISHED' }],
});

const page = dashboardPage({
  app: { name: 'My Portal', nav: [{ href: '/', label: 'Home', icon: 'home', exact: true }], currentPath: '/',
         user: { name: 'Akhiranandh Reddy Peddi', role: 'Scrum Master' } },
  title: 'Dashboard',
  stats: [{ value: 12, label: 'Open' }, { value: 'APPROVED', label: 'Status' }],
  panels: [{ title: 'Recent', body: table }],
  assets: { cssHref: ['/css/tokens.css', '/css/components.css'], jsHref: '/js/browser.js' },
});

res.send(String(page)); // any server, or write it to a file
```

Components return `SafeHtml`. Strings you interpolate are **escaped**; output of other components is **kept as
markup**. To insert trusted markup you wrote yourself, wrap it in `raw()`.

## Component catalogue

| Component | Purpose | Key options |
|---|---|---|
| `Logo` | Seal & nova mark + wordmark | `name`, `accent`, `size`, `onDark`, `wordmark`, `href` |
| `Icon` | 22 stroke icons (`ICONS`) | `name`, `label` (meaningful) or decorative, `size` |
| `Button` | `<button>` or link | `label`, `variant` (primary/secondary/accent/danger/warning/ghost), `size`, `href`, `icon`, `disabled`, `block` |
| `Badge` / `statusTone` | Status labels; map domain statuses to tones | `label`, `tone`, `dot` |
| `Alert` | Feedback banner (`role=alert` for errors) | `message`, `title`, `tone`, `dismissible` |
| `Avatar` | Initials circle | `name`, `size` |
| `EmptyState` | "Nothing here" placeholder | `title`, `message`, `icon`, `action` |
| `KeyValue` | Definition list | `items: [[label, value]]` |
| `Card` | Content surface | `title`, `subtitle`, `body`, `actions`, `footer` |
| `StatTile` / `StatGrid` | KPI tiles; text values auto-sized | `value`, `label`, `accent`, `hint` / `items`, `columns` |
| `DataTable` | Table in a labelled, focusable scroll region | `columns[{key,label,align,mono,nowrap,render}]`, `rows`, `caption`, `empty` |
| `Pagination` | Page links with gaps | `page`, `pages`, `hrefFor(n)` |
| `Field` | Labelled input/select/textarea/checkbox | `label`, `name`, `type`, `value`, `hint`, `error`, `required`, `options` |
| `Form` | Fields + CSRF + actions | `action`, `method`, `fields`, `submit`, `secondary`, `csrf`, `columns`, `multipart` |
| `NavLink` / `isActive` | Navigation item and active-route rule | `href`, `match`, `exact`, `exclude` |
| `Sidebar` | Navigation with mobile toggle | `items`, `secondary`, `currentPath`, `user`, `signOutHref` |
| `Topbar` | Breadcrumb + page title + actions | `title`, `breadcrumb`, `actions` |
| `AppShell` | Authenticated page frame | `sidebar`, `topbar`, `content`, `footer` |
| `AuthLayout` | Split-screen sign-in frame | `eyebrow`, `headline`, `highlight`, `points`, `content` |
| `Document` | Full HTML document | `title`, `body`, `cssHref`, `jsHref`, `lang` |

### Page templates

| Template | Builds |
|---|---|
| `dashboardPage` | Shell + stat grid + two-column panels + optional flash alert |
| `listPage` | Shell + filters + data table + pagination |
| `formPage` | Shell + form card + optional help card |
| `authPage` | Split-screen sign-in with error alert and form |

## Theming

Override any token after `tokens.css`:

```css
:root { --nv-brand-600: #1d4ed8; --nv-brand-900: #0b1b3a; --nv-accent-500: #f97316; }
```

`tests/unit/tokens.test.js` checks that the 16 key text/background pairs meet **WCAG 2.1 AA (4.5:1)**, so
re-run `npm test` after changing colours.

## Responsive behaviour

| Width | Layout |
|---|---|
| > 1100 px | Sidebar, 4-up stats, two-column panels |
| ≤ 1100 px | 2-up stats, single-column panels |
| ≤ 900 px | Sidebar becomes a top bar; menu behind a toggle (Escape closes); tables scroll inside their region |
| ≤ 560 px | Tighter spacing; key/value lists stack |

## Tests

| Suite | File | What it proves |
|---|---|---|
| Core | `tests/unit/html.test.js` | Escaping, no double-escaping, attribute-name validation |
| Basic components | `tests/unit/basic.test.js` | Icon, Logo, Button, Badge, Avatar, Alert, EmptyState, KeyValue: variants, a11y attributes, escaping, invalid input |
| Data & forms | `tests/unit/data-form.test.js` | Card, StatTile/Grid, DataTable, Pagination, Field, Form: label wiring, `aria-describedby`, password never echoed |
| Layout & templates | `tests/unit/layout-templates.test.js` | Active-route rules, sidebar, topbar, shell, document, all four templates, injection resistance |
| Tokens | `tests/unit/tokens.test.js` | Required tokens, WCAG contrast, no undefined variables, `nv-` prefix |
| Browser | `tests/browser/components.spec.js` | No console errors, no sideways scroll at 390/768/1440 px, grid columns, menu toggle + Escape, alert dismiss, every control labelled, keyboard-scrollable tables |

## Folder layout

```
component-library/
├── src/
│   ├── html.js              safe templating core
│   ├── index.js             public API
│   ├── templates.js         page templates
│   ├── browser.js           optional behaviour script
│   ├── components/          icon, logo, basic, data, form, layout
│   └── styles/              tokens.css, components.css
├── scripts/build.js         renders dist/ (gallery + example pages)
├── tests/unit/              node:test suites
└── tests/browser/           Playwright suite
```
