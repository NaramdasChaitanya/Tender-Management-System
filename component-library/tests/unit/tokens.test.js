// Design-token checks: required variables exist and key colour pairs meet WCAG 2.1 AA contrast.
import { test, describe } from 'node:test';
import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import { fileURLToPath } from 'node:url';

const css = readFileSync(fileURLToPath(new URL('../../src/styles/tokens.css', import.meta.url)), 'utf8');
const components = readFileSync(fileURLToPath(new URL('../../src/styles/components.css', import.meta.url)), 'utf8');
const token = (name) => {
  const m = css.match(new RegExp(`--${name}:\\s*(#[0-9a-fA-F]{6})`));
  assert.ok(m, `token --${name} is defined as a hex colour`);
  return m[1];
};

function luminance(hex) {
  const [r, g, b] = [1, 3, 5].map((i) => parseInt(hex.slice(i, i + 2), 16) / 255)
    .map((c) => (c <= 0.03928 ? c / 12.92 : ((c + 0.055) / 1.055) ** 2.4));
  return 0.2126 * r + 0.7152 * g + 0.0722 * b;
}
function contrast(a, b) {
  const [l1, l2] = [luminance(a), luminance(b)].sort((x, y) => y - x);
  return (l1 + 0.05) / (l2 + 0.05);
}

describe('Design tokens', () => {
  test('TOKEN-01 the contrast helper matches known values', () => {
    assert.equal(contrast('#000000', '#ffffff').toFixed(0), '21');
    assert.equal(contrast('#777777', '#777777'), 1);
  });

  test('TOKEN-02 all documented tokens are defined', () => {
    for (const t of ['nv-brand-900', 'nv-brand-600', 'nv-accent-500', 'nv-ink', 'nv-muted', 'nv-bg', 'nv-surface',
      'nv-success', 'nv-danger', 'nv-warning', 'nv-info']) token(t);
    for (const t of ['--nv-radius:', '--nv-font:', '--nv-space-4:', '--nv-sidebar-width:']) assert.ok(css.includes(t), t);
  });

  const pairs = [
    ['body text on page background', 'nv-ink', 'nv-bg', 4.5],
    ['body text on surface', 'nv-ink', 'nv-surface', 4.5],
    ['muted text on surface', 'nv-muted', 'nv-surface', 4.5],
    ['muted text on page background', 'nv-muted', 'nv-bg', 4.5],
    ['links / primary on surface', 'nv-brand-600', 'nv-surface', 4.5],
    ['white on primary button', 'nv-surface', 'nv-brand-600', 4.5],
    ['white on sidebar', 'nv-surface', 'nv-brand-900', 4.5],
    ['accent on sidebar (active nav)', 'nv-accent-400', 'nv-brand-900', 4.5],
    ['dark text on accent button', 'nv-brand-950', 'nv-accent-500', 4.5],
    ['white on danger button', 'nv-surface', 'nv-danger', 4.5],
    ['white on warning button', 'nv-surface', 'nv-warning', 4.5],
    ['success badge text', 'nv-success', 'nv-success-bg', 4.5],
    ['danger badge text', 'nv-danger', 'nv-danger-bg', 4.5],
    ['warning badge text', 'nv-warning', 'nv-warning-bg', 4.5],
    ['info badge text', 'nv-info', 'nv-info-bg', 4.5],
    ['accent badge text', 'nv-accent-700', 'nv-accent-100', 4.5],
  ];
  for (const [name, fg, bg, min] of pairs) {
    test(`TOKEN-03 contrast ≥ ${min}:1 — ${name}`, () => {
      const ratio = contrast(token(fg), token(bg));
      assert.ok(ratio >= min, `${fg} on ${bg} is ${ratio.toFixed(2)}:1`);
    });
  }

  test('TOKEN-04 components only reference tokens that exist', () => {
    const used = new Set([...components.matchAll(/var\((--nv-[a-z0-9-]+)\)/g)].map((m) => m[1]));
    const defined = new Set([...css.matchAll(/(--nv-[a-z0-9-]+):/g)].map((m) => m[1]));
    defined.add('--nv-avatar-size'); // set inline by Avatar()
    const missing = [...used].filter((u) => !defined.has(u));
    assert.deepEqual(missing, []);
  });

  test('TOKEN-05 every component class is prefixed nv-', () => {
    const code = components.replace(/\/\*[\s\S]*?\*\//g, '');
    const classes = [...code.matchAll(/\.([a-zA-Z][\w-]*)/g)].map((m) => m[1])
      .filter((c) => !['js', 'is-active', 'is-open'].includes(c));
    const unprefixed = [...new Set(classes.filter((c) => !c.startsWith('nv-')))];
    assert.deepEqual(unprefixed, []);
  });
});
