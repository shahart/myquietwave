const CACHE_NAME = 'myquietwave-static-v5';
const APP_SHELL = [
  './',
  './index.html',
  './links.html',
  './links-shabbat.html',
  './styles.css',
  './candle-lighting-cities.txt',
  './Google_Play_Store_badge_EN.svg',
  './iphone-shortcut.jpeg',
  './app_details.jpeg',
  './battery_optimization.jpeg',
  './shabbat-connected.jpg',
  './shabbat-halacha.jfif',
  './dist/utils.js',
  './dist/haftarah.js',
  './dist/zmanim.js',
  './dist/date-time.js',
  './dist/radio.js',
  './dist/offline.js',
  './dist/app.js',
  './dist/calendar.js',
];

self.addEventListener('install', event => {
  event.waitUntil(
    caches.open(CACHE_NAME)
      .then(cache => cache.addAll(APP_SHELL))
      .then(() => self.skipWaiting()),
  );
});

self.addEventListener('activate', event => {
  event.waitUntil(
    caches.keys()
      .then(names => Promise.all(
        names.filter(name => name.startsWith('myquietwave-static-') && name !== CACHE_NAME)
          .map(name => caches.delete(name)),
      ))
      .then(() => self.clients.claim()),
  );
});

self.addEventListener('fetch', event => {
  const request = event.request;
  const url = new URL(request.url);

  // The online probe must reach the host, even when the page shell is cached.
  if (url.searchParams.has('__network_probe')) return;
  if (request.method !== 'GET' || url.origin !== self.location.origin) return;

  if (request.mode === 'navigate') {
    event.respondWith((async () => {
      const cache = await caches.open(CACHE_NAME);
      try {
        const response = await fetch(request);
        if (response.ok) {
          await cache.put(request, response.clone());
        }
        return response;
      } catch {
        const cachedPage = await cache.match(request);
        if (cachedPage) return cachedPage;
        const appShell = await cache.match(new URL('./index.html', self.location.href));
        return appShell || Response.error();
      }
    })());
    return;
  }

  event.respondWith((async () => {
    const cache = await caches.open(CACHE_NAME);
    const cachedResponse = await cache.match(request);
    if (cachedResponse) return cachedResponse;

    const response = await fetch(request);
    if (response.ok) {
      await cache.put(request, response.clone());
    }
    return response;
  })());
});
