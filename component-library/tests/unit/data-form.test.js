import { test, describe, beforeEach } from 'node:test';
import assert from 'node:assert/strict';
import { Card, StatTile, StatGrid, DataTable, Pagination, Field, Form, Button, Badge } from '../../src/index.js';
import { resetUid } from '../../src/html.js';

const s = String;

describe('Card', () => {
  test('CARD-01 head, subtitle, body, actions and footer', () => {
    const out = s(Card({ title: 'T', subtitle: 'S', body: 'B', actions: Button({ label: 'A' }), footer: 'F', id: 'c1' }));
    assert.match(out, /^<section class="nv-card" id="c1">/);
    assert.match(out, /<h2 class="nv-card__title">T<\/h2>/);
    assert.match(out, /nv-card__sub">S</);
    assert.match(out, /nv-card__actions"><button/);
    assert.match(out, /nv-card__foot">F</);
  });
  test('CARD-02 a body-only card has no header', () => {
    assert.doesNotMatch(s(Card({ body: 'x' })), /nv-card__head/);
  });
});

describe('StatTile and StatGrid', () => {
  test('STAT-01 numbers use the figure style, text values the smaller text style', () => {
    assert.doesNotMatch(s(StatTile({ value: 42, label: 'n' })), /value--text/);
    assert.doesNotMatch(s(StatTile({ value: '87.5%', label: 'n' })), /value--text/);
    assert.match(s(StatTile({ value: 'APPROVED', label: 'n' })), /nv-stat__value--text/);
  });
  test('STAT-02 accent validation and optional hint', () => {
    assert.match(s(StatTile({ value: 1, label: 'x', hint: 'h' })), /nv-stat__hint">h</);
    assert.throws(() => StatTile({ value: 1, label: 'x', accent: 'pink' }), /Unknown stat accent/);
  });
  test('STAT-03 grid rotates accents and sets the column count', () => {
    const out = s(StatGrid({ items: [1, 2, 3, 4, 5].map((v) => ({ value: v, label: 'x' })), columns: 4 }));
    assert.match(out, /^<div class="nv-grid nv-grid--4">/);
    assert.deepEqual([...out.matchAll(/nv-stat--(\w+)/g)].map((m) => m[1]), ['brand', 'accent', 'deep', 'muted', 'brand']);
  });
});

describe('DataTable', () => {
  const columns = [
    { key: 'ref', label: 'Ref', mono: true, nowrap: true },
    { key: 'name', label: 'Name' },
    { key: 'status', label: 'Status', render: (r) => Badge({ label: r.status }) },
    { key: 'amount', label: 'Amount', align: 'right' },
  ];
  test('TABLE-01 renders header and rows, cell classes and custom renderers', () => {
    const out = s(DataTable({ columns, rows: [{ ref: 'R1', name: 'A', status: 'OK', amount: '10' }], caption: 'Things' }));
    assert.match(out, /<th scope="col" class="nv-nowrap nv-mono">Ref<\/th>/);
    assert.match(out, /<td class="nv-nowrap nv-mono">R1<\/td>/);
    assert.match(out, /<td><span class="nv-badge nv-badge--neutral">OK<\/span><\/td>/);
    assert.match(out, /<td class="nv-ta-right">10<\/td>/);
  });
  test('TABLE-02 wraps the table in a labelled, focusable scroll region with a caption', () => {
    const out = s(DataTable({ columns, rows: [], caption: 'Things' }));
    assert.match(out, /^<div class="nv-table-wrap" role="region" tabindex="0" aria-label="Things">/);
    assert.match(out, /<caption class="nv-sr-only">Things<\/caption>/);
  });
  test('TABLE-03 empty rows show an empty state spanning all columns', () => {
    const out = s(DataTable({ columns, rows: [], empty: 'Nothing found' }));
    assert.match(out, /<td colspan="4"><div class="nv-empty">/);
    assert.match(out, /Nothing found/);
  });
  test('TABLE-04 cell values are escaped', () => {
    assert.match(s(DataTable({ columns, rows: [{ name: '<b>x</b>' }] })), /&lt;b&gt;x&lt;\/b&gt;/);
  });
  test('TABLE-05 requires at least one column', () => {
    assert.throws(() => DataTable({ columns: [] }), /at least one column/);
  });
});

describe('Pagination', () => {
  test('PAGE-01 renders nothing for a single page', () => {
    assert.equal(s(Pagination({ page: 1, pages: 1 })), '');
  });
  test('PAGE-02 shows first, last, neighbours, gaps and marks the current page', () => {
    const out = s(Pagination({ page: 5, pages: 10, hrefFor: (n) => `/p/${n}` }));
    const labels = [...out.matchAll(/class="nv-page[^"]*"[^>]*>(\d+)</g)].map((m) => Number(m[1]));
    assert.deepEqual(labels, [1, 4, 5, 6, 10]);
    assert.equal((out.match(/nv-page__gap/g) || []).length, 2);
    assert.match(out, /aria-current="page">5</);
    assert.match(out, /href="\/p\/4" aria-label="Previous page"/);
    assert.match(out, /href="\/p\/6" aria-label="Next page"/);
  });
  test('PAGE-03 clamps an out-of-range page and hides prev/next at the ends', () => {
    const first = s(Pagination({ page: -3, pages: 3 }));
    assert.match(first, /aria-current="page">1</);
    assert.doesNotMatch(first, /Previous page/);
    assert.doesNotMatch(s(Pagination({ page: 99, pages: 3 })), /Next page/);
  });
});

describe('Field', () => {
  beforeEach(() => resetUid());

  test('FIELD-01 label is linked to the control and hint/error to aria-describedby', () => {
    const out = s(Field({ label: 'Email', name: 'email', type: 'email', hint: 'Work email', error: 'Required' }));
    const id = out.match(/<input[^>]*\sid="([^"]+)"/)[1];
    assert.match(out, new RegExp(`<label for="${id}">Email</label>`));
    assert.match(out, new RegExp(`aria-describedby="${id}-hint ${id}-error"`));
    assert.match(out, /aria-invalid="true"/);
    assert.match(out, /nv-field--error/);
  });
  test('FIELD-02 required fields are marked visually and with the required attribute', () => {
    const out = s(Field({ label: 'Name', name: 'n', required: true }));
    assert.match(out, /<span class="nv-req" aria-hidden="true"> \*<\/span>/);
    assert.match(out, / required/);
  });
  test('FIELD-03 select options accept strings or objects and preselect the value', () => {
    const out = s(Field({ label: 'S', name: 's', type: 'select', value: 'b', options: ['a', { value: 'b', label: 'Bee' }] }));
    assert.match(out, /<option value="a">a<\/option>/);
    assert.match(out, /<option value="b" selected>Bee<\/option>/);
  });
  test('FIELD-04 textarea keeps its value as escaped text', () => {
    assert.match(s(Field({ label: 'T', name: 't', type: 'textarea', value: '</textarea><b>' })), /&lt;\/textarea&gt;&lt;b&gt;<\/textarea>/);
  });
  test('FIELD-05 password and file inputs never echo a value', () => {
    assert.doesNotMatch(s(Field({ label: 'P', name: 'p', type: 'password', value: 'secret' })), /secret/);
    assert.doesNotMatch(s(Field({ label: 'F', name: 'f', type: 'file', value: 'c:\\x' })), /value=/);
  });
  test('FIELD-06 checkbox renders input before label and honours checked', () => {
    const out = s(Field({ label: 'Agree', name: 'a', type: 'checkbox', value: true }));
    assert.match(out, /nv-field--check"><input class="nv-check" type="checkbox" checked/);
  });
  test('FIELD-07 an explicit id is used; values are escaped', () => {
    const out = s(Field({ label: 'X', name: 'x', id: 'my-id', value: '"><script>' }));
    assert.match(out, /id="my-id"/);
    assert.match(out, /value="&quot;&gt;&lt;script&gt;"/);
  });
  test('FIELD-08 invalid definitions are rejected', () => {
    assert.throws(() => Field({ name: 'x' }), /requires a label/);
    assert.throws(() => Field({ label: 'x' }), /requires a name/);
    assert.throws(() => Field({ label: 'x', name: 'x', type: 'color' }), /Unsupported field type/);
  });
});

describe('Form', () => {
  test('FORM-01 builds fields from options, adds CSRF and actions', () => {
    const out = s(Form({ action: '/save', csrf: 'tok"en', columns: 2, fields: [{ label: 'A', name: 'a' }],
      submit: Button({ label: 'Save', type: 'submit' }) }));
    assert.match(out, /^<form class="nv-form" action="\/save" method="post">/);
    assert.match(out, /<input type="hidden" name="_csrf" value="tok&quot;en">/);
    assert.match(out, /nv-grid nv-grid--2/);
    assert.match(out, /nv-form__actions"><button class="nv-btn nv-btn--primary" type="submit">/);
  });
  test('FORM-02 accepts pre-rendered fields and multipart encoding', () => {
    const out = s(Form({ multipart: true, fields: [Field({ label: 'F', name: 'f', type: 'file' })] }));
    assert.match(out, /enctype="multipart\/form-data"/);
    assert.match(out, /type="file"/);
  });
});
