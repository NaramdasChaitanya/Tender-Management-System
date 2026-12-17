import { html, attrs, cx } from '../html.js';
import { Icon } from './icon.js';

const BUTTON_VARIANTS = ['primary', 'secondary', 'accent', 'danger', 'warning', 'ghost'];
const SIZES = ['sm', 'md', 'lg'];
const TONES = ['neutral', 'info', 'success', 'warning', 'danger', 'accent'];

function oneOf(value, allowed, what) {
  if (!allowed.includes(value)) throw new Error(`Unknown ${what}: ${value}. Use one of ${allowed.join(', ')}`);
  return value;
}

/**
 * Button({ label, variant, size, href, type, icon, iconRight, disabled, block, attributes })
 * Renders <a> when `href` is given, otherwise <button>. Disabled links get aria-disabled and no href.
 */
export function Button({ label, variant = 'primary', size = 'md', href, type = 'button', icon, iconRight,
  disabled = false, block = false, attributes = {} } = {}) {
  if (label == null || label === '') throw new Error('Button requires a label');
  oneOf(variant, BUTTON_VARIANTS, 'button variant');
  oneOf(size, SIZES, 'button size');
  const cls = cx('nv-btn', `nv-btn--${variant}`, size !== 'md' && `nv-btn--${size}`, block && 'nv-btn--block');
  const inner = html`${icon ? Icon({ name: icon }) : ''}<span>${label}</span>${iconRight ? Icon({ name: iconRight }) : ''}`;
  if (href) {
    const a = disabled ? { class: cls, 'aria-disabled': 'true', ...attributes } : { class: cls, href, ...attributes };
    return html`<a${attrs(a)}>${inner}</a>`;
  }
  return html`<button${attrs({ class: cls, type, disabled, ...attributes })}>${inner}</button>`;
}

/** Badge({ label, tone, dot }) — a compact status label. */
export function Badge({ label, tone = 'neutral', dot = true } = {}) {
  oneOf(tone, TONES, 'badge tone');
  return html`<span class="${cx('nv-badge', `nv-badge--${tone}`, !dot && 'nv-badge--plain')}">${label}</span>`;
}

/**
 * statusTone(map, fallback) → (status) => tone
 * Build a reusable mapper from domain statuses to badge tones, e.g. { PUBLISHED: 'success' }.
 */
export function statusTone(map, fallback = 'neutral') {
  return (status) => map[String(status).toUpperCase()] || fallback;
}

/** Avatar({ name, size }) — initials on the accent colour. */
export function Avatar({ name = '', size = 36 } = {}) {
  const initials = String(name).trim().split(/\s+/).filter(Boolean).slice(0, 2).map((p) => p[0].toUpperCase()).join('') || '?';
  return html`<span class="nv-avatar" style="--nv-avatar-size:${Number(size) || 36}px" aria-hidden="true">${initials}</span>`;
}

/**
 * Alert({ message, title, tone, dismissible })
 * Errors use role="alert" (announced immediately); everything else uses role="status".
 */
export function Alert({ message, title, tone = 'info', dismissible = false } = {}) {
  oneOf(tone, ['info', 'success', 'warning', 'danger'], 'alert tone');
  const icon = { info: 'info', success: 'check', warning: 'alert', danger: 'alert' }[tone];
  const role = tone === 'danger' ? 'alert' : 'status';
  const close = dismissible
    ? html`<button type="button" class="nv-alert__close" data-nv-dismiss aria-label="Dismiss">${Icon({ name: 'close', size: 16 })}</button>`
    : '';
  return html`<div class="${cx('nv-alert', `nv-alert--${tone}`)}" role="${role}">${Icon({ name: icon })}<div class="nv-alert__body">${title ? html`<strong class="nv-alert__title">${title}</strong>` : ''}<span>${message}</span></div>${close}</div>`;
}

/** EmptyState({ title, message, action }) — `action` is any component, e.g. a Button. */
export function EmptyState({ title = 'Nothing here yet', message, icon = 'folder', action } = {}) {
  return html`<div class="nv-empty">${Icon({ name: icon, size: 28 })}<p class="nv-empty__title">${title}</p>${message ? html`<p class="nv-empty__text">${message}</p>` : ''}${action || ''}</div>`;
}

/** KeyValue({ items: [[label, value], ...] }) — a definition list; values may be components. */
export function KeyValue({ items = [] } = {}) {
  return html`<dl class="nv-kv">${items.map(([k, v]) => html`<dt>${k}</dt><dd>${v == null || v === '' ? '—' : v}</dd>`)}</dl>`;
}
