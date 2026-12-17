import { test, describe } from 'node:test';
import assert from 'node:assert/strict';
import { Icon, ICONS, Logo, Button, Badge, statusTone, Avatar, Alert, EmptyState, KeyValue } from '../../src/index.js';

const s = String;
const XSS = '<img src=x onerror=alert(1)>';

describe('Icon', () => {
  test('ICON-01 every registered icon renders an svg path', () => {
    for (const name of Object.keys(ICONS)) assert.match(s(Icon({ name })), /<svg[^>]*class="nv-icon"[^>]*><path d="[^"]+"\/><\/svg>/);
  });
  test('ICON-02 decorative by default, labelled when given a label', () => {
    assert.match(s(Icon({ name: 'home' })), /aria-hidden="true"/);
    const labelled = s(Icon({ name: 'home', label: 'Home' }));
    assert.match(labelled, /role="img"/);
    assert.match(labelled, /aria-label="Home"/);
    assert.doesNotMatch(labelled, /aria-hidden/);
  });
  test('ICON-03 unknown icons fail loudly', () => {
    assert.throws(() => Icon({ name: 'nope' }), /Unknown icon/);
  });
});

describe('Logo', () => {
  test('LOGO-01 renders the mark and a two-part wordmark', () => {
    const out = s(Logo());
    assert.match(out, /class="nv-logo"/);
    assert.match(out, /<span class="nv-logo__text">Tender<b>Nova<\/b><\/span>/);
  });
  test('LOGO-02 gradient ids are unique per instance so two logos can share a page', () => {
    const ids = [s(Logo()), s(Logo())].map((o) => o.match(/id="([^"]+)-s"/)[1]);
    assert.notEqual(ids[0], ids[1]);
  });
  test('LOGO-03 mark-only logo is labelled, link logo uses <a>, text is escaped', () => {
    assert.match(s(Logo({ wordmark: false })), /aria-label="TenderNova"/);
    assert.match(s(Logo({ href: '/home' })), /^<a class="nv-logo" href="\/home">/);
    assert.match(s(Logo({ name: '<x>' })), /&lt;x&gt;/);
  });
});

describe('Button', () => {
  test('BTN-01 renders a <button type="button"> by default', () => {
    assert.equal(s(Button({ label: 'Save' })), '<button class="nv-btn nv-btn--primary" type="button"><span>Save</span></button>');
  });
  test('BTN-02 renders a link when href is set', () => {
    assert.match(s(Button({ label: 'Open', href: '/x?a=1&b=2', variant: 'ghost', size: 'sm' })),
      /^<a class="nv-btn nv-btn--ghost nv-btn--sm" href="\/x\?a=1&amp;b=2"><span>Open<\/span><\/a>$/);
  });
  test('BTN-03 disabled link drops href and is marked aria-disabled', () => {
    const out = s(Button({ label: 'Go', href: '/x', disabled: true }));
    assert.doesNotMatch(out, /href=/);
    assert.match(out, /aria-disabled="true"/);
  });
  test('BTN-04 submit, disabled, block and icons', () => {
    const out = s(Button({ label: 'Send', type: 'submit', disabled: true, block: true, icon: 'check', iconRight: 'chevronRight' }));
    assert.match(out, /type="submit" disabled/);
    assert.match(out, /nv-btn--block/);
    assert.equal((out.match(/<svg/g) || []).length, 2);
  });
  test('BTN-05 label is escaped; invalid input is rejected', () => {
    assert.match(s(Button({ label: XSS })), /&lt;img/);
    assert.throws(() => Button({}), /requires a label/);
    assert.throws(() => Button({ label: 'x', variant: 'pink' }), /Unknown button variant/);
    assert.throws(() => Button({ label: 'x', size: 'xl' }), /Unknown button size/);
  });
  test('BTN-06 extra attributes pass through and are escaped', () => {
    assert.match(s(Button({ label: 'x', attributes: { 'data-id': '"7"' } })), /data-id="&quot;7&quot;"/);
  });
});

describe('Badge and statusTone', () => {
  test('BADGE-01 tone classes and dot option', () => {
    assert.equal(s(Badge({ label: 'OK', tone: 'success' })), '<span class="nv-badge nv-badge--success">OK</span>');
    assert.match(s(Badge({ label: 'x', dot: false })), /nv-badge--plain/);
    assert.throws(() => Badge({ label: 'x', tone: 'blue' }), /Unknown badge tone/);
  });
  test('BADGE-02 statusTone maps statuses case-insensitively with a fallback', () => {
    const tone = statusTone({ PUBLISHED: 'success', DRAFT: 'neutral' }, 'info');
    assert.equal(tone('published'), 'success');
    assert.equal(tone('DRAFT'), 'neutral');
    assert.equal(tone('UNKNOWN'), 'info');
  });
});

describe('Avatar', () => {
  test('AVA-01 uses up to two initials', () => {
    assert.match(s(Avatar({ name: 'Chaitanya Naramdas' })), />CN</);
    assert.match(s(Avatar({ name: 'Akhiranandh Reddy Peddi' })), />AR</);
    assert.match(s(Avatar({ name: 'vishnu' })), />V</);
    assert.match(s(Avatar({ name: '  ' })), />\?</);
  });
  test('AVA-02 size is numeric only (no style injection)', () => {
    assert.match(s(Avatar({ name: 'A', size: '20px;background:red' })), /--nv-avatar-size:36px/);
    assert.match(s(Avatar({ name: 'A', size: 48 })), /--nv-avatar-size:48px/);
  });
});

describe('Alert', () => {
  test('ALERT-01 errors are role=alert, others role=status', () => {
    assert.match(s(Alert({ tone: 'danger', message: 'x' })), /role="alert"/);
    for (const tone of ['info', 'success', 'warning']) assert.match(s(Alert({ tone, message: 'x' })), /role="status"/);
  });
  test('ALERT-02 optional title and dismiss button', () => {
    const out = s(Alert({ title: 'Saved', message: 'Done', dismissible: true, tone: 'success' }));
    assert.match(out, /<strong class="nv-alert__title">Saved<\/strong>/);
    assert.match(out, /data-nv-dismiss aria-label="Dismiss"/);
  });
  test('ALERT-03 message is escaped and unknown tones are rejected', () => {
    assert.match(s(Alert({ message: XSS })), /&lt;img/);
    assert.throws(() => Alert({ message: 'x', tone: 'accent' }), /Unknown alert tone/);
  });
});

describe('EmptyState and KeyValue', () => {
  test('EMPTY-01 renders title, message and an action component', () => {
    const out = s(EmptyState({ title: 'None', message: 'Nothing yet', action: Button({ label: 'Add' }) }));
    assert.match(out, /nv-empty__title">None/);
    assert.match(out, /nv-empty__text">Nothing yet/);
    assert.match(out, /<button/);
  });
  test('KV-01 renders a definition list; blank values show a dash; components are kept', () => {
    const out = s(KeyValue({ items: [['A', '1'], ['B', ''], ['C', Badge({ label: 'X' })], ['D', null]] }));
    assert.match(out, /^<dl class="nv-kv"><dt>A<\/dt><dd>1<\/dd><dt>B<\/dt><dd>—<\/dd>/);
    assert.match(out, /<dd><span class="nv-badge/);
    assert.match(out, /<dt>D<\/dt><dd>—<\/dd>/);
  });
});
