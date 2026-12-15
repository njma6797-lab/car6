import { APP_NAME, FIREBASE_CONFIG } from "./config.js";

export function translateAuthErrorAr(code) {
  const map = {
    "auth/wrong-password": "كلمة المرور غير صحيحة. يرجى المحاولة مرة أخرى.",
    "auth/user-not-found": "لا يوجد حساب مسجل بهذا البريد الإلكتروني.",
    "auth/invalid-email": "صيغة البريد الإلكتروني غير صالحة.",
    "auth/email-already-in-use": "هذا البريد الإلكتروني مستخدم بالفعل.",
    "auth/weak-password": "كلمة المرور ضعيفة، يجب أن تكون 6 أحرف على الأقل.",
    "auth/network-request-failed": "الاتصال بالإنترنت ضعيف أو منقطع.",
    "auth/popup-closed-by-user": "تم إغلاق نافذة تسجيل الدخول قبل الإتمام.",
    "auth/invalid-verification-code": "رمز التحقق OTP غير صحيح.",
    "auth/too-many-requests": "محاولات كثيرة متتالية. انتظر قليلاً ثم أعد المحاولة."
  };
  return map[code] || `تعذر إتمام تسجيل الدخول (${code || "خطأ غير متوقع"}).`;
}

export class CallixAuthController {
  constructor() {
    this.app = null;
    this.auth = null;
    this.db = null;
    this.firebaseReady = false;
  }

  async init() {
    if (!FIREBASE_CONFIG.apiKey || !FIREBASE_CONFIG.appId || typeof window.firebase === "undefined") {
      this.firebaseReady = false;
      return false;
    }
    try {
      this.app = window.firebase.apps.length
        ? window.firebase.app()
        : window.firebase.initializeApp(FIREBASE_CONFIG);
      this.auth = window.firebase.auth();
      await this.auth.setPersistence(window.firebase.auth.Auth.Persistence.LOCAL);
      this.db = this.app.firestore(FIREBASE_CONFIG.databaseId);
      this.firebaseReady = true;
      return true;
    } catch (err) {
      console.warn("Firebase Web init fallback to local demo mode:", err);
      this.firebaseReady = false;
      return false;
    }
  }

  onAuthChange(cb) {
    if (!this.firebaseReady || !this.auth) {
      const saved = localStorage.getItem("callix_demo_user");
      cb(saved ? JSON.parse(saved) : null);
      return () => {};
    }
    return this.auth.onAuthStateChanged(cb);
  }

  async signInWithGoogle() {
    if (!this.firebaseReady) return this.signInDemo("أحمد السعيد", "ahmed@callix.app");
    try {
      const provider = new window.firebase.auth.GoogleAuthProvider();
      const res = await this.auth.signInWithPopup(provider);
      return { user: res.user, isNew: res.additionalUserInfo?.isNewUser || false };
    } catch (err) {
      throw new Error(translateAuthErrorAr(err.code));
    }
  }

  async signInWithEmail(email, password, createNew = false) {
    if (!this.firebaseReady) return this.signInDemo(email.split("@")[0], email);
    try {
      const res = createNew
        ? await this.auth.createUserWithEmailAndPassword(email, password)
        : await this.auth.signInWithEmailAndPassword(email, password);
      return { user: res.user, isNew: createNew };
    } catch (err) {
      throw new Error(translateAuthErrorAr(err.code));
    }
  }

  async requestPhoneOtp(phoneNumber, recaptchaContainerId) {
    if (!this.firebaseReady) {
      return { confirm: async (code) => (code === "123456" ? this.signInDemo("مستخدم الهاتف", phoneNumber) : Promise.reject(new Error("رمز OTP التجريبي هو 123456"))) };
    }
    try {
      const verifier = new window.firebase.auth.RecaptchaVerifier(recaptchaContainerId, { size: "invisible" });
      return await this.auth.signInWithPhoneNumber(phoneNumber, verifier);
    } catch (err) {
      throw new Error(translateAuthErrorAr(err.code));
    }
  }

  async linkGoogleToCurrentAccount() {
    if (!this.firebaseReady || !this.auth.currentUser) return false;
    const provider = new window.firebase.auth.GoogleAuthProvider();
    await this.auth.currentUser.linkWithPopup(provider);
    return true;
  }

  signInDemo(displayName, identifier) {
    const user = {
      uid: "local_callix_demo_user",
      displayName: displayName || `مستخدم ${APP_NAME}`,
      email: identifier || "demo@callix.app",
      isDemo: true
    };
    localStorage.setItem("callix_demo_user", JSON.stringify(user));
    return { user, isNew: true };
  }

  async signOut() {
    localStorage.removeItem("callix_demo_user");
    if (this.firebaseReady && this.auth) {
      await this.auth.signOut();
    }
  }
}
