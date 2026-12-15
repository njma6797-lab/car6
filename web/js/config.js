// Callix Web Companion Configuration (GitHub Pages Ready)
// Change APP_NAME in one place to rebrand across the entire web app.
export const APP_NAME = "Callix";
export const APP_TAGLINE = "Call. Video. Protect.";
export const APP_VERSION = "2.4.0";

// Replace or override with your Firebase Web App config from Firebase Console > Project Settings.
// Note: Firebase Web API keys are public client identifiers (protected by Firestore Security Rules).
export const FIREBASE_CONFIG = {
  apiKey: "", // Paste your Firebase Web API key from Firebase Console
  authDomain: "gen-lang-client-0934641047.firebaseapp.com",
  projectId: "gen-lang-client-0934641047",
  storageBucket: "gen-lang-client-0934641047.firebasestorage.app",
  messagingSenderId: "946359844698",
  appId: "", // Paste your Web App ID (1:946359844698:web:...)
  databaseId: "ai-studio-android-callix-348aff2c-6a1d-4777-a19d-6aabceac4ae9",
  vapidKey: "" // Paste Web Push VAPID certificate key from Cloud Messaging tab
};

export const SOUND_PRESETS = {
  messages: ["Pulse Chime", "Crystal Drop", "Soft Glass"],
  groups: ["Aurora Ping", "Soft Echo", "Duo Bell"],
  calls: ["Callix Horizon", "Cyber Glow", "Oceanic Ring"]
};

export const SUGGESTED_BRAND_NAMES = [
  { name: "Callix", meaning: "مزيج بين المكالمة (Call) والتواصل الفوري السريع" },
  { name: "Nidaa / نداء", meaning: "نداء سريع وواضح للصوت والرسائل" },
  { name: "Wasil / واصل", meaning: "الوصل الدائم الآمن بين الأشخاص" },
  { name: "Zajil / زاجل", meaning: "الرسائل السريعة الموثوقة" },
  { name: "Nabdh / نبض", meaning: "التواصل الحي اللحظي" },
  { name: "Sada / صدى", meaning: "صدى الصوت النقي في المكالمات" },
  { name: "Qabas / قبس", meaning: "شرارة تواصل مشفرة ومضيئة" },
  { name: "Voxa / فوكسا", meaning: "يركز على نقاء الصوت والفيديو" },
  { name: "Rabt / ربط", meaning: "ربط الأجهزة والأشخاص بسهولة" },
  { name: "Hams / همس", meaning: "خصوصية وتشفير تام للمحادثات" }
];
