import { APP_NAME, FIREBASE_CONFIG } from "./config.js";

export class CallixNotificationsController {
  constructor() {
    this.unreadCount = 0;
    this.dndMode = "OFF"; // OFF, 1H, 8H, ALWAYS
    this.prefs = {
      messages: true,
      groups: true,
      calls: true,
      status: true,
      reactions: true,
      soundPreset: "Pulse Chime",
      mutedUntil: 0
    };
    this.swReg = null;
  }

  async registerServiceWorker() {
    if ("serviceWorker" in navigator) {
      try {
        this.swReg = await navigator.serviceWorker.register("./firebase-messaging-sw.js");
      } catch (e) {
        console.warn("SW registration skipped:", e.message);
      }
    }
  }

  needsPermissionPrompt() {
    return "Notification" in window && Notification.permission === "default";
  }

  async requestPermission(firebaseApp = null) {
    if (!("Notification" in window)) return "unsupported";
    const result = await Notification.requestPermission();
    if (result === "granted" && firebaseApp && FIREBASE_CONFIG.vapidKey && window.firebase?.messaging) {
      try {
        const messaging = firebaseApp.messaging();
        const token = await messaging.getToken({
          vapidKey: FIREBASE_CONFIG.vapidKey,
          serviceWorkerRegistration: this.swReg
        });
        return { permission: result, fcmToken: token };
      } catch (err) {
        console.warn("FCM token unavailable:", err.message);
      }
    }
    return { permission: result, fcmToken: null };
  }

  updateBadgeCount(count) {
    this.unreadCount = count;
    document.title = count > 0 ? `(${count}) ${APP_NAME} — Call. Video. Protect.` : `${APP_NAME} — Call. Video. Protect.`;
    if (navigator.setAppBadge) {
      if (count > 0) navigator.setAppBadge(count).catch(() => {});
      else navigator.clearAppBadge().catch(() => {});
    }
  }

  muteFor(hours) {
    this.prefs.mutedUntil = hours === Infinity ? Infinity : Date.now() + hours * 3600 * 1000;
  }

  isMuted() {
    if (this.dndMode !== "OFF") return true;
    return Date.now() < this.prefs.mutedUntil;
  }

  playTone(kind = "message") {
    if (this.isMuted()) return;
    try {
      const ctx = new (window.AudioContext || window.webkitAudioContext)();
      const osc = ctx.createOscillator();
      const gain = ctx.createGain();
      osc.type = "sine";
      const freqMap = {
        send: 660,
        receive: 520,
        ring: 440,
        "Pulse Chime": 587,
        "Crystal Drop": 784,
        "Soft Glass": 494
      };
      osc.frequency.setValueAtTime(freqMap[kind] || freqMap[this.prefs.soundPreset] || 587, ctx.currentTime);
      gain.gain.setValueAtTime(0.08, ctx.currentTime);
      gain.gain.exponentialRampToValueAtTime(0.001, ctx.currentTime + 0.18);
      osc.connect(gain);
      gain.connect(ctx.destination);
      osc.start();
      osc.stop(ctx.currentTime + 0.19);
    } catch {
      // AudioContext blocked prior to user interaction
    }
  }

  notifyMessage({ senderName, preview, category = "messages", chatId = "general" }) {
    if (this.isMuted() || !this.prefs[category]) return;
    this.playTone("receive");
    if ("Notification" in window && Notification.permission === "granted") {
      if (this.swReg && this.swReg.showNotification) {
        this.swReg.showNotification(senderName, {
          body: preview,
          icon: "./assets/icon-192.png",
          tag: `callix-${chatId}`,
          actions: [{ action: "quick_reply", title: "رد سريع" }],
          data: { chatId, senderName }
        }).catch(() => new Notification(senderName, { body: preview, icon: "./assets/icon-192.png" }));
      } else {
        new Notification(senderName, { body: preview, icon: "./assets/icon-192.png" });
      }
    }
  }

  notifyIncomingCall({ callerName, isVideo }) {
    if (!this.prefs.calls) return;
    if ("Notification" in window && Notification.permission === "granted" && this.swReg?.showNotification) {
      this.swReg.showNotification(`مكالمة ${isVideo ? "فيديو" : "صوتية"} واردة`, {
        body: callerName,
        icon: "./assets/icon-192.png",
        requireInteraction: true,
        actions: [
          { action: "accept_call", title: "رد" },
          { action: "decline_call", title: "رفض" }
        ]
      }).catch(() => {});
    }
  }
}
