import { html, attrs, cx, raw } from '../html.js';
import { Icon } from './icon.js';
import { Avatar } from './basic.js';
import { Logo } from './logo.js';

/**
 * isActive(currentPath, { href, match, exact, exclude })
 * exact: path must equal; otherwise it must start with `match` (defaults to href) and not with `exclude`.
 */
export function isActive(currentPath = '', { href, match, exact = false, exclude } = {}) {
  const m = match || href;
  const hit = exact ? currentPath === m : currentPath.startsWith(m);
  return hit && !(exclude && currentPath.startsWith(exclude));
}

/** NavLink({ href, label, icon, active }) */
export function NavLink({ href, label, icon, active = false } = {}) {
  return html`<a${attrs({ class: cx('nv-nav__link', active && 'is-active'), href, 'aria-current': active ? 'page' : null })}>${icon ? Icon({ name: icon }) : ''}<span>${label}</span></a>`;
}

/**
 * Sidebar({ logo, subtitle, items, secondary, currentPath, user, signOutHref })
 * items/secondary: [{ href, label, icon, match, exact, exclude }]. On small screens it becomes a top bar
 * whose menu is toggled by the [data-nv-nav-toggle] button (see browser.js).
 */
export function Sidebar({ logo = Logo({ onDark: true }), subtitle, items = [], secondary = [], currentPath = '',
  user, signOutHref, navId = 'nv-main-nav' } = {}) {
  const link = (it) => NavLink({ ...it, active: isActive(currentPath, it) });
  const foot = user
    ? html`<div class="nv-sidebar__foot">${Avatar({ name: user.name })}<div class="nv-sidebar__who"><div class="nv-sidebar__name">${user.name}</div>${user.role ? html`<div class="nv-sidebar__role">${user.role}</div>` : ''}</div>${signOutHref ? html`<a class="nv-sidebar__out" href="${signOutHref}" aria-label="Sign out" title="Sign out">${Icon({ name: 'logout' })}</a>` : ''}</div>`
    : '';
  return html`<aside class="nv-sidebar"><div class="nv-sidebar__head">${logo}<button type="button" class="nv-nav-toggle" data-nv-nav-toggle aria-controls="${navId}" aria-expanded="false" aria-label="Toggle navigation">${Icon({ name: 'menu', className: 'nv-nav-toggle__open' })}${Icon({ name: 'close', className: 'nv-nav-toggle__close' })}</button></div>${subtitle ? html`<div class="nv-sidebar__sub">${subtitle}</div>` : ''}<nav id="${navId}" class="nv-nav" aria-label="Main">${items.map(link)}${secondary.length ? html`<div class="nv-nav__sep"></div>${secondary.map(link)}` : ''}</nav>${foot}</aside>`;
}

/** Topbar({ title, breadcrumb: ['Home', 'Section'], actions }) */
export function Topbar({ title, breadcrumb = [], actions } = {}) {
  if (!title) throw new Error('Topbar requires a title');
  const crumbs = breadcrumb.length
    ? html`<nav class="nv-crumb" aria-label="Breadcrumb"><ol>${breadcrumb.map((b) => html`<li>${b}</li>`)}</ol></nav>`
    : '';
  return html`<header class="nv-topbar"><div>${crumbs}<h1 class="nv-topbar__title">${title}</h1></div>${actions ? html`<div class="nv-topbar__actions">${actions}</div>` : ''}</header>`;
}

/** AppShell({ sidebar, topbar, content, footer }) — the authenticated application frame. */
export function AppShell({ sidebar, topbar, content, footer } = {}) {
  return html`<div class="nv-shell">${sidebar || ''}<main class="nv-main">${topbar || ''}<div class="nv-content">${content || ''}${footer ? html`<footer class="nv-page-foot">${footer}</footer>` : ''}</div></main></div>`;
}

/**
 * AuthLayout({ logo, eyebrow, headline, highlight, points, footnote, content })
 * Split screen: brand story on the left, form card on the right; stacks on small screens.
 * points: [{ icon, text }]
 */
export function AuthLayout({ logo = Logo({ onDark: true, size: 42 }), eyebrow, headline, highlight, points = [],
  footnote, content } = {}) {
  return html`<div class="nv-auth"><section class="nv-auth__hero">${logo}<div class="nv-auth__copy">${eyebrow ? html`<p class="nv-auth__eyebrow">${eyebrow}</p>` : ''}${headline ? html`<h2 class="nv-auth__headline">${headline}${highlight ? html` <em>${highlight}</em>` : ''}</h2>` : ''}${points.length ? html`<ul class="nv-auth__points">${points.map((p) => html`<li>${Icon({ name: p.icon || 'check' })}<span>${p.text}</span></li>`)}</ul>` : ''}</div>${footnote ? html`<p class="nv-auth__foot">${footnote}</p>` : ''}</section><section class="nv-auth__panel"><div class="nv-auth__card">${content || ''}</div></section></div>`;
}

/**
 * Document({ title, body, cssHref, jsHref, lang, favicon })
 * A complete HTML page. Adds the `js` class early so collapsed menus never flash open.
 */
export function Document({ title, body, cssHref = ['tokens.css', 'components.css'], jsHref = 'browser.js', lang = 'en', favicon } = {}) {
  const css = [].concat(cssHref).map((h) => html`<link rel="stylesheet" href="${h}">`);
  return html`<!doctype html>
<html lang="${lang}">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>${title}</title>
${favicon ? html`<link rel="icon" href="${favicon}">` : ''}${css}
<script>${raw("document.documentElement.classList.add('js');")}</script>
${jsHref ? html`<script src="${jsHref}" defer></script>` : ''}
</head>
<body>${body || ''}</body>
</html>`;
}
