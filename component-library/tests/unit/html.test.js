import { test, describe } from 'node:test';
import assert from 'node:assert/strict';
import { html, raw, escape, render, cx, attrs, SafeHtml } from '../../src/html.js';

describe('html core', () => {
  test('HTML-01 escape() neutralises every HTML-significant character', () => {
    assert.equal(escape(`<a href="x" onclick='y'>&\``), '&lt;a href=&quot;x&quot; onclick=&#39;y&#39;&gt;&amp;&#96;');
  });

  test('HTML-02 interpolated strings are escaped', () => {
    const out = html`<p>${'<script>alert(1)</script>'}</p>`;
    assert.ok(out instanceof SafeHtml);
    assert.equal(String(out), '<p>&lt;script&gt;alert(1)&lt;/script&gt;</p>');
  });

  test('HTML-03 nested SafeHtml is not double-escaped', () => {
    const inner = html`<b>${'a & b'}</b>`;
    assert.equal(String(html`<p>${inner}</p>`), '<p><b>a &amp; b</b></p>');
  });

  test('HTML-04 arrays are joined and null/false/undefined render as nothing', () => {
    assert.equal(String(html`${['a', html`<i>b</i>`, null, false, undefined, 0]}`), 'a<i>b</i>0');
  });

  test('HTML-05 raw() passes markup through unchanged', () => {
    assert.equal(String(html`${raw('<hr>')}`), '<hr>');
    assert.equal(render(raw(null)), '');
  });

  test('HTML-06 cx() joins truthy class names, flattening arrays', () => {
    assert.equal(cx('a', false, null, ['b', '', 'c']), 'a b c');
  });

  test('HTML-07 attrs() renders booleans, skips empties and escapes values', () => {
    assert.equal(String(attrs({ id: 'x', disabled: true, hidden: false, title: null, 'data-v': '"q"' })),
      ' id="x" disabled data-v="&quot;q&quot;"');
  });

  test('HTML-08 attrs() rejects attribute names that could inject markup', () => {
    assert.throws(() => attrs({ 'onload="x" a': 1 }), /Invalid attribute name/);
    assert.throws(() => attrs({ '><script>': 1 }), /Invalid attribute name/);
  });
});
