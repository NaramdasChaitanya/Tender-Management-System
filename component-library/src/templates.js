// Page templates: complete layouts assembled only from library components.
// Each takes plain data and returns a full HTML document (SafeHtml), so any page of an app can be
// produced by filling in a template rather than writing markup.
import { html } from './html.js';
import { Document, AppShell, Sidebar, Topbar, AuthLayout } from './components/layout.js';
import { Card, StatGrid, DataTable, Pagination } from './components/data.js';
import { Alert } from './components/basic.js';
import { Form } from './components/form.js';

function shell({ app, title, breadcrumb, actions, content, assets }) {
  const sidebar = Sidebar({
    logo: app.logo, subtitle: app.subtitle, items: app.nav || [], secondary: app.secondaryNav || [],
    currentPath: app.currentPath, user: app.user, signOutHref: app.signOutHref,
  });
  const flash = app.flash ? Alert({ ...app.flash, dismissible: true }) : '';
  return Document({
    title: `${title} · ${app.name || 'App'}`, ...assets,
    body: AppShell({
      sidebar, topbar: Topbar({ title, breadcrumb, actions }),
      content: html`${flash}${content}`, footer: app.footer,
    }),
  });
}

/**
 * dashboardPage({ app, title, stats, panels, assets })
 * app: { name, logo, subtitle, nav, secondaryNav, currentPath, user, signOutHref, flash, footer }
 * stats: [{ value, label }]; panels: [{ title, subtitle, body, actions }] laid out two per row.
 */
export function dashboardPage({ app = {}, title = 'Dashboard', breadcrumb, actions, stats = [], panels = [], assets } = {}) {
  const content = html`${stats.length ? StatGrid({ items: stats }) : ''}<div class="nv-grid nv-grid--2 nv-mt">${panels.map((p) => Card(p))}</div>`;
  return shell({ app, title, breadcrumb, actions, content, assets });
}

/**
 * listPage({ app, title, table: { columns, rows, caption, empty }, filters, page, pages, hrefFor, assets })
 * A filterable, paginated register — the most common back-office screen.
 */
export function listPage({ app = {}, title, breadcrumb, actions, intro, filters, table, page, pages, hrefFor, assets } = {}) {
  const body = html`${filters || ''}${DataTable(table)}${Pagination({ page, pages, hrefFor })}`;
  return shell({ app, title, breadcrumb, actions, content: Card({ title: table.caption, subtitle: intro, body }), assets });
}

/** formPage({ app, title, form: Form options, intro, aside, assets }) — data entry with an optional side card. */
export function formPage({ app = {}, title, breadcrumb, intro, form, aside, assets } = {}) {
  const main = Card({ title: form.heading || title, subtitle: intro, body: Form(form) });
  const content = aside ? html`<div class="nv-grid nv-grid--2">${main}${Card(aside)}</div>` : main;
  return shell({ app, title, breadcrumb, content, assets });
}

/** authPage({ title, hero: AuthLayout options, heading, intro, form, below, error, assets }) */
export function authPage({ title = 'Sign in', hero = {}, heading, intro, form, below, error, assets } = {}) {
  const content = html`<h1 class="nv-auth__title">${heading || title}</h1>${intro ? html`<p class="nv-auth__intro">${intro}</p>` : ''}${error ? Alert({ tone: 'danger', message: error }) : ''}${Form(form)}${below || ''}`;
  return Document({ title, ...assets, body: AuthLayout({ ...hero, content }) });
}
