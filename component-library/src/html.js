// Safe HTML templating: every interpolated value is escaped unless it is already SafeHtml
// (the output of another component or of raw()). Components compose without double-escaping.

export class SafeHtml {
  constructor(value) { this.value = value; }
  toString() { return this.value; }
}

const ESCAPES = { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;', '`': '&#96;' };

/** Escape a value for use in HTML text or a quoted attribute. */
export function escape(value) {
  return String(value).replace(/[&<>"'`]/g, (c) => ESCAPES[c]);
}

/** Mark trusted markup as safe. Only use for markup you control. */
export function raw(value) {
  return new SafeHtml(value == null ? '' : String(value));
}

/** Render any value: null/false/undefined → '', arrays are joined, SafeHtml passes through. */
export function render(value) {
  if (value == null || value === false) return '';
  if (value instanceof SafeHtml) return value.value;
  if (Array.isArray(value)) return value.map(render).join('');
  return escape(value);
}

/** Tagged template literal producing SafeHtml. */
export function html(strings, ...values) {
  let out = strings[0];
  for (let i = 0; i < values.length; i++) out += render(values[i]) + strings[i + 1];
  return new SafeHtml(out);
}

/** Join class names, skipping falsy entries. */
export function cx(...names) {
  return names.flat().filter(Boolean).join(' ');
}

/**
 * Render an attribute map. true → bare attribute, false/null/undefined → omitted, everything else escaped.
 * Keys are validated so callers cannot inject markup through attribute names.
 */
export function attrs(map = {}) {
  let out = '';
  for (const [key, value] of Object.entries(map)) {
    if (!/^[a-zA-Z_:][-a-zA-Z0-9_:.]*$/.test(key)) throw new Error(`Invalid attribute name: ${key}`);
    if (value == null || value === false) continue;
    out += value === true ? ` ${key}` : ` ${key}="${escape(value)}"`;
  }
  return raw(out);
}

let counter = 0;
/** Deterministic-enough unique id for label/aria wiring. */
export function uid(prefix = 'nv') {
  counter += 1;
  return `${prefix}-${counter}`;
}
export function resetUid() { counter = 0; }
