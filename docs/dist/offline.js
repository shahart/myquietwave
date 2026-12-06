let offlineCheckPending = false;
function setStaticPageOffline(isOffline) {
  const status = document.getElementById("networkStatus");
  if (!status) return;
  status.textContent = isOffline ? "\u05D0\u05D9\u05DF \u05D7\u05D9\u05D1\u05D5\u05E8 \u05DC\u05D0\u05D9\u05E0\u05D8\u05E8\u05E0\u05D8. \u05D4\u05D3\u05E3 \u05D6\u05DE\u05D9\u05DF \u05DE\u05D4\u05DE\u05D8\u05DE\u05D5\u05DF; \u05E0\u05EA\u05D5\u05E0\u05D9\u05DD \u05D7\u05D9\u05D9\u05DD \u05D5\u05D4\u05E9\u05D9\u05D3\u05D5\u05E8 \u05D3\u05D5\u05E8\u05E9\u05D9\u05DD \u05D7\u05D9\u05D1\u05D5\u05E8." : "";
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
    const response = await fetch(probeUrl, { method: "HEAD", cache: "no-store" });
    setStaticPageOffline(!response.ok);
  } catch {
    setStaticPageOffline(true);
  } finally {
    offlineCheckPending = false;
  }
}
function initOfflineSupport() {
  window.addEventListener("offline", () => setStaticPageOffline(true));
  window.addEventListener("online", checkStaticPageConnectivity);
  document.addEventListener("visibilitychange", () => {
    if (!document.hidden) checkStaticPageConnectivity();
  });
  checkStaticPageConnectivity();
  window.setInterval(checkStaticPageConnectivity, 3e4);
  if ("serviceWorker" in navigator && window.location.protocol !== "file:") {
    navigator.serviceWorker.register("./sw.js").catch((error) => {
      console.warn("Offline page caching is unavailable.", error);
    });
  }
}
initOfflineSupport();
