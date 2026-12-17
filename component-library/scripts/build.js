// Renders the component gallery and four page templates into dist/ (static HTML, no server needed).
// Usage: npm run build   →   open dist/index.html
import { mkdirSync, writeFileSync, copyFileSync, rmSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';
import * as UI from '../src/index.js';

const { html, Document, Logo, Button, Badge, statusTone, Avatar, Alert, EmptyState, KeyValue, Card, StatTile, StatGrid,
  DataTable, Pagination, Field, Form, Icon, ICONS, Topbar, AuthLayout,
  dashboardPage, listPage, formPage, authPage } = UI;

const root = join(dirname(fileURLToPath(import.meta.url)), '..');
const out = join(root, 'dist');
rmSync(out, { recursive: true, force: true });
mkdirSync(out, { recursive: true });
for (const f of ['styles/tokens.css', 'styles/components.css', 'browser.js']) copyFileSync(join(root, 'src', f), join(out, f.split('/').pop()));

// ---- sample data (mock) ----------------------------------------------------------------------
const tone = statusTone({ PUBLISHED: 'success', DRAFT: 'neutral', UNDER_EVALUATION: 'warning', AWARDED: 'accent', CANCELLED: 'danger' });
const tenders = [
  { ref: 'TND-2026-0101', title: 'City Ring Road Construction', category: 'Roads', status: 'PUBLISHED', value: '120,000,000.00' },
  { ref: 'TND-2026-0102', title: 'Metro Station Facade Works', category: 'Construction', status: 'UNDER_EVALUATION', value: '65,000,000.00' },
  { ref: 'TND-2026-0103', title: 'Drainage Rehabilitation', category: 'Civil', status: 'AWARDED', value: '20,200,000.00' },
  { ref: 'TND-2026-0104', title: 'Feasibility Consultancy', category: 'Consulting', status: 'DRAFT', value: '4,500,000.00' },
  { ref: 'TND-2026-0105', title: 'Bridge Retrofit – Ward 7', category: 'Bridges', status: 'PUBLISHED', value: '30,000,000.00' },
];
const columns = [
  { key: 'ref', label: 'Reference', mono: true, nowrap: true },
  { key: 'title', label: 'Title' },
  { key: 'category', label: 'Category' },
  { key: 'status', label: 'Status', render: (r) => Badge({ label: r.status, tone: tone(r.status) }) },
  { key: 'value', label: 'Estimated value', align: 'right', nowrap: true },
  { key: 'open', label: '', render: () => Button({ label: 'Open', variant: 'ghost', size: 'sm', href: '#' }) },
];
const nav = [
  { href: 'dashboard.html', label: 'Dashboard', icon: 'home', exact: true },
  { href: 'list.html', label: 'Tenders', icon: 'folder' },
  { href: 'form.html', label: 'New tender', icon: 'plus' },
  { href: 'index.html', label: 'Components', icon: 'list' },
];
const app = (currentPath, flash) => ({
  name: 'Seal & Nova', subtitle: 'Administration', nav, currentPath, flash,
  secondaryNav: [{ href: 'login.html', label: 'Sign-in page', icon: 'user' }],
  user: { name: 'Chaitanya Naramdas', role: 'Admin' }, signOutHref: 'login.html',
  footer: 'Seal & Nova UI · example pages generated from the component library',
});
const write = (name, doc) => { writeFileSync(join(out, name), String(doc)); console.log(`  dist/${name}`); };

// ---- page templates ----------------------------------------------------------------------------
write('dashboard.html', dashboardPage({
  app: app('dashboard.html', { tone: 'success', message: 'Welcome back. 2 tenders close this week.' }),
  title: 'Dashboard', breadcrumb: ['Seal & Nova', 'Administration'],
  actions: Button({ label: 'New tender', icon: 'plus', href: 'form.html' }),
  stats: [{ value: 4, label: 'Open tenders' }, { value: 1, label: 'Drafts' }, { value: 2, label: 'Under evaluation' }, { value: 'APPROVED', label: 'Empanelment' }],
  panels: [
    { title: 'Recent tenders', subtitle: 'Newest first.', body: DataTable({ columns: columns.slice(0, 4), rows: tenders, caption: 'Recent tenders' }) },
    { title: 'Latest award', subtitle: 'Most recent decision.', body: KeyValue({ items: [['Tender', 'TND-2026-0103'], ['Supplier', 'Acme Infra Ltd'], ['Amount', '20,200,000.00'], ['Status', Badge({ label: 'AWARDED', tone: 'accent' })]] }) },
  ],
}));

write('list.html', listPage({
  app: app('list.html'), title: 'Tender register', breadcrumb: ['Seal & Nova', 'Tenders'],
  actions: Button({ label: 'New tender', icon: 'plus', href: 'form.html' }),
  intro: 'Every tender across its lifecycle.',
  filters: Form({ method: 'get', columns: 3, fields: [
    { label: 'Search', name: 'q', type: 'search', placeholder: 'Title or reference' },
    { label: 'Status', name: 'status', type: 'select', options: ['', 'PUBLISHED', 'DRAFT', 'AWARDED'] },
    { label: 'Category', name: 'category', placeholder: 'Any' },
  ], submit: Button({ label: 'Filter', type: 'submit', variant: 'secondary' }) }),
  table: { columns, rows: tenders, caption: 'Tender register' },
  page: 2, pages: 7, hrefFor: (n) => `list.html?page=${n}`,
}));

write('form.html', formPage({
  app: app('form.html'), title: 'Create tender', breadcrumb: ['Seal & Nova', 'Tenders', 'New'],
  intro: 'Saved as a draft until you publish it.',
  form: {
    columns: 2, csrf: 'example-token',
    fields: [
      { label: 'Title', name: 'title', required: true },
      { label: 'Category', name: 'category', type: 'select', options: ['Construction', 'Roads', 'Bridges'], required: true },
      { label: 'Deadline', name: 'deadline', type: 'datetime-local', required: true },
      { label: 'Estimated value', name: 'value', type: 'number', hint: 'In the tender currency.' },
      { label: 'Minimum bid', name: 'min', type: 'number', error: 'Must be lower than the maximum bid.' },
      { label: 'Maximum bid', name: 'max', type: 'number' },
      { label: 'Description', name: 'description', type: 'textarea' },
      { label: 'Notify empanelled suppliers', name: 'notify', type: 'checkbox', value: true },
    ],
    submit: Button({ label: 'Create draft', type: 'submit' }),
    secondary: Button({ label: 'Cancel', variant: 'ghost', href: 'list.html' }),
  },
  aside: { title: 'Before you publish', body: html`<p>Upload the scope and BOQ, then publish. Publishing schedules the deadline job.</p>${Alert({ tone: 'warning', message: 'Bids stay sealed until the deadline.' })}` },
}));

write('login.html', authPage({
  title: 'Sign in · Seal & Nova',
  hero: {
    eyebrow: 'Procurement portal · Bidding & award', headline: 'Sealed bids. Fair evaluation.', highlight: 'Transparent awards.',
    points: [{ icon: 'lock', text: 'Bid amounts stay sealed until the deadline.' }, { icon: 'star', text: 'Every award is recorded in an audit trail.' }],
    footnote: 'Seal & Nova UI · authPage template',
  },
  heading: 'Sign in', intro: 'Use your organisation email.',
  form: { action: 'dashboard.html', method: 'get', fields: [
    { label: 'Email', name: 'email', type: 'email', required: true, placeholder: 'you@company.test' },
    { label: 'Password', name: 'password', type: 'password', required: true },
  ], submit: Button({ label: 'Sign in', type: 'submit', block: true }) },
  below: html`<p class="nv-auth__intro" style="margin-top:16px">New here? <a href="form.html">Create an account</a></p>`,
}));

// ---- component gallery -----------------------------------------------------------------------
const section = (id, title, body) => Card({ id, title, subtitle: `${id}`, body });
const gallery = html`
${Topbar({ title: 'Seal & Nova component library', breadcrumb: ['Seal & Nova', 'Components'], actions: Button({ label: 'Dashboard template', variant: 'ghost', href: 'dashboard.html' }) })}
<div class="nv-content">
<div class="nv-grid nv-grid--1">
${section('Logo', 'Logo', html`<div style="display:flex;gap:24px;flex-wrap:wrap;align-items:center">${Logo()}${Logo({ wordmark: false, size: 48 })}<span style="background:#062e2c;padding:12px;border-radius:12px">${Logo({ onDark: true })}</span>${Logo({ name: 'Your', accent: 'Brand' })}</div>`)}
${section('Button', 'Buttons', html`<div style="display:flex;gap:10px;flex-wrap:wrap">${['primary', 'secondary', 'accent', 'danger', 'warning', 'ghost'].map((v) => Button({ label: v, variant: v }))}${Button({ label: 'With icon', icon: 'plus' })}${Button({ label: 'Small', size: 'sm' })}${Button({ label: 'Large', size: 'lg' })}${Button({ label: 'Disabled', disabled: true })}${Button({ label: 'Link', href: '#', variant: 'ghost', iconRight: 'chevronRight' })}</div>`)}
${section('Badge', 'Badges', html`<div style="display:flex;gap:8px;flex-wrap:wrap">${['neutral', 'info', 'success', 'warning', 'danger', 'accent'].map((t) => Badge({ label: t.toUpperCase(), tone: t }))}${Badge({ label: 'NO DOT', dot: false })}</div>`)}
${section('Alert', 'Alerts', html`${Alert({ tone: 'info', message: 'Informational message.' })}${Alert({ tone: 'success', title: 'Saved', message: 'Your changes were saved.' })}${Alert({ tone: 'warning', message: 'The deadline is in 2 hours.', dismissible: true })}${Alert({ tone: 'danger', message: 'Something went wrong.', dismissible: true })}`)}
${section('StatGrid', 'Stat tiles', StatGrid({ items: [{ value: 128, label: 'Open tenders' }, { value: '87.5%', label: 'Award rate' }, { value: 'APPROVED', label: 'Status' }, { value: 3, label: 'Pending', hint: 'Needs review' }] }))}
${section('DataTable', 'Data table', html`${DataTable({ columns, rows: tenders, caption: 'Example tenders' })}${Pagination({ page: 4, pages: 9, hrefFor: (n) => `#page-${n}` })}`)}
${section('DataTable-empty', 'Empty table', DataTable({ columns: columns.slice(0, 3), rows: [], caption: 'No data', empty: 'No tenders match your filters.' }))}
${section('Field', 'Form fields', Form({ columns: 2, fields: [
  { label: 'Text', name: 'g-text', placeholder: 'Placeholder', hint: 'A hint below the field.' },
  { label: 'Required email', name: 'g-email', type: 'email', required: true },
  { label: 'Select', name: 'g-select', type: 'select', options: [{ value: 'a', label: 'Option A' }, { value: 'b', label: 'Option B' }], value: 'b' },
  { label: 'With error', name: 'g-err', value: 'abc', error: 'This value is not valid.' },
  { label: 'Textarea', name: 'g-area', type: 'textarea' },
  { label: 'Checkbox', name: 'g-check', type: 'checkbox', hint: 'Optional extra.' },
], submit: Button({ label: 'Submit', type: 'submit' }) }))}
${section('KeyValue', 'Key / value', KeyValue({ items: [['Reference', 'TND-2026-0101'], ['Status', Badge({ label: 'PUBLISHED', tone: 'success' })], ['Empty value', '']] }))}
${section('Avatar', 'Avatars', html`<div style="display:flex;gap:10px;align-items:center">${Avatar({ name: 'Chaitanya Naramdas' })}${Avatar({ name: 'Akhiranandh Reddy Peddi', size: 48 })}${Avatar({ name: 'Vishnuvardhan Thigulla', size: 28 })}</div>`)}
${section('EmptyState', 'Empty state', EmptyState({ title: 'No bids yet', message: 'Bids appear here once suppliers submit them.', action: Button({ label: 'Browse tenders', variant: 'secondary', href: '#' }) }))}
${section('Icon', 'Icons', html`<div style="display:flex;gap:14px;flex-wrap:wrap;color:#0f766e">${Object.keys(ICONS).map((n) => html`<span title="${n}">${Icon({ name: n, size: 22 })}</span>`)}</div>`)}
${section('Templates', 'Page templates', html`<p>Full pages generated from components: <a href="dashboard.html">dashboardPage</a> · <a href="list.html">listPage</a> · <a href="form.html">formPage</a> · <a href="login.html">authPage</a>.</p>`)}
</div></div>`;
write('index.html', Document({ title: 'Seal & Nova components', body: html`<main class="nv-main">${gallery}</main>` }));

// AuthLayout and StatTile are used through the templates above; reference them so the import list documents the API.
void AuthLayout; void StatTile;
console.log('Built example pages in dist/');
