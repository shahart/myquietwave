let offlineCheckPending = false;

function setStaticPageOffline(isOffline: boolean) {
    const status = document.getElementById('networkStatus');
    if (!status) return;
    status.textContent = isOffline
        ? 'אין חיבור לאינטרנט. הדף זמין מהמטמון; נתונים חיים והשידור דורשים חיבור.'
        : '';
    status.hidden = !isOffline;
}

async function checkStaticPageConnectivity() {
    if (offlineCheckPending) return;
    if (!navigator.onLine) {
        setStaticPageOffline(true);
        return;
    }

    offlineCheckPending = true;
    try {
        const probeUrl = new URL(`?__network_probe=${Date.now()}`, window.location.href);
        const response = await fetch(probeUrl, { method: 'HEAD', cache: 'no-store' });
        setStaticPageOffline(!response.ok);
    } catch {
        setStaticPageOffline(true);
    } finally {
        offlineCheckPending = false;
    }
}

function initOfflineSupport() {
    window.addEventListener('offline', () => setStaticPageOffline(true));
    window.addEventListener('online', checkStaticPageConnectivity);
    document.addEventListener('visibilitychange', () => {
        if (!document.hidden) checkStaticPageConnectivity();
    });

    checkStaticPageConnectivity();
    window.setInterval(checkStaticPageConnectivity, 30_000);

    if ('serviceWorker' in navigator && window.location.protocol !== 'file:') {
        navigator.serviceWorker.register('./sw.js').catch(error => {
            console.warn('Offline page caching is unavailable.', error);
        });
    }
}

initOfflineSupport();
