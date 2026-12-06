const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');

function createServiceWorker(fetchImpl, initialEntries = new Map()) {
  const baseUrl = 'https://example.test/myquietwave/';
  const listeners = new Map();
  const cacheEntries = new Map(initialEntries);
  const cache = {
    async addAll(paths) {
      for (const item of paths) {
        cacheEntries.set(new URL(item, baseUrl).href, new Response(`cached:${item}`));
      }
    },
    async match(request) {
      const key = typeof request === 'string' || request instanceof URL
        ? new URL(request, baseUrl).href
        : request.url;
      return cacheEntries.get(key) || null;
    },
    async put(request, response) {
      cacheEntries.set(typeof request === 'string' ? request : request.url, response);
    },
  };
  const self = {
    location: new URL(`${baseUrl}sw.js`),
    clients: { claim: async () => {} },
    addEventListener: (type, listener) => listeners.set(type, listener),
    skipWaiting: async () => {},
  };
  const caches = {
    open: async () => cache,
    match: request => cache.match(request),
    keys: async () => [],
    delete: async () => true,
  };
  const context = vm.createContext({ URL, Response, Promise, fetch: fetchImpl, self, caches });
  const source = fs.readFileSync(path.join(__dirname, '..', 'sw.js'), 'utf8');
  vm.runInContext(source, context);
  return { listeners, cacheEntries, baseUrl };
}

test('pre-caches the page shell and its offline status script', async () => {
  const { listeners, cacheEntries } = createServiceWorker(async () => new Response('online'));
  let installPromise;
  listeners.get('install')({ waitUntil: promise => { installPromise = promise; } });
  await installPromise;

  assert.ok(cacheEntries.has('https://example.test/myquietwave/index.html'));
  assert.ok(cacheEntries.has('https://example.test/myquietwave/dist/offline.js'));
});

test('serves the cached page when an offline navigation fails', async () => {
  const baseUrl = 'https://example.test/myquietwave/';
  const cachedPage = new Response('cached page');
  const initialEntries = new Map([[`${baseUrl}index.html`, cachedPage]]);
  const { listeners } = createServiceWorker(async () => { throw new Error('offline'); }, initialEntries);
  let navigationResponse;
  listeners.get('fetch')({
    request: { url: baseUrl, method: 'GET', mode: 'navigate' },
    respondWith: promise => { navigationResponse = promise; },
  });

  assert.equal(await (await navigationResponse).text(), 'cached page');
});
