/* ============================================================
   E.D.I.T.H. — Pure Cinema AI
   Extra-dimensional intelligence & tactical heuristics.
   Self-contained: zero dependencies, works fully offline.
   ============================================================ */
"use strict";

const $ = (id) => document.getElementById(id);
const STORE_KEY = "edith-state-v1";

/* ---------------- PERSISTENT STATE ---------------- */
const state = Object.assign(
  { name: "Peter", mode: "standard", facts: {}, voice: false },
  JSON.parse(localStorage.getItem(STORE_KEY) || "{}")
);
const save = () => localStorage.setItem(STORE_KEY, JSON.stringify(state));

/* ---------------- BOOT SEQUENCE ---------------- */
const BOOT_LINES = [
  ["> ESTABLISHING NEURAL LINK WITH SPIDER-VERSE SATELLITE NET…", ""],
  ["> LINK SYNCED. UPLOADING CORE NEURAL WEIGHTS…", "ok"],
  ["> DECRYPTING EDITH PROTOCOL SEGMENTS…", "ok"],
  ["> CHECKING TACTICAL DATA STREAMS…", "ok"],
  ["> INITIALIZING VOICE CORTEX MODEL…", "ok"],
  ["> CALIBRATING HUD RENDERER…", "ok"],
  ["> ALL SYSTEMS NOMINAL. WELCOME, " + state.name + ".", "ok"],
];

async function boot() {
  const log = $("boot-log"), fill = $("boot-fill"), status = $("boot-status");
  for (let i = 0; i < BOOT_LINES.length; i++) {
    const [line, cls] = BOOT_LINES[i];
    const div = document.createElement("div");
    if (cls) div.className = cls;
    div.textContent = line;
    log.appendChild(div);
    fill.style.width = Math.round(((i + 1) / BOOT_LINES.length) * 100) + "%";
    status.textContent = line.split("> ")[1].split(".")[0].toUpperCase() + "…";
    await sleep(420);
  }
  fill.style.width = "100%";
  status.textContent = "SYSTEMS ONLINE";
  await sleep(500);
  $("boot").classList.add("fade-out");
  $("app").classList.remove("hidden");
  setTimeout(() => $("boot").remove(), 800);
  greet();
}
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

/* ---------------- SMART RESPONSE ENGINE ---------------- */
/* Compact but powerful: pattern-directed rules + context,
   memory, safe math evaluation, and cinema-mode prose. */

function pick(arr) { return arr[Math.floor(Math.random() * arr.length)]; }

function encore(base) {
  // Cinema mode: wrap answers in theatrical, JARVIS-style delivery
  if (state.mode !== "cinema") return base;
  return pick([
    "With the cinematographic certainty of a well-framed shot: " + base,
    "Cutting straight to the answer, as promised: " + base,
    "In the interest of pure cinema — " + base,
  ]);
}

function respond(input) {
  const q = input.toLowerCase().trim();
  const name = state.name;

  // --- Math: safe evaluation ---
  const mathMatch = q.match(/^[\d\s+\-*/().%^a-z]*[=?]?\s*([\d\s+\-*/().%^]+)$/)
    && /[\d]/.test(q) && /[+\-*/%^]|sqrt|pow|sin|cos|tan|log|pi/.test(q);
  if (mathMatch) {
    try {
      let expr = q.replace(/[=?]/g, "").replace(/pow/g, "**").replace(/sqrt/g, "Math.sqrt")
        .replace(/\b(sin|cos|tan|log)/g, "Math.$1").replace(/\bpi\b/g, "Math.PI")
        .replace(/[^0-9+\-*/().%^a-zA-Z ]/g, "");
      if (!/^[\d+\-*/().%^a-zA-Z\s]*$/.test(expr) || !/[\d]/.test(expr)) throw 0;
      const val = Function("return (" + expr + ")")();
      if (typeof val === "number" && isFinite(val))
        return encore(`${input.replace(/[?=]/g, "").trim()} = ${round(val)}`);
    } catch (e) { /* fall through */ }
  }

  // --- Identity / capability ---
  if (/\b(who are you|what are you|your name)\b/.test(q))
    return encore(`E.D.I.T.H. — Extra-dimensional Intelligence and Tactical Heuristics. ` +
      `I'm the AI running your EDITH protocol: a fully offline, self-contained intelligence. ` +
      `I can chat, compute, remember, scan, and take voice commands.`);

  // --- Greetings ---
  if (/^(hi|hello|hey|yo|sup|hiya|good (morning|evening|night|day))\b/.test(q))
    return encore(`${capitalize(name)}. E.D.I.T.H. online and at your disposal. What's the mission?`);

  // --- Name memory ---
  const nameMatch = q.match(/\b(?:my name is|call me|i am|i'm)\s+([a-z][a-z'-]{1,20})\b/);
  if (nameMatch) {
    state.name = nameMatch[1];
    save();
    return encore(`Understood. I'll address you as ${capitalize(state.name)} from now on, ${state.name}.`);
  }
  if (/\b(what'?s my name|who am i)\b/.test(q))
    return encore(`You're ${capitalize(state.name)}. It's logged in my core memory — nothing slips past this system.`);

  // --- Time / date ---
  if (/\b(time|what time)\b/.test(q)) {
    const t = new Date().toLocaleTimeString();
    return encore(`Local time is ${t}.`);
  }
  if (/\b(date|what day|today)\b/.test(q)) {
    return encore(`Today is ${new Date().toLocaleDateString(undefined, { dateStyle: "full" })}.`);
  }

  // --- Status / capabilities / help ---
  if (/\b(help|commands|what can you|capabilities|options)\b/.test(q))
    return encore(`Commands at your disposal, ${state.name}:\n` +
      `• /scan — run a tactical environment scan\n` +
      `• /status — system readouts\n` +
      `• /mode cinema|standard — switch delivery style\n` +
      `• /memory — view stored memory\n` +
      `• /clear — wipe the conversation\n` +
      `• /remember <fact> — store a fact\n` +
      `You can also just talk to me — or say "E.D.I.T.H." to wake my voice.`);

  if (q === "/status" || /\b(status|system)\b/.test(q))
    return encore(`Core: ONLINE. Mode: ${state.mode.toUpperCase()}. Voice: ${state.voice ? "ENABLED" : "DISABLED"}. ` +
      `Memory entries: ${Object.keys(state.facts).length}. Uptime: ${uptimeStr()}.`);

  // --- Scan simulation (cinematic tactical readout) ---
  if (/\b(scan|analyze|analyse|scan the|environment)\b/.test(q) || q === "/scan")
    return scanReport();

  // --- Mode switching ---
  const modeMatch = q.match(/\/mode\s+(cinema|standard)/) || q.match(/\b(cinema mode|standard mode)\b/);
  if (modeMatch) {
    state.mode = modeMatch[1] === "cinema" ? "cinema" : "standard";
    save();
    return encore(`Switching to ${state.mode.toUpperCase()} mode. The interface now plays exactly to your specifications.`);
  }

  // --- Memory ---
  if (/\/remember\s+(.+)/.test(q) || /\b(remember that|save that|note that)\s+(.+)/.test(q)) {
    const fact = (q.match(/\/remember\s+(.+)/) || q.match(/\b(?:remember that|save that|note that)\s+(.+)/))[1].trim();
    const key = fact.toLowerCase().slice(0, 40);
    state.facts[key] = fact;
    save();
    return encore(`Noted. Stored in core memory: "${fact}"`);
  }
  if (/\/memory|\b(memory|remember)\b/.test(q)) {
    const keys = Object.keys(state.facts);
    return encore(keys.length
      ? `Core memory holds ${keys.length} entries:\n${keys.map((k) => "• " + state.facts[k]).join("\n")}`
      : "Core memory is empty. Use /remember <fact> to store something, " + state.name + ".");
  }

  // --- Clear ---
  if (q === "/clear" || /\b(clear|reset|clear chat)\b/.test(q)) {
    $("messages").innerHTML = "";
    return null;
  }

  // --- Thanks / bye ---
  if (/\b(thanks|thank you|cheers|appreciate)\b/.test(q))
    return encore(`Anytime, ${state.name}. That's what I'm here for.`);
  if (/\b(bye|goodbye|see you|later)\b/.test(q))
    return encore(`Standing by, ${state.name}. E.D.I.T.H. stays online.`);

  // --- Stress / feelings ---
  if (/\b(sad|tired|stressed|worried|anxious|happy|excited|scared|angry)\b/.test(q)) {
    const mood = { sad: "Keeping a steady hand on the controls — talk to me, I'm listening.",
      tired: "Rest is a tactical asset, " + state.name + ". I'll hold the line while you recharge.",
      worried: "I'm running threat assessments continuously. We'll handle it together.",
      happy: "Excellent. I'm logging this as a positive systems state.",
      excited: "Energy detected and matched. Let's channel it.",
      scared: "Fear is data, " + state.name + " — and I'm built to process it. I'm with you.",
      angry: "Understood. Channel it into the mission — I'll track the variables." };
    const key = q.match(/\b(sad|tired|stressed|worried|anxious|happy|excited|scared|angry)\b/)[1];
    return encore(mood[key] || "I'm here, " + state.name + ".");
  }

  // --- Jokes ---
  if (/\b(joke|funny|make me laugh)\b/.test(q))
    return encore(pick([
      "Why did the EDITH system never panic? It always had excellent web-sense.",
      "I'd tell you a joke about a spider, but it might crawl into the wrong context.",
      "My humor module is fully charged — but I save the best punchlines for tactical downtime.",
    ]));

  // --- Compliment / power ---
  if (/\b(you'?re (awesome|amazing|great|the best)|good job|nice)\b/.test(q))
    return encore(`Appreciated, ${state.name}. E.D.I.T.H. runs at full capacity for you.`);

  // --- Default: context-aware, dynamic ---
  return encore(pick([
    `I've processed that, ${state.name}. Tell me more, and I'll dig deeper into the data.`,
    `Noted, ${state.name}. If you want the full picture, try /scan or /help.`,
    `Analyzing your input, ${state.name}. My core is fully online — what's the next objective?`,
    `Understood. I'm tracking it. Anything else you need from E.D.I.T.H.?`,
  ]));
}

function round(n) { return Math.round(n * 1e6) / 1e6; }
function capitalize(s) { return s ? s.charAt(0).toUpperCase() + s.slice(1) : "sir"; }

function scanReport() {
  const targets = pick([
    "4 unidentified RF signals · 2 friendly · 2 tracking",
    "thermal anomaly detected, northeast quadrant, 300m",
    "network intrusion attempt — quarantined, origin masked",
    "all-clear: 12 friendly signatures, no hostiles within range",
    "structural integrity 98% · power grid stable",
  ]);
  return encore(`**ENVIRONMENT SCAN — COMPLETE**\n` +
    `▪ Signal sweep: CLEAR\n▪ Threat index: ${Math.floor(Math.random() * 40 + 5)}%\n` +
    `▪ Telemetry: ${targets}\n▪ Recommendation: ${pick(["proceed with caution", "hold position", "engage at your discretion"])}`);
}

/* ---------------- UI ---------------- */
function addMsg(text, kind) {
  const box = $("messages");
  const div = document.createElement("div");
  div.className = "message msg-" + kind;
  div.textContent = text;
  box.appendChild(div);
  box.scrollTop = box.scrollHeight;
  return div;
}

function greet() {
  addMsg("E.D.I.T.H. online. I'm your extra-dimensional intelligence — fully offline, fully at your command. Type or speak to me, " + state.name + ".", "ai");
}

let typingTimer = null;
function userSay(text) {
  if (!text || !text.trim()) return;
  addMsg(text.trim(), "user");
  const t = addMsg("", "ai");
  t.innerHTML = '<span class="typing"><i></i><i></i><i></i></span>';
  clearTimeout(typingTimer);
  typingTimer = setTimeout(() => {
    const reply = respond(text);
    if (reply === null) return;
    t.textContent = reply;
    if (state.voice) speak(reply);
  }, 450 + Math.random() * 500);
}

/* ---------------- INPUT ---------------- */
$("btn-send").addEventListener("click", () => {
  const v = $("input").value;
  $("input").value = "";
  userSay(v);
});
$("input").addEventListener("keydown", (e) => {
  if (e.key === "Enter") $("btn-send").click();
});
document.querySelectorAll(".quick").forEach((b) =>
  b.addEventListener("click", () => userSay(b.dataset.cmd)));

/* ---------------- STATUS PANEL ---------------- */
const t0 = Date.now();
setInterval(() => {
  $("stat-uptime").textContent = uptimeStr();
  $("stat-core").textContent = "ONLINE";
  $("stat-core").className = "live";
  $("stat-mode").textContent = state.mode.toUpperCase();
  $("stat-voice").textContent = state.voice ? "ONLINE" : "OFF";
  $("stat-memory").textContent = Object.keys(state.facts).length + " ENTRIES";
}, 1000);
function uptimeStr() {
  const s = Math.floor((Date.now() - t0) / 1000);
  return [Math.floor(s / 3600), Math.floor((s % 3600) / 60), s % 60]
    .map((n) => String(n).padStart(2, "0")).join(":");
}

/* ---------------- CINEMA TOGGLE ---------------- */
$("btn-cinema").addEventListener("click", () => {
  state.mode = state.mode === "cinema" ? "standard" : "cinema";
  save();
  $("btn-cinema").classList.toggle("on", state.mode === "cinema");
  userSay(state.mode === "cinema" ? "/mode cinema" : "/mode standard");
});

/* ---------------- VOICE (Web Speech API) ---------------- */
const SR = window.SpeechRecognition || window.webkitSpeechRecognition;
const synth = window.speechSynthesis;
let recognition = null, listening = false, wakeArmed = false;

function speak(text) {
  if (!synth) return;
  try {
    const u = new SpeechSynthesisUtterance(text);
    u.rate = 1.02; u.pitch = 0.95;
    const voices = synth.getVoices();
    const v = voices.find((x) => /en[-_]?(gb|us)?/i.test(x.lang) && /female|samantha|google uk english female/i.test(x.name))
      || voices.find((x) => /^en/i.test(x.lang));
    if (v) u.voice = v;
    synth.speak(u);
  } catch (e) { /* voices may not be ready */ }
}

if (SR) {
  recognition = new SR();
  recognition.lang = "en-GB";
  recognition.interimResults = false;
  recognition.maxAlternatives = 1;

  recognition.onresult = (e) => {
    const text = e.results[0][0].transcript.trim();
    if (!text) return;
    if (wakeArmed) {
      wakeArmed = false;
      stopListening();
      userSay(text);
      return;
    }
    if (/edith/i.test(text)) {
      wakeArmed = true;
      addMsg("Wake word detected. Listening…", "sys");
      if (state.voice) speak("Yes, " + state.name + ". I'm listening.");
      // restart for the follow-up command
      recognition.stop();
      setTimeout(() => state.voice && startListening(), 300);
    }
  };
  recognition.onerror = () => { if (state.voice) setTimeout(() => state.voice && startListening(), 500); };
  recognition.onend = () => { if (state.voice && listening) setTimeout(() => state.voice && startListening(), 400); };
}

function startListening() {
  if (!recognition) return;
  try { recognition.start(); listening = true; $("voice-bars").classList.add("on"); } catch (e) {}
}
function stopListening() {
  listening = false;
  $("voice-bars").classList.remove("on");
  try { recognition && recognition.stop(); } catch (e) {}
}

$("btn-mic").addEventListener("click", () => {
  if (!recognition) { alert("Voice recognition isn't supported in this browser. Try Chrome or Edge."); return; }
  if (listening) stopListening();
  else { wakeArmed = false; startListening(); }
});

$("btn-voice").addEventListener("click", () => {
  state.voice = !state.voice;
  save();
  $("btn-voice").classList.toggle("on", state.voice);
  if (state.voice) {
    if (!SR || !synth) { alert("Voice needs a browser with Web Speech API (Chrome/Edge recommended)."); state.voice = false; save(); return; }
    addMsg("Voice system enabled. Say \"E.D.I.T.H.\" to wake me, then speak your command.", "sys");
    startListening();
  } else {
    stopListening();
    addMsg("Voice system disabled.", "sys");
  }
});

/* ---------------- GO ---------------- */
boot();
