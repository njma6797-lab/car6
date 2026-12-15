export class CallixVoiceController {
  constructor() {
    this.mediaRecorder = null;
    this.chunks = [];
    this.isRecording = false;
    this.locked = false;
    this.startTime = 0;
    this.recognition = null;
    this.liveTranscript = "";
    this.soundEffectsEnabled = true;
  }

  async startRecording(onTick) {
    this.chunks = [];
    this.liveTranscript = "";
    this.isRecording = true;
    this.locked = false;
    this.startTime = Date.now();

    try {
      if (navigator.mediaDevices?.getUserMedia && window.MediaRecorder) {
        const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
        const mimeType = MediaRecorder.isTypeSupported("audio/webm;codecs=opus") ? "audio/webm;codecs=opus" : "audio/webm";
        this.mediaRecorder = new MediaRecorder(stream, { mimeType, audioBitsPerSecond: 24000 });
        this.mediaRecorder.ondataavailable = (e) => { if (e.data.size > 0) this.chunks.push(e.data); };
        this.mediaRecorder.start(200);
      }
    } catch {
      // Fallback gracefully if mic permission is denied in preview
    }

    const SpeechRec = window.SpeechRecognition || window.webkitSpeechRecognition;
    if (SpeechRec) {
      try {
        this.recognition = new SpeechRec();
        this.recognition.lang = "ar-EG";
        this.recognition.continuous = true;
        this.recognition.onresult = (event) => {
          const text = Array.from(event.results).map((r) => r[0].transcript).join(" ");
          this.liveTranscript = text;
        };
        this.recognition.start();
      } catch {}
    }

    this._timer = setInterval(() => {
      if (!this.isRecording) return;
      const sec = Math.floor((Date.now() - this.startTime) / 1000);
      onTick(sec);
    }, 250);
  }

  lockRecording() {
    this.locked = true;
  }

  cancelRecording() {
    this.isRecording = false;
    this.locked = false;
    clearInterval(this._timer);
    try { this.recognition?.stop(); } catch {}
    try {
      this.mediaRecorder?.stream?.getTracks().forEach((t) => t.stop());
      this.mediaRecorder?.stop();
    } catch {}
  }

  stopAndBuildVoiceNote() {
    const durationSec = Math.max(1, Math.floor((Date.now() - this.startTime) / 1000));
    const transcript = this.liveTranscript || "تفريغ نصي تلقائي: رسالة صوتية مسجلة عبر Callix Web.";
    let audioUrl = null;
    if (this.chunks.length > 0) {
      const blob = new Blob(this.chunks, { type: "audio/webm" });
      audioUrl = URL.createObjectURL(blob);
    }
    this.cancelRecording();
    return { durationSec, transcript, audioUrl };
  }
}
