/**
 * DMU Student Portal – Service Worker (PWA)
 * =========================================
 * Caches only public / static assets.
 * Authenticated pages and API calls are NEVER cached.
 * Version is updated automatically with deployment date.
 */

// ---- Cache version – update the date on each deployment ----
const CACHE_VERSION = 'dmu-portal-v1.0.1-20260807';   // YYYYMMDD
const CACHE_NAME = `dmu-cache-${CACHE_VERSION}`;

// ---- Critical assets (must pre‑cache for offline) ----
const REQUIRED_ASSETS = [
  '/offline.html',
  '/css/bootstrap.min.css',
  '/js/main.js'
];

// ---- Public assets to pre‑cache (ignored if they fail individually) ----
const PRECACHE_ASSETS = [
  '/',
  '/login',
  '/forgotPassword',
  '/error',
  '/css/bootstrap.min.css',
  '/css/all.min.css',
  '/css/custom.css',
  '/css/responsive.css',
  '/css/auth.css',
  '/themes/university/theme.css',
  '/themes/dark/theme.css',
  '/js/jquery.min.js',
  '/js/bootstrap.bundle.min.js',
  '/js/chart.min.js',
  '/js/ux.js',
  '/js/main.js',
  '/js/mobile.js',
  '/js/auth.js',
  '/js/session-manager.js',
  '/js/dashboard-charts.js',
  '/images/favicon.ico',
  '/images/dmu-logo.svg',
  '/images/dmu-campus.webp',
  '/images/dmu-campus-dark.webp',
  '/manifest.json',
  '/offline.html'
];

// ---- URLs that should NEVER be cached ----
const NEVER_CACHE = [
  '/dashboard',
  '/logout',
  '/login',
  '/api/',
  '/student/',
  '/admin/',
  '/grade',
  '/attendance',
  '/enrollment',
  '/course',
  '/notification',
  '/profile',
  '/report'
];

// ======================================================================
//  INSTALL – pre‑cache critical assets, then the rest
// ======================================================================
self.addEventListener('install', (event) => {
  console.log(`[ServiceWorker] Install – caching ${PRECACHE_ASSETS.length} assets`);

  event.waitUntil(
    caches.open(CACHE_NAME)
      .then((cache) => {
        // 1. Cache REQUIRED assets – fail the install if any of them fails
        const requiredPromises = REQUIRED_ASSETS.map((url) =>
          cache.add(url).catch((err) => {
            console.error(`[ServiceWorker] Failed to cache required asset: ${url}`, err);
            throw new Error(`Required asset ${url} could not be cached`);
          })
        );

        // 2. Cache optional assets – ignore failures
        const optionalPromises = PRECACHE_ASSETS
          .filter((url) => !REQUIRED_ASSETS.includes(url))
          .map((url) =>
            cache.add(url).catch((err) => {
              console.warn(`[ServiceWorker] Failed to cache optional asset: ${url}`, err);
            })
          );

        return Promise.all([...requiredPromises, ...optionalPromises]);
      })
      .then(() => self.skipWaiting())   // activate immediately
  );
});

// ======================================================================
//  ACTIVATE – clean old caches
// ======================================================================
self.addEventListener('activate', (event) => {
  console.log('[ServiceWorker] Activate – cleaning old caches');
  event.waitUntil(
    caches.keys().then((cacheNames) =>
      Promise.all(
        cacheNames.map((cacheName) => {
          if (cacheName !== CACHE_NAME) {
            console.log(`[ServiceWorker] Deleting old cache: ${cacheName}`);
            return caches.delete(cacheName);
          }
        })
      )
    ).then(() => self.clients.claim())   // control all pages immediately
  );
});

// ======================================================================
//  FETCH – smart caching strategy
// ======================================================================
self.addEventListener('fetch', (event) => {
  const { request } = event;
  const url = request.url;

  // ---- 1. Never handle non‑GET requests ----
  if (request.method !== 'GET') return;

  // ---- 2. Never cache API calls or authenticated pages ----
  if (shouldNotCache(url)) {
    event.respondWith(fetch(request));
    return;
  }

  // ---- 3. Navigation requests – network first, then offline fallback ----
  if (request.mode === 'navigate') {
    event.respondWith(
      fetch(request)
        .catch(() => caches.match('/offline.html'))
    );
    return;
  }

  // ---- 4. Static assets – cache first, then network update ----
  if (url.match(/\.(css|js|png|jpg|webp|svg|ico|woff2?)$/)) {
    event.respondWith(
      caches.match(request).then((cachedResponse) => {
        const fetchPromise = fetch(request).then((networkResponse) => {
          if (networkResponse && networkResponse.ok) {
            const responseClone = networkResponse.clone();
            caches.open(CACHE_NAME).then((cache) => cache.put(request, responseClone));
          }
          return networkResponse;
        }).catch(() => cachedResponse);

        return cachedResponse || fetchPromise;
      })
    );
    return;
  }

  // ---- 5. Everything else – network only (do not cache) ----
  event.respondWith(fetch(request));
});

// ======================================================================
//  HELPER: decide if a URL must never be cached
// ======================================================================
function shouldNotCache(url) {
  return NEVER_CACHE.some((path) => url.includes(path));
}

// ======================================================================
//  BACKGROUND SYNC (placeholder – implement when needed)
// ======================================================================
self.addEventListener('sync', (event) => {
  if (event.tag === 'sync-requests') {
    event.waitUntil(syncPendingRequests());
  }
});

async function syncPendingRequests() {
  // TODO: Read from IndexedDB and send stored requests to server
  console.log('[ServiceWorker] Background sync triggered – no implementation yet');
}

// ======================================================================
//  PUSH NOTIFICATIONS (placeholder – implement when ready)
// ======================================================================
self.addEventListener('push', (event) => {
  let payload = {};
  try {
    payload = event.data ? event.data.json() : {};
  } catch (e) {
    payload = { title: 'DMU Portal', message: 'You have a new notification' };
  }

  const options = {
    body: payload.message || 'You have a new update',
    icon: '/images/dmu-logo.svg',
    badge: '/images/favicon.ico',
    data: { url: payload.url || '/' }
  };

  event.waitUntil(
    self.registration.showNotification(payload.title || 'DMU Portal', options)
  );
});

// Open the URL when a notification is clicked
self.addEventListener('notificationclick', (event) => {
  event.notification.close();
  const url = event.notification.data?.url || '/';
  event.waitUntil(
    clients.openWindow(url)
  );
});