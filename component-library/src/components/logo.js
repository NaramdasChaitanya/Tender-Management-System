import { html, attrs, cx, uid } from '../html.js';

/**
 * Logo({ name, accent, size, onDark, wordmark, href })
 * The "seal & nova" mark: a hexagonal seal holding a four-point star.
 * `name` + `accent` form the wordmark ("Tender" + "Nova"); reuse it for any product.
 */
export function Logo({ name = 'Tender', accent = 'Nova', size = 36, onDark = false, wordmark = true, href } = {}) {
  const id = uid('nv-logo');
  const seal = onDark ? ['#2db3a9', '#0d5753'] : ['#14918a', '#0a403d'];
  const mark = html`<svg class="nv-logo__mark" width="${size}" height="${size}" viewBox="0 0 64 64" aria-hidden="true" focusable="false">
<defs><linearGradient id="${id}-s" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="${seal[0]}"/><stop offset="1" stop-color="${seal[1]}"/></linearGradient>
<linearGradient id="${id}-g" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#f7cf6b"/><stop offset="1" stop-color="#e0a020"/></linearGradient></defs>
<path d="M32 4 56.25 18v28L32 60 7.75 46V18Z" fill="url(#${id}-s)" stroke="url(#${id}-s)" stroke-width="6" stroke-linejoin="round"/>
<path d="M32 12.5 49.4 22.5v19L32 51.5 14.6 41.5v-19Z" fill="none" stroke="#fff" stroke-opacity=".22" stroke-width="1.6" stroke-linejoin="round"/>
<path d="M32 17c1.5 9.6 5.4 13.5 15 15-9.6 1.5-13.5 5.4-15 15-1.5-9.6-5.4-13.5-15-15 9.6-1.5 13.5-5.4 15-15Z" fill="url(#${id}-g)"/>
<circle cx="45.5" cy="19.5" r="2.2" fill="#f7cf6b"/></svg>`;
  const text = wordmark ? html`<span class="nv-logo__text">${name}<b>${accent}</b></span>` : '';
  const label = `${name}${accent}`;
  const tag = href ? 'a' : 'span';
  return html`<${tag}${attrs({ class: cx('nv-logo', onDark && 'nv-logo--on-dark'), href, 'aria-label': wordmark ? null : label })}>${mark}${text}</${tag}>`;
}
