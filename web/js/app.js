import { APP_NAME, APP_TAGLINE, APP_VERSION, SUGGESTED_BRAND_NAMES } from "./config.js";
import { CallixAuthController } from "./auth.js";
import { CallixNotificationsController } from "./notifications.js";
import { CallixCallsController } from "./calls.js";
import { CallixVoiceController } from "./voice.js";

const authCtrl = new CallixAuthController();
const notifCtrl = new CallixNotificationsController();
const voiceCtrl = new CallixVoiceController();

const state = {
  user: null,
  tab: "chats", // chats | updates | calls | settings
  filter: "ALL",
  search: "",
  theme: "dark",
  dir: "rtl",
  activeChatId: "chat_sara",
  replyTo: null,
  unsubMessages: null,
  chats: [
    { id: "chat_sara", title: "سارة المنصور", type: "DIRECT", preview: "ممتاز! جرب الرسالة الصوتية والتفريغ النصي", time: "10:42", unread: 2, pinned: true, favorite: true, online: true, color: "#0A84FF", timer: "24H" },
    { id: "chat_dev_team", title: "فريق تطوير Callix Core", type: "GROUP", preview: "@أحمد: تم تفعيل WebRTC و GitHub Pages", time: "10:15", unread: 5, pinned: true, favorite: true, online: true, color: "#7C3AED", timer: "7D" },
    { id: "chat_channel_news", title: "قناة Callix الرسمية", type: "CHANNEL", preview: "ربط الويب عبر QR أصبح أسرع بـ 3 مرات ⚡", time: "أمس", unread: 0, pinned: false, favorite: true, online: false, color: "#00B4D8", timer: "OFF" }
  ],
  messages: {
    chat_sara: [
      { id: "m1", sender: "سارة المنصور", fromMe: false, type: "TEXT", body: "أهلاً! التصميم الجديد لـ *Callix* فخم جداً، جرب _المائل_ أو ```E2EE```", status: "READ", reaction: "🔥" },
      { id: "m2", sender: "أنت", fromMe: true, type: "VOICE", body: "رسالة صوتية (0:14)", duration: 14, transcript: "كل الرسائل والمكالمات مشفرة ومزامنة مع تطبيق الأندرويد لحظياً.", status: "READ" },
      { id: "m3", sender: "سارة المنصور", fromMe: false, type: "POLL", question: "ميعاد المكالمة الجماعية؟", options: ["8 مساءً", "10 مساءً"], votes: [4, 7], status: "READ" }
    ],
    chat_dev_team: [
      { id: "m4", sender: "عمر خالد", fromMe: false, type: "TEXT", body: "@أحمد جاهز لتجربة مشاركة الشاشة على WebRTC؟", status: "READ", reaction: "⚡" }
    ],
    chat_channel_news: [
      { id: "m5", sender: "Callix Official", fromMe: false, type: "TEXT", body: "مرحباً بكم في قناة الإعلانات الرسمية! 🚀", status: "READ", reaction: "👏" }
    ]
  },
  statuses: [
    { id: "s1", author: "حالتي", text: "أجرّب Callix Web المتزامن مع الأندرويد ✨", views: 19, color: "#0A84FF" },
    { id: "s2", author: "سارة المنصور", text: "قهوة الصباح ومراجعة التصميم ☕", views: 42, color: "#7C3AED" }
  ],
  calls: [
    { id: "c1", peer: "سارة المنصور", kind: "VIDEO", dir: "OUTGOING", dur: "08:05", time: "اليوم 10:12" },
    { id: "c2", peer: "فريق Callix Core", kind: "GROUP_VIDEO", dir: "INCOMING", dur: "30:20", time: "أمس 08:30" }
  ]
};

const callsCtrl = new CallixCallsController((callState) => renderCallUI(callState));

function formatMarkdown(text) {
  return text
    .replace(/&/g, "&amp;").replace(/</g, "&lt;")
    .replace(/```(.*?)```/g, "<code style='background:rgba(0,0,0,0.25);padding:2px 6px;border-radius:6px'>$1</code>")
    .replace(/\*(.*?)\*/g, "<b>$1</b>")
    .replace(/_(.*?)_/g, "<i>$1</i>")
    .replace(/~(.*?)~/g, "<s>$1</s>")
    .replace(/(@\S+)/g, "<span style='color:#38BDF8;font-weight:700'>$1</span>");
}

function el(id) { return document.getElementById(id); }

async function bootstrap() {
  document.title = `${APP_NAME} — ${APP_TAGLINE}`;
  el("brand-title-auth").textContent = APP_NAME;
  await authCtrl.init();
  await notifCtrl.registerServiceWorker();

  authCtrl.onAuthChange((user) => {
    state.user = user;
    if (user) {
      el("auth-overlay").classList.add("hidden");
      if (notifCtrl.needsPermissionPrompt()) {
        el("notif-prompt-modal").classList.remove("hidden");
      }
      if (authCtrl.firebaseReady && authCtrl.db) {
        attachFirestoreSync(user.uid);
      }
      renderAll();
    } else {
      el("auth-overlay").classList.remove("hidden");
    }
  });

  bindEvents();
  renderAll();
}

function attachFirestoreSync(uid) {
  try {
    authCtrl.db.collection("users").doc(uid).collection("chats").onSnapshot((snap) => {
      if (snap.empty) return;
      state.chats = snap.docs.map((d) => {
        const data = d.data();
        return {
          id: d.id,
          title: data.title,
          type: data.chatType || "DIRECT",
          preview: data.lastMessagePreview || "",
          time: data.lastMessageTimeLabel || "",
          unread: data.unreadCount || 0,
          pinned: !!data.pinned,
          favorite: !!data.favorite,
          online: !!data.online,
          color: "#0A84FF",
          timer: data.disappearingTimer || "OFF"
        };
      });
      attachMessagesSync(uid, state.activeChatId);
      renderAll();
    });
  } catch (e) {
    console.warn("Firestore sync listener skipped:", e.message);
  }
}

function attachMessagesSync(uid, chatId) {
  if (!authCtrl.firebaseReady || !authCtrl.db || !uid || !chatId) return;
  if (state.unsubMessages) state.unsubMessages();
  try {
    state.unsubMessages = authCtrl.db
      .collection("users").doc(uid)
      .collection("chats").doc(chatId)
      .collection("messages")
      .orderBy("createdAt", "asc")
      .onSnapshot((snap) => {
        if (snap.empty) return;
        state.messages[chatId] = snap.docs.map((d) => {
          const m = d.data();
          return {
            id: d.id,
            sender: m.senderName || "",
            fromMe: !!m.fromMe,
            type: m.msgType || "TEXT",
            body: m.body || "",
            duration: m.voiceDurationSec || 0,
            transcript: m.voiceTranscript || "",
            question: m.pollQuestion || "",
            options: m.pollOptions || [],
            votes: m.pollVotes || [],
            status: m.readStatus || "READ",
            reaction: m.reactionEmoji || ""
          };
        });
        renderChatPane();
      });
  } catch (e) {
    console.warn("Messages sync listener skipped:", e.message);
  }
}

function renderAll() {
  const unreadTotal = state.chats.reduce((acc, c) => acc + (c.unread || 0), 0);
  notifCtrl.updateBadgeCount(unreadTotal);
  renderListPane();
  renderChatPane();
}

function renderListPane() {
  const container = el("list-items");
  container.innerHTML = "";

  if (state.tab === "chats") {
    const filtered = state.chats.filter((c) => {
      const mFilter = state.filter === "ALL" || (state.filter === "UNREAD" && c.unread > 0) || (state.filter === "FAVORITES" && c.favorite) || (state.filter === "GROUPS" && c.type === "GROUP");
      const mSearch = !state.search || c.title.includes(state.search) || c.preview.includes(state.search);
      return mFilter && mSearch;
    });
    if (!filtered.length) {
      container.innerHTML = `<div style="text-align:center;padding:40px;color:var(--muted)">لا توجد محادثات مطابقة 🌿</div>`;
      return;
    }
    filtered.forEach((chat) => {
      const card = document.createElement("div");
      card.className = `chat-card ${state.activeChatId === chat.id ? "active" : ""}`;
      card.innerHTML = `
        <div class="avatar" style="background:${chat.color}">${chat.title[0]}${chat.online ? '<span class="online-dot"></span>' : ""}</div>
        <div style="flex:1;min-width:0">
          <div style="display:flex;justify-content:space-between;align-items:center">
            <strong style="white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${chat.title}</strong>
            <span style="font-size:11px;color:var(--muted)">${chat.time}</span>
          </div>
          <div style="display:flex;justify-content:space-between;align-items:center;margin-top:4px">
            <span style="font-size:13px;color:var(--muted);white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${chat.preview}</span>
            ${chat.unread > 0 ? `<span class="badge">${chat.unread}</span>` : ""}
          </div>
        </div>
      `;
      card.onclick = () => {
        state.activeChatId = chat.id;
        chat.unread = 0;
        if (authCtrl.firebaseReady && state.user && !state.user.isDemo) {
          attachMessagesSync(state.user.uid, chat.id);
        }
        el("chat-pane").classList.remove("mobile-hidden");
        renderAll();
      };
      container.appendChild(card);
    });
  } else if (state.tab === "updates") {
    state.statuses.forEach((st) => {
      const div = document.createElement("div");
      div.className = "chat-card";
      div.innerHTML = `<div class="avatar" style="background:${st.color}">★</div><div><strong>${st.author}</strong><div style="font-size:12.5px;color:var(--muted)">${st.text} • 👁 ${st.views}</div></div>`;
      container.appendChild(div);
    });
  } else if (state.tab === "calls") {
    const actions = document.createElement("div");
    actions.style.cssText = "display:flex;gap:8px;padding:6px 0 12px";
    actions.innerHTML = `<button class="btn btn-primary" id="btn-group-call" style="flex:1">📞 مكالمة جماعية</button><button class="btn btn-secondary" id="btn-sim-ring">🔔 تجربة واردة</button>`;
    container.appendChild(actions);
    el("btn-group-call").onclick = () => callsCtrl.startCall({ peerName: "فريق Callix (6 مشاركين)", isVideo: true, isGroup: true, participants: 6 });
    el("btn-sim-ring").onclick = () => {
      notifCtrl.notifyIncomingCall({ callerName: "سارة المنصور", isVideo: true });
      callsCtrl.triggerIncomingCall({ peerName: "سارة المنصور", isVideo: true });
    };
    state.calls.forEach((c) => {
      const div = document.createElement("div");
      div.className = "chat-card";
      div.innerHTML = `<div class="avatar" style="background:#0A84FF">📞</div><div style="flex:1"><strong>${c.peer}</strong><div style="font-size:12px;color:var(--muted)">${c.time} • ${c.dur}</div></div><button class="btn btn-secondary">اتصال</button>`;
      div.querySelector("button").onclick = () => callsCtrl.startCall({ peerName: c.peer, isVideo: c.kind.includes("VIDEO") });
      container.appendChild(div);
    });
  } else if (state.tab === "settings") {
    container.innerHTML = `
      <div style="display:flex;flex-direction:column;gap:10px;padding:6px">
        <button class="btn btn-secondary" id="btn-toggle-theme">🌓 تبديل المظهر (فاتح / داكن)</button>
        <button class="btn btn-secondary" id="btn-toggle-rtl">🌐 تبديل اللغة / RTL (${state.dir.toUpperCase()})</button>
        <button class="btn btn-secondary" id="btn-about-app">ℹ️ عن ${APP_NAME} v${APP_VERSION} والأسماء المقترحة</button>
        <button class="btn btn-danger" id="btn-logout-web">🚪 تسجيل الخروج</button>
      </div>
    `;
    el("btn-toggle-theme").onclick = () => {
      state.theme = state.theme === "dark" ? "light" : "dark";
      document.documentElement.setAttribute("data-theme", state.theme);
      el("brand-logo-img").src = state.theme === "dark" ? "./assets/logo-dark.svg" : "./assets/logo-light.svg";
    };
    el("btn-toggle-rtl").onclick = () => {
      state.dir = state.dir === "rtl" ? "ltr" : "rtl";
      document.documentElement.dir = state.dir;
      renderAll();
    };
    el("btn-about-app").onclick = () => {
      el("about-names-list").innerHTML = SUGGESTED_BRAND_NAMES.map((b) => `<li><b>${b.name}</b>: ${b.meaning}</li>`).join("");
      el("about-modal").classList.remove("hidden");
    };
    el("btn-logout-web").onclick = async () => { await authCtrl.signOut(); };
  }
}

function renderChatPane() {
  const chat = state.chats.find((c) => c.id === state.activeChatId) || state.chats[0];
  if (!chat) return;
  el("active-chat-title").textContent = chat.title;
  el("active-chat-sub").textContent = chat.online ? "متصل الآن • تشفير طرف لطرف 🔒" : `مؤقت: ${chat.timer} • E2EE 🔒`;

  const msgsEl = el("messages-area");
  msgsEl.innerHTML = "";
  const list = state.messages[chat.id] || [];
  list.forEach((m) => {
    const div = document.createElement("div");
    div.className = `bubble ${m.fromMe ? "me" : "them"}`;
    if (m.type === "VOICE") {
      div.innerHTML = `
        <div style="display:flex;align-items:center;gap:10px">
          <button class="btn btn-secondary voice-play" style="padding:6px 10px">▶</button>
          <span>🎙 ${m.body}</span>
          <button class="btn btn-secondary voice-speed" style="padding:4px 8px;font-size:11px">1x</button>
        </div>
        <div style="font-size:11.5px;opacity:0.85;margin-top:6px">${m.transcript || ""}</div>
      `;
      let spd = 1;
      div.querySelector(".voice-speed").onclick = (e) => {
        spd = spd === 1 ? 1.5 : spd === 1.5 ? 2 : 1;
        e.target.textContent = `${spd}x`;
      };
      div.querySelector(".voice-play").onclick = () => {
        if (m.audioUrl) { const a = new Audio(m.audioUrl); a.playbackRate = spd; a.play(); }
        else notifCtrl.playTone("Pulse Chime");
      };
    } else if (m.type === "POLL") {
      const total = (m.votes || []).reduce((a, b) => a + b, 0) || 1;
      div.innerHTML = `<strong>📊 ${m.question}</strong>` + m.options.map((opt, idx) => `
        <div class="poll-opt" data-idx="${idx}" style="margin-top:6px;padding:7px 10px;border-radius:10px;background:rgba(255,255,255,0.12);cursor:pointer;display:flex;justify-content:space-between">
          <span>${opt}</span><b>${m.votes[idx]} (${Math.round((m.votes[idx] / total) * 100)}%)</b>
        </div>
      `).join("");
      div.querySelectorAll(".poll-opt").forEach((optEl) => {
        optEl.onclick = () => { m.votes[Number(optEl.dataset.idx)]++; renderChatPane(); };
      });
    } else {
      div.innerHTML = `<div>${formatMarkdown(m.body)}</div>`;
    }
    if (m.reaction) div.innerHTML += `<div style="font-size:13px;margin-top:4px">${m.reaction}</div>`;
    msgsEl.appendChild(div);
  });
  msgsEl.scrollTop = msgsEl.scrollHeight;
}

async function persistMessageToCloud(chatId, msgPayload, previewText) {
  if (!authCtrl.firebaseReady || !authCtrl.db || !state.user || state.user.isDemo) return;
  try {
    const uid = state.user.uid;
    const serverTs = window.firebase.firestore.FieldValue.serverTimestamp();
    const chatRef = authCtrl.db.collection("users").doc(uid).collection("chats").doc(chatId);
    const msgId = `msg_${Date.now()}`;
    await chatRef.collection("messages").doc(msgId).set({
      userId: uid,
      chatId,
      senderName: state.user.displayName || "أنت",
      fromMe: true,
      msgType: msgPayload.type,
      body: msgPayload.body,
      readStatus: "SENT",
      starred: false,
      pinned: false,
      forwarded: false,
      viewOnce: false,
      viewOnceOpened: false,
      edited: false,
      deletedForEveryone: false,
      voiceDurationSec: msgPayload.duration || 0,
      voiceTranscript: msgPayload.transcript || "",
      createdAt: serverTs,
      updatedAt: serverTs
    });
    await chatRef.update({
      lastMessagePreview: previewText.slice(0, 300),
      lastMessageTimeLabel: "الآن",
      updatedAt: serverTs
    });
  } catch (e) {
    console.warn("Cloud message persist skipped:", e.message);
  }
}

function sendCurrentMessage() {
  const input = el("msg-input");
  const text = input.value.trim();
  if (!text) return;
  input.value = "";
  const chat = state.chats.find((c) => c.id === state.activeChatId);
  if (!chat) return;
  const msg = { id: `m_${Date.now()}`, sender: "أنت", fromMe: true, type: "TEXT", body: text, status: "READ" };
  state.messages[chat.id] = state.messages[chat.id] || [];
  state.messages[chat.id].push(msg);
  chat.preview = text;
  chat.time = "الآن";
  persistMessageToCloud(chat.id, msg, text);
  notifCtrl.playTone("send");
  renderAll();
}

function renderCallUI(cs) {
  const overlay = el("call-overlay");
  const pip = el("call-pip");
  if (!cs.active) {
    overlay.classList.add("hidden");
    pip.classList.add("hidden");
    return;
  }
  if (cs.minimizedPip) {
    overlay.classList.add("hidden");
    pip.classList.remove("hidden");
    el("pip-label").textContent = `${cs.peerName} • ${String(Math.floor(cs.elapsedSec / 60)).padStart(2, "0")}:${String(cs.elapsedSec % 60).padStart(2, "0")}`;
  } else {
    pip.classList.add("hidden");
    overlay.classList.remove("hidden");
    el("call-peer-name").textContent = cs.peerName;
    el("call-status-text").textContent = cs.incoming
      ? `مكالمة ${cs.isVideo ? "فيديو" : "صوتية"} واردة...`
      : cs.phase === "CONNECTED"
        ? `${String(Math.floor(cs.elapsedSec / 60)).padStart(2, "0")}:${String(cs.elapsedSec % 60).padStart(2, "0")} • ${cs.quality} (${cs.participants}/32)`
        : "جاري الاتصال عبر WebRTC...";
    el("incoming-actions").classList.toggle("hidden", !cs.incoming);
    el("active-actions").classList.toggle("hidden", cs.incoming);
  }
}

function bindEvents() {
  document.querySelectorAll(".rail-btn").forEach((btn) => {
    btn.onclick = () => {
      document.querySelectorAll(".rail-btn").forEach((b) => b.classList.remove("active"));
      btn.classList.add("active");
      state.tab = btn.dataset.tab;
      renderListPane();
    };
  });

  document.querySelectorAll(".pill").forEach((p) => {
    p.onclick = () => {
      document.querySelectorAll(".pill").forEach((x) => x.classList.remove("active"));
      p.classList.add("active");
      state.filter = p.dataset.filter;
      renderListPane();
    };
  });

  el("search-input").oninput = (e) => { state.search = e.target.value; renderListPane(); };
  el("btn-send").onclick = sendCurrentMessage;
  el("msg-input").onkeydown = (e) => { if (e.key === "Enter" && !e.shiftKey) { e.preventDefault(); sendCurrentMessage(); } };

  // Keyboard shortcuts: Ctrl+K search, Esc close modals
  window.addEventListener("keydown", (e) => {
    if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === "k") {
      e.preventDefault();
      el("search-input").focus();
    } else if (e.key === "Escape") {
      el("about-modal").classList.add("hidden");
      el("notif-prompt-modal").classList.add("hidden");
    }
  });

  // Auth handlers
  el("btn-google-login").onclick = async () => {
    try { await authCtrl.signInWithGoogle(); } catch (err) { el("auth-error").textContent = err.message; }
  };
  el("btn-demo-login").onclick = () => {
    authCtrl.signInDemo("أحمد السعيد", "ahmed@callix.app");
    el("auth-overlay").classList.add("hidden");
    renderAll();
  };
  el("btn-email-login").onclick = async () => {
    try {
      await authCtrl.signInWithEmail(el("auth-email").value, el("auth-pass").value);
    } catch (err) { el("auth-error").textContent = err.message; }
  };

  // Voice recording
  el("btn-voice").onclick = async () => {
    if (!voiceCtrl.isRecording) {
      el("btn-voice").textContent = "⏹ إرسال الصوت";
      await voiceCtrl.startRecording((s) => { el("msg-input").placeholder = `جاري التسجيل... 0:${String(s).padStart(2, "0")}`; });
    } else {
      el("btn-voice").textContent = "🎙";
      el("msg-input").placeholder = "اكتب رسالة مشفرة (*عريض* _مائل_)...";
      const note = voiceCtrl.stopAndBuildVoiceNote();
      const chat = state.chats.find((c) => c.id === state.activeChatId);
      const voiceMsg = {
        id: `v_${Date.now()}`, sender: "أنت", fromMe: true, type: "VOICE",
        body: `رسالة صوتية (0:${String(note.durationSec).padStart(2, "0")})`,
        duration: note.durationSec, transcript: note.transcript, audioUrl: note.audioUrl
      };
      state.messages[chat.id] = state.messages[chat.id] || [];
      state.messages[chat.id].push(voiceMsg);
      persistMessageToCloud(chat.id, voiceMsg, "🎙 رسالة صوتية");
      notifCtrl.playTone("send");
      renderAll();
    }
  };

  // Calls & PiP controls
  el("btn-call-voice").onclick = () => callsCtrl.startCall({ peerName: el("active-chat-title").textContent, isVideo: false });
  el("btn-call-video").onclick = () => callsCtrl.startCall({ peerName: el("active-chat-title").textContent, isVideo: true });
  el("btn-accept-call").onclick = () => callsCtrl.acceptIncoming();
  el("btn-decline-call").onclick = () => callsCtrl.endCall();
  el("btn-end-call").onclick = () => callsCtrl.endCall();
  el("btn-call-mute").onclick = () => callsCtrl.toggleMute();
  el("btn-call-cam").onclick = () => callsCtrl.toggleCamera();
  el("btn-call-share").onclick = () => callsCtrl.toggleScreenShare();
  el("btn-call-add").onclick = () => callsCtrl.addParticipant();
  el("btn-call-pip").onclick = () => callsCtrl.togglePip(true);
  el("call-pip").onclick = () => callsCtrl.togglePip(false);
  el("btn-mobile-back").onclick = () => el("chat-pane").classList.add("mobile-hidden");

  // Notifications & About modals
  el("btn-allow-notif").onclick = async () => {
    el("notif-prompt-modal").classList.add("hidden");
    await notifCtrl.requestPermission(authCtrl.app);
  };
  el("btn-skip-notif").onclick = () => el("notif-prompt-modal").classList.add("hidden");
  el("btn-close-about").onclick = () => el("about-modal").classList.add("hidden");
}

bootstrap();
