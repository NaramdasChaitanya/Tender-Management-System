import { html, attrs, cx } from '../html.js';
import { Icon } from './icon.js';
import { EmptyState } from './basic.js';

/** Card({ title, subtitle, body, actions, footer, id }) — the standard content surface. */
export function Card({ title, subtitle, body, actions, footer, id } = {}) {
  const head = title || actions
    ? html`<header class="nv-card__head"><div>${title ? html`<h2 class="nv-card__title">${title}</h2>` : ''}${subtitle ? html`<p class="nv-card__sub">${subtitle}</p>` : ''}</div>${actions ? html`<div class="nv-card__actions">${actions}</div>` : ''}</header>`
    : '';
  return html`<section${attrs({ class: 'nv-card', id })}>${head}<div class="nv-card__body">${body || ''}</div>${footer ? html`<footer class="nv-card__foot">${footer}</footer>` : ''}</section>`;
}

/**
 * StatTile({ value, label, accent, hint })
 * Numeric values use the large figure style; text values (e.g. "APPROVED") a smaller one automatically.
 */
export function StatTile({ value, label, accent = 'brand', hint } = {}) {
  if (!['brand', 'accent', 'deep', 'muted'].includes(accent)) throw new Error(`Unknown stat accent: ${accent}`);
  const isNumber = typeof value === 'number' || /^[\d.,%\s+-]+$/.test(String(value));
  return html`<div class="${cx('nv-stat', `nv-stat--${accent}`)}"><div class="${cx('nv-stat__value', !isNumber && 'nv-stat__value--text')}">${value}</div><div class="nv-stat__label">${label}</div>${hint ? html`<div class="nv-stat__hint">${hint}</div>` : ''}</div>`;
}

/** StatGrid({ items, columns }) — tiles in a responsive grid (4 → 2 → 2 columns). Accents rotate. */
export function StatGrid({ items = [], columns = 4 } = {}) {
  const accents = ['brand', 'accent', 'deep', 'muted'];
  return html`<div class="nv-grid nv-grid--${columns}">${items.map((it, i) => StatTile({ accent: accents[i % 4], ...it }))}</div>`;
}

/**
 * DataTable({ columns, rows, caption, empty, rowKey })
 * columns: [{ key, label, align: 'left'|'right'|'center', nowrap, mono, render(row) }]
 * The table sits in a focusable, labelled scroll region so wide data never breaks the page layout.
 */
export function DataTable({ columns = [], rows = [], caption, empty = 'No records to show.' } = {}) {
  if (!columns.length) throw new Error('DataTable requires at least one column');
  const cell = (c, row) => (c.render ? c.render(row) : row[c.key]);
  const cls = (c) => cx(c.align && c.align !== 'left' && `nv-ta-${c.align}`, c.nowrap && 'nv-nowrap', c.mono && 'nv-mono');
  const body = rows.length
    ? rows.map((r) => html`<tr>${columns.map((c) => html`<td${attrs({ class: cls(c) || null })}>${cell(c, r)}</td>`)}</tr>`)
    : html`<tr><td colspan="${columns.length}">${EmptyState({ title: empty })}</td></tr>`;
  return html`<div class="nv-table-wrap" role="region" tabindex="0"${attrs({ 'aria-label': caption || 'Table' })}><table class="nv-table">${caption ? html`<caption class="nv-sr-only">${caption}</caption>` : ''}<thead><tr>${columns.map((c) => html`<th scope="col"${attrs({ class: cls(c) || null })}>${c.label}</th>`)}</tr></thead><tbody>${body}</tbody></table></div>`;
}

/**
 * Pagination({ page, pages, hrefFor })
 * hrefFor(n) returns the URL of page n. Shows first, last, current ±1 with ellipses.
 */
export function Pagination({ page = 1, pages = 1, hrefFor = (n) => `?page=${n}` } = {}) {
  if (pages <= 1) return html``;
  const p = Math.min(Math.max(1, page), pages);
  const set = [...new Set([1, p - 1, p, p + 1, pages])].filter((n) => n >= 1 && n <= pages).sort((a, b) => a - b);
  const items = [];
  set.forEach((n, i) => {
    if (i && n - set[i - 1] > 1) items.push(html`<li class="nv-page__gap" aria-hidden="true">…</li>`);
    items.push(n === p
      ? html`<li><span class="nv-page nv-page--current" aria-current="page">${n}</span></li>`
      : html`<li><a class="nv-page" href="${hrefFor(n)}">${n}</a></li>`);
  });
  const prev = p > 1 ? html`<li><a class="nv-page" href="${hrefFor(p - 1)}" aria-label="Previous page">${Icon({ name: 'chevronLeft', size: 16 })}</a></li>` : '';
  const next = p < pages ? html`<li><a class="nv-page" href="${hrefFor(p + 1)}" aria-label="Next page">${Icon({ name: 'chevronRight', size: 16 })}</a></li>` : '';
  return html`<nav class="nv-pagination" aria-label="Pagination"><ul>${prev}${items}${next}</ul></nav>`;
}
