import { test, describe } from 'node:test';
import assert from 'node:assert/strict';
import { isActive, NavLink, Sidebar, Topbar, AppShell, AuthLayout, Document,
  dashboardPage, listPage, formPage, authPage, Button, raw } from '../../src/index.js';

const s = String;

describe('Navigation', () => {
  test('NAV-01 isActive handles prefix, exact and exclude rules', () => {
    assert.equal(isActive('/admin/tenders/view', { href: '/admin/tenders' }), true);
    assert.equal(isActive('/admin/tenders', { href: '/admin/', exact: true }), false);
    assert.equal(isActive('/admin/', { href: '/admin/', exact: true }), true);
    assert.equal(isActive('/eval/empanelment', { href: '/eval/', exclude: '/eval/empanelment' }), false);
    assert.equal(isActive('/eval/score', { href: '/eval/', exclude: '/eval/empanelment' }), true);
    assert.equal(isActive('/supplier/bid/edit', { href: '/supplier/bids', match: '/supplier/bid' }), true);
  });
  test('NAV-02 an active link carries aria-current="page"', () => {
    assert.match(s(NavLink({ href: '/a', label: 'A', active: true })), /class="nv-nav__link is-active" href="\/a" aria-current="page"/);
    assert.doesNotMatch(s(NavLink({ href: '/a', label: 'A' })), /aria-current/);
  });
  test('NAV-03 sidebar marks exactly one active item and wires the menu toggle', () => {
    const out = s(Sidebar({
      currentPath: '/admin/tenders/new',
      items: [{ href: '/admin/', label: 'Home', icon: 'home', exact: true }, { href: '/admin/tenders', label: 'Tenders', icon: 'folder' }],
      secondary: [{ href: '/account', label: 'Account', icon: 'user' }],
      user: { name: 'Vishnuvardhan Thigulla', role: 'Reviewer' }, signOutHref: '/logout', navId: 'nav-x',
    }));
    assert.equal((out.match(/is-active/g) || []).length, 1);
    assert.match(out, /is-active" href="\/admin\/tenders"/);
    assert.match(out, /data-nv-nav-toggle aria-controls="nav-x" aria-expanded="false" aria-label="Toggle navigation"/);
    assert.match(out, /<nav id="nav-x" class="nv-nav" aria-label="Main">/);
    assert.match(out, /nv-nav__sep/);
    assert.match(out, />VT</);
    assert.match(out, /href="\/logout" aria-label="Sign out"/);
  });
});

describe('Layout', () => {
  test('LAYOUT-01 Topbar renders an ordered breadcrumb and one h1', () => {
    const out = s(Topbar({ title: 'Tenders', breadcrumb: ['Home', 'Admin'], actions: Button({ label: 'New' }) }));
    assert.match(out, /<nav class="nv-crumb" aria-label="Breadcrumb"><ol><li>Home<\/li><li>Admin<\/li><\/ol><\/nav>/);
    assert.equal((out.match(/<h1/g) || []).length, 1);
    assert.throws(() => Topbar({}), /requires a title/);
  });
  test('LAYOUT-02 AppShell places sidebar, topbar, content and footer', () => {
    const out = s(AppShell({ sidebar: 'S', topbar: 'T', content: 'C', footer: 'F' }));
    assert.equal(out, '<div class="nv-shell">S<main class="nv-main">T<div class="nv-content">C<footer class="nv-page-foot">F</footer></div></main></div>');
  });
  test('LAYOUT-03 AuthLayout renders hero copy, points and the form card', () => {
    const out = s(AuthLayout({ eyebrow: 'E', headline: 'Sealed bids.', highlight: 'Fair.', points: [{ icon: 'lock', text: 'P1' }], footnote: 'N', content: 'FORM' }));
    assert.match(out, /nv-auth__eyebrow">E</);
    assert.match(out, /Sealed bids\. <em>Fair\.<\/em>/);
    assert.match(out, /<li><svg[^]*<span>P1<\/span><\/li>/);
    assert.match(out, /nv-auth__card">FORM</);
  });
  test('LAYOUT-04 Document is a complete page with viewport, CSS, JS and the js class bootstrap', () => {
    const out = s(Document({ title: 'A & B', body: '<p>x</p>' }));
    assert.match(out, /^<!doctype html>/);
    assert.match(out, /<html lang="en">/);
    assert.match(out, /<title>A &amp; B<\/title>/);
    assert.match(out, /<meta name="viewport" content="width=device-width, initial-scale=1">/);
    assert.match(out, /<link rel="stylesheet" href="tokens.css"><link rel="stylesheet" href="components.css">/);
    assert.match(out, /classList\.add\('js'\)/);
    assert.match(out, /<script src="browser.js" defer><\/script>/);
  });
});

describe('Page templates', () => {
  const app = {
    name: 'Demo', nav: [{ href: '/d', label: 'Dash', icon: 'home', exact: true }, { href: '/l', label: 'List', icon: 'list' }],
    currentPath: '/l', user: { name: 'Chaitanya Naramdas', role: 'Lead' }, flash: { tone: 'success', message: 'Saved <ok>' },
  };

  test('TPL-01 dashboardPage composes stats and panels inside the app shell', () => {
    const out = s(dashboardPage({ app: { ...app, currentPath: '/d' }, title: 'Home', stats: [{ value: 1, label: 'a' }, { value: 2, label: 'b' }],
      panels: [{ title: 'P1', body: 'x' }, { title: 'P2', body: 'y' }] }));
    assert.match(out, /<title>Home · Demo<\/title>/);
    assert.equal((out.match(/class="nv-stat /g) || []).length, 2);
    assert.equal((out.match(/class="nv-card"/g) || []).length, 2);
    assert.match(out, /is-active" href="\/d"/);
    assert.match(out, /Saved &lt;ok&gt;/);
    assert.match(out, /data-nv-dismiss/);
  });

  test('TPL-02 listPage renders filters, table and pagination', () => {
    const out = s(listPage({ app, title: 'Register', filters: raw('<form id="f"></form>'),
      table: { columns: [{ key: 'a', label: 'A' }], rows: [{ a: 1 }], caption: 'Items' }, page: 2, pages: 3, hrefFor: (n) => `?p=${n}` }));
    assert.match(out, /<form id="f"><\/form>/);
    // A plain string is treated as text, not markup.
    assert.match(s(listPage({ app, title: 'R', filters: '<i>x</i>', table: { columns: [{ key: 'a', label: 'A' }] } })), /&lt;i&gt;x&lt;\/i&gt;/);
    assert.match(out, /<table class="nv-table">/);
    assert.match(out, /aria-current="page">2</);
    assert.match(out, /is-active" href="\/l"/);
  });

  test('TPL-03 formPage renders the form and an optional aside card', () => {
    const out = s(formPage({ app, title: 'New', form: { fields: [{ label: 'Title', name: 'title', required: true }], csrf: 't',
      submit: Button({ label: 'Save', type: 'submit' }) }, aside: { title: 'Help', body: 'Tips' } }));
    assert.match(out, /name="_csrf" value="t"/);
    assert.match(out, /<label for="[^"]+">Title/);
    assert.match(out, /nv-card__title">Help</);
  });

  test('TPL-04 authPage renders a single h1, the error alert and the form', () => {
    const out = s(authPage({ heading: 'Sign in', error: 'Bad <password>', hero: { headline: 'Hi' },
      form: { fields: [{ label: 'Email', name: 'email', type: 'email' }], submit: Button({ label: 'Go', type: 'submit' }) } }));
    assert.equal((out.match(/<h1/g) || []).length, 1);
    assert.match(out, /role="alert"[^]*Bad &lt;password&gt;/);
    assert.match(out, /type="email"/);
  });

  test('TPL-05 templates never let data break out of the markup', () => {
    const evil = '"><script>alert(1)</script>';
    const out = s(dashboardPage({ app: { ...app, user: { name: evil } }, title: evil, stats: [{ value: evil, label: evil }],
      panels: [{ title: evil, body: evil }] }));
    assert.doesNotMatch(out, /<script>alert/);
  });
});
