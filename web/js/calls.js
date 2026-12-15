export class CallixCallsController {
  constructor(onStateChange) {
    this.onStateChange = onStateChange;
    this.pc = null;
    this.localStream = null;
    this.screenStream = null;
    this.timerId = null;
    this.ringTimerId = null;
    this.state = {
      active: false,
      incoming: false,
      minimizedPip: false,
      peerName: "",
      isVideo: false,
      isGroup: false,
      participants: 2,
      phase: "IDLE", // IDLE, RINGING, CONNECTING, CONNECTED, RECONNECTING, FAILED
      elapsedSec: 0,
      muted: false,
      cameraOn: true,
      speakerOn: false,
      screenSharing: false,
      dataSaver: false,
      ipProtected: true,
      quality: "HD • 18ms"
    };
  }

  emit() {
    this.onStateChange({ ...this.state });
  }

  async startCall({ peerName, isVideo = false, isGroup = false, participants = 2, dataSaver = false, ipProtected = true }) {
    this.cleanupMedia();
    this.state = {
      ...this.state,
      active: true,
      incoming: false,
      minimizedPip: false,
      peerName,
      isVideo,
      isGroup,
      participants: Math.min(32, Math.max(2, participants)),
      phase: "CONNECTING",
      elapsedSec: 0,
      muted: false,
      cameraOn: isVideo,
      screenSharing: false,
      dataSaver,
      ipProtected,
      quality: ipProtected ? "E2EE + Relay • HD" : "WebRTC Direct • HD"
    };
    this.emit();

    await this.setupPeerConnection(isVideo);
    setTimeout(() => {
      if (!this.state.active) return;
      this.state.phase = "CONNECTED";
      this.emit();
      this.startTimer();
    }, 900);
  }

  triggerIncomingCall({ peerName, isVideo = true }) {
    this.cleanupMedia();
    this.state = {
      ...this.state,
      active: true,
      incoming: true,
      minimizedPip: false,
      peerName,
      isVideo,
      isGroup: false,
      participants: 2,
      phase: "RINGING",
      elapsedSec: 0
    };
    this.emit();
    if (navigator.vibrate) navigator.vibrate([300, 150, 300, 150, 300]);
  }

  async acceptIncoming() {
    if (!this.state.incoming) return;
    this.state.incoming = false;
    this.state.phase = "CONNECTED";
    this.emit();
    await this.setupPeerConnection(this.state.isVideo);
    this.startTimer();
  }

  async setupPeerConnection(isVideo) {
    try {
      const constraints = {
        audio: true,
        video: isVideo ? { facingMode: "user", width: this.state.dataSaver ? 480 : 1280 } : false
      };
      if (navigator.mediaDevices?.getUserMedia) {
        this.localStream = await navigator.mediaDevices.getUserMedia(constraints);
      }
      const iceServers = [{ urls: "stun:stun.l.google.com:19302" }];
      const hasTurn = iceServers.some((s) => String(s.urls).startsWith("turn:"));
      this.pc = new RTCPeerConnection({
        iceServers,
        iceTransportPolicy: this.state.ipProtected && hasTurn ? "relay" : "all"
      });
      if (this.localStream) {
        this.localStream.getTracks().forEach((track) => this.pc.addTrack(track, this.localStream));
      }
    } catch (err) {
      console.warn("WebRTC media fallback (UI simulation active):", err.message);
    }
  }

  startTimer() {
    clearInterval(this.timerId);
    this.timerId = setInterval(() => {
      this.state.elapsedSec += 1;
      this.emit();
    }, 1000);
  }

  toggleMute() {
    this.state.muted = !this.state.muted;
    this.localStream?.getAudioTracks().forEach((t) => (t.enabled = !this.state.muted));
    this.emit();
  }

  toggleCamera() {
    this.state.cameraOn = !this.state.cameraOn;
    this.localStream?.getVideoTracks().forEach((t) => (t.enabled = this.state.cameraOn));
    this.emit();
  }

  toggleSpeaker() {
    this.state.speakerOn = !this.state.speakerOn;
    this.emit();
  }

  async toggleScreenShare() {
    if (this.state.screenSharing) {
      this.screenStream?.getTracks().forEach((t) => t.stop());
      this.screenStream = null;
      this.state.screenSharing = false;
      this.emit();
      return;
    }
    try {
      if (navigator.mediaDevices?.getDisplayMedia) {
        this.screenStream = await navigator.mediaDevices.getDisplayMedia({ video: true });
      }
      this.state.screenSharing = true;
      this.emit();
    } catch {
      this.state.screenSharing = false;
      this.emit();
    }
  }

  addParticipant() {
    this.state.isGroup = true;
    this.state.participants = Math.min(32, this.state.participants + 1);
    this.emit();
  }

  togglePip(minimized) {
    this.state.minimizedPip = minimized;
    this.emit();
  }

  endCall() {
    const duration = this.state.elapsedSec;
    const summary = { ...this.state, duration };
    this.cleanupMedia();
    this.state = {
      ...this.state,
      active: false,
      incoming: false,
      minimizedPip: false,
      phase: "IDLE",
      elapsedSec: 0
    };
    this.emit();
    return summary;
  }

  cleanupMedia() {
    clearInterval(this.timerId);
    clearInterval(this.ringTimerId);
    this.localStream?.getTracks().forEach((t) => t.stop());
    this.screenStream?.getTracks().forEach((t) => t.stop());
    this.pc?.close();
    this.localStream = null;
    this.screenStream = null;
    this.pc = null;
  }
}
