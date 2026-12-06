const test = require('node:test');
const assert = require('node:assert/strict');
const { createBrowserContext, loadScript } = require('./helpers/load-script');
const { createDocument } = require('./helpers/fake-dom');

function loadOfflinePage({ onLine, fetch }) {
  const document = createDocument();
  const status = document.getElementById('networkStatus');
  status.hidden = true;
  const windowListeners = new Map();
  const documentListeners = new Map();
  const context = createBrowserContext({
    document,
    navigator: { onLine },
    fetch,
    setInterval: () => 1,
  });
  context.location = { href: 'https://example.test/myquietwave/' , protocol: 'https:' };
  context.addEventListener = (type, listener) => windowListeners.set(type, listener);
  context.location = context.location;
  document.hidden = false;
  document.addEventListener = (type, listener) => documentListeners.set(type, listener);
  loadScript(context, 'js/offline.js');
  return { context, status, windowListeners, documentListeners };
}

test('shows the offline message on page load without starting radio playback', () => {
  const { status } = loadOfflinePage({ onLine: false, fetch: async () => { throw new Error('offline'); } });

  assert.equal(status.hidden, false);
  assert.match(status.textContent, /אין חיבור לאינטרנט/);
});

test('shows offline when the online probe cannot reach the site', async () => {
  const { status } = loadOfflinePage({ onLine: true, fetch: async () => { throw new Error('network unavailable'); } });
  await new Promise(resolve => setImmediate(resolve));

  assert.equal(status.hidden, false);
  assert.match(status.textContent, /אין חיבור לאינטרנט/);
});
