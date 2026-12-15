// Firebase Cloud Messaging Background Service Worker for Callix Web
importScripts("https://www.gstatic.com/firebasejs/10.14.1/firebase-app-compat.js");
importScripts("https://www.gstatic.com/firebasejs/10.14.1/firebase-messaging-compat.js");

self.addEventListener("install", () => self.skipWaiting());
self.addEventListener("activate", (e) => e.waitUntil(self.clients.claim()));

self.addEventListener("push", (event) => {
  const payload = event.data ? event.data.json() : {};
  const data = payload.data || {};
  const isCall = data.type === "incoming_call";
  const title = payload.notification?.title || data.senderName || "Callix";
  const options = {
    body: payload.notification?.body || data.preview || "رسالة جديدة مشفرة",
    icon: "./assets/icon-192.png",
    badge: "./assets/favicon-32.png",
    tag: isCall ? "callix-call" : `callix-msg-${data.chatId || "general"}`,
    requireInteraction: isCall,
    actions: isCall
      ? [
          { action: "accept_call", title: "رد" },
          { action: "decline_call", title: "رفض" }
        ]
      : [{ action: "quick_reply", title: "رد سريع" }],
    data
  };
  event.waitUntil(self.registration.showNotification(title, options));
});

self.addEventListener("notificationclick", (event) => {
  event.notification.close();
  const action = event.action || "open";
  event.waitUntil(
    self.clients.matchAll({ type: "window", includeUncontrolled: true }).then((clients) => {
      if (clients.length > 0) {
        clients[0].focus();
        clients[0].postMessage({ type: "NOTIFICATION_ACTION", action, data: event.notification.data });
      } else {
        self.clients.openWindow("./index.html");
      }
    })
  );
});
