import { html, attrs, cx, uid, SafeHtml } from '../html.js';

const INPUT_TYPES = ['text', 'email', 'password', 'number', 'date', 'datetime-local', 'tel', 'url', 'search', 'file',
  'select', 'textarea', 'checkbox'];

/**
 * Field({ label, name, type, value, placeholder, hint, error, required, options, id, attributes })
 * Always wires <label for> to the control and hint/error to aria-describedby.
 * options (select): ['A', 'B'] or [{ value, label }]
 */
export function Field({ label, name, type = 'text', value, placeholder, hint, error, required = false, options = [],
  id, attributes = {} } = {}) {
  if (!label) throw new Error('Field requires a label');
  if (!name) throw new Error('Field requires a name');
  if (!INPUT_TYPES.includes(type)) throw new Error(`Unsupported field type: ${type}`);
  const fid = id || uid(`f-${name}`);
  const hintId = hint ? `${fid}-hint` : null;
  const errId = error ? `${fid}-error` : null;
  const described = [hintId, errId].filter(Boolean).join(' ') || null;
  const common = { id: fid, name, required, 'aria-describedby': described, 'aria-invalid': error ? 'true' : null, ...attributes };

  let control;
  if (type === 'select') {
    const opts = options.map((o) => (typeof o === 'object' ? o : { value: o, label: o }));
    control = html`<select${attrs({ class: 'nv-input', ...common })}>${opts.map((o) =>
      html`<option${attrs({ value: o.value, selected: String(o.value) === String(value ?? '') })}>${o.label}</option>`)}</select>`;
  } else if (type === 'textarea') {
    control = html`<textarea${attrs({ class: 'nv-input', placeholder, ...common })}>${value ?? ''}</textarea>`;
  } else if (type === 'checkbox') {
    control = html`<input${attrs({ class: 'nv-check', type, checked: Boolean(value), ...common })}>`;
    return html`<div class="${cx('nv-field', 'nv-field--check', error && 'nv-field--error')}">${control}<label for="${fid}">${label}</label>${hint ? html`<span class="nv-field__hint" id="${hintId}">${hint}</span>` : ''}${error ? html`<span class="nv-field__error" id="${errId}">${error}</span>` : ''}</div>`;
  } else {
    control = html`<input${attrs({ class: 'nv-input', type, value: type === 'password' || type === 'file' ? null : value, placeholder, ...common })}>`;
  }
  return html`<div class="${cx('nv-field', error && 'nv-field--error')}"><label for="${fid}">${label}${required ? html`<span class="nv-req" aria-hidden="true"> *</span>` : ''}</label>${control}${hint ? html`<span class="nv-field__hint" id="${hintId}">${hint}</span>` : ''}${error ? html`<span class="nv-field__error" id="${errId}">${error}</span>` : ''}</div>`;
}

/**
 * Form({ action, method, fields, submit, secondary, csrf, columns, multipart })
 * fields: Field() outputs or Field option objects. `csrf` adds a hidden _csrf input.
 */
export function Form({ action = '', method = 'post', fields = [], submit, secondary, csrf, columns = 1, multipart = false } = {}) {
  const rendered = fields.map((f) => (f instanceof SafeHtml ? f : Field(f)));
  return html`<form${attrs({ class: 'nv-form', action, method, enctype: multipart ? 'multipart/form-data' : null })}>${csrf ? html`<input type="hidden" name="_csrf" value="${csrf}">` : ''}<div class="nv-grid nv-grid--${columns}">${rendered}</div><div class="nv-form__actions">${submit || ''}${secondary || ''}</div></form>`;
}
