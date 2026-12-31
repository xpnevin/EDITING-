# E.D.I.T.H. — Pure Cinema AI

A **J.A.R.V.I.S.-style AI for Spidey's E.D.I.T.H.** — a fully self-contained,
zero-dependency web AI. Dark cinematic holographic HUD, voice control, wake
word, and a powerful offline intelligence engine. No build step, no API keys,
runs entirely in the browser.

> **E.D.I.T.H.** — *Extra-dimensional Intelligence & Tactical Heuristics*

## Features

- 🎬 **Pure cinema UI** — holographic hex-grid HUD, scanlines, boot sequence,
  sweep animations, Spider-Man red/blue palette
- 🎙️ **Voice control** — Web Speech API recognition + synthesis; wake word
  **"E.D.I.T.H."** (Chrome / Edge recommended)
- 🧠 **Powerful offline engine** — smart contextual responses, memory, safe
  math evaluation (`2+2*5`, `sqrt(2)`, `2^10`), tactical scan simulation
- 🎛️ **Commands** — `/scan`, `/status`, `/help`, `/mode cinema|standard`,
  `/memory`, `/remember <fact>`, `/clear`
- 💾 **Persistent** — name, mode, memory, and voice preference saved in
  `localStorage`
- 📦 **Highly compact** — three files, no frameworks, no dependencies

## Run it

```bash
# Any static server, e.g.:
python3 -m http.server 8000 --bind 0.0.0.0
```

Then open `http://localhost:8000`. Or just open `index.html` directly.

## Tips

- Type `/help` to see every command.
- Say or type **"E.D.I.T.H."** with Voice enabled to wake the system.
- Try **CINEMA** mode for theatrical, JARVIS-style delivery.
- Store facts with `/remember my favorite color is blue`, then ask about them.

## Files

| File | Purpose |
|------|---------|
| `index.html` | Interface markup, boot overlay, HUD layout |
| `styles.css` | Cinematic theme: hex grid, scanlines, glow, animations |
| `app.js` | Boot sequence, AI engine, voice, commands, persistence |

Made for the EDITING project.
