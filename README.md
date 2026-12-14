# Wave Generator

**A web-based wave generator built for electrostimulation (e‑stim), in particular *stereostim*.**

The app synthesizes a stereo audio signal in real time (Web Audio API). Sent to the audio output of a phone or computer, this signal is used to drive electrodes. The left/right separation and the auto‑pan make it possible to create sensations of **movement** between electrodes — the hallmark of stereostim.

It is a **single, self‑contained, 100 % client‑side HTML file**: no dependencies, no server, no data sent anywhere. It runs in the browser (mobile / iOS optimized).

> ⚠️ **Use responsibly.** Electrostimulation must never cross the chest or the heart — use below the waist only. Always start at low intensity. This tool is provided for experimental/recreational purposes, with no warranty; you are solely responsible for how you use it.

---

## Features

### Waveforms
- **Sine, Square, Triangle, Saw**
- **Pulse width (PWM)** adjustable on the square wave (5–95 %) — turns the square into a pulse train; band‑limited synthesis (PeriodicWave) with no DC offset

### Carrier
- **Frequency** 50–1200 Hz
- **Volume**

### Rhythmic modulation (AM)
- **Rhythm** — amplitude LFO rate (tremolo)
- **Depth** — modulation depth
- **Ratio** — envelope asymmetry (attack/decay via phase warping)
- **Envelope curves** — Soft, Pulsed, Wave, Linear, plus **Octopus** (slow fill, sharp squeeze, long glide), **Suction** (draw in, hold, sudden release) and **Mixed** (half octopus, half suction in one cycle)
- **Mirror alternation** — one cycle with the curve, the next with the same curve reversed in time (Octopus ⇄ Suction); each pulse keeps the Rhythm's duration and the synced auto-pan stays locked to the pulses
- **Gesture variations** (Variation section) that reshape the whole curve at once, over the variation period: **Amplitude** (bigger or more restrained gesture), **Early / late** (the gesture arrives ahead of or behind the beat) **Hesitation** (now and then the movement nearly stops and starts again) and **Swap ⇄** (the curve gradually morphs into its mirror: Octopus → Suction, attack and release trade shapes, then back, once per period). In Custom mode they run at 1×, 2× and 3× the period, so their combinations keep changing and the full sequence repeats only once per period. New **Ressac** preset uses them.
- **Back-and-forth** (Variation section, v1.44) — the Rhythm speeds up or slows down a little at random, and the Depth follows it: slower = deeper, faster = shallower. You set the slowest and fastest rhythm (default 0.25 to 1 per second), the depth at each end, how often it changes, and a **− / + tendency** that leans toward slower or faster while the randomness continues. It takes over Variation › Rhythm and Depth.
- **Back-and-forth options** (v1.46, everything gradual, never abrupt): **Unpredictability** (0 = the pace only follows the tendency, fully predictable), **stops at the strong moment** (the movement slows down smoothly so as to arrive exactly at the top of the cycle at zero speed, stays there, then smoothly starts again; frequency in stops per minute, duration, smoothness), **session arc** (duration, amplitude), **curve follows the pace ⇄** and **deep stroke** (glides toward a slower, deeper cycle and back; frequency per minute, intensity, smoothness). Every setting has − / + buttons.
- **Stereo position follows the gesture** (v1.53, for Stereostim; Stereo section and simple mode): with one electrode near the glans on one channel and one at the base on the other, the intensity slides from the glans channel (strong moment) toward the base channel (release), further when the depth is bigger, following the ring of the isometric view. Amount and channel swap are adjustable; it replaces Balance and Auto-pan while active. The isometric view shows both electrodes (glans and base) lighting up with their channel's power, with an L ↔ R gauge (v1.54). The **Va-et-vient** preset turns it on (amount 80 %); the other built-in presets turn it off, and keep the glans side you chose (v1.55). A **Mono** switch (on by default, v1.56; Stereo section and simple mode › Output) sends the same centred signal to both channels and ignores Balance, Auto-pan and the stereo movement; presets never change it. The **Va-et-vient** preset also turns on the **Flip ↕** following the session arc, together with the mirror alternation; in simple mode the Flip now has its own card (No / Own pace / With the arc), independent of the Sensation (v1.57).
- **Simple mode** (v1.49): a separate, user-friendly page (button ✨ Mode simple at the top, or open the page with `#simple`) with the animated view, a big Play button and six sliders: Intensity, Pace (slower ↔ faster), Depth, Rhythm (regular ↔ unpredictable), Stops at the strong moment (never ↔ often) and Deep strokes (never ↔ often). It drives the same Back-and-forth settings as the full page. A **Sensation** row picks the gesture: **Octopus flipped** (same curve every cycle), **Alternation** (Octopus ⇄ Suction, one cycle out of two) or **Follows the pace** (Octopus when slow, Suction when fast). New **Pieuvre inversée** preset in the full list too. A fourth choice, **Flip ↕** (v1.51), slowly turns the flipped Octopus into the regular Octopus and back (round trip 30 s to 5 min): it lingers on each shape and crosses the flat middle more quickly. Also in the full page as a Back-and-forth option. It can also **follow the session arc** (v1.52): flipped Octopus while calm, regular Octopus at the peak, back to the flipped Octopus on the way down.
- **Levels in simple mode** (v1.58): three buttons choose how rich the signal is. **1 · Simple**: flipped Octopus, the pace drifts gently and depth follows, nothing else. **2 · Lively**: adds the Octopus ⇄ Suction alternation, occasional stops at the strong moment and a slight frequency/texture drift. **3 · Rich**: adds deep strokes, the session arc, the Flip ↕ following the arc and lowered envelope ends. Intensity, Pace and Depth stay visible; the other controls are folded under **Réglages du niveau**. Changing one of them shows the level as *personnalisé*.
- **Gentler descent** (v1.59): the flipped Octopus curve now goes down toward the base almost as slowly as it comes back up (about a third of the cycle each, instead of a plunge in an eighth), so the descent is felt too, smoothly. The small rebound at the bottom is kept. A saved setup using the old curve is updated automatically.
- **Presence at the bottom** (v1.60): when the stroke goes down toward the base only the intensity used to drop, so the sensation could vanish at the bottom. Now the carrier frequency also gets lower as it goes down (a lower frequency is felt more strongly at the same intensity), so some sensation stays at the bottom and its character changes instead of fading out. Slider in Simple mode and in Back-and-forth (0 = off, 50 % by default in the Back-and-forth presets; 50 % ≈ −150 Hz at the bottom of a 20 % deep stroke at 650 Hz). The drop follows the depth.
- **Reorganized advanced page** (v1.61): sections by role, each with labelled groups: **Presets** first; **Son · porteuse** (waveform, frequency and volume, frequency sweep); **Pulsation · enveloppe** (rhythm and depth sliders moved here, pulse shape editor, mirror alternation); **Va-et-vient**, now its own section with the animated view and an on/off switch in its header (groups: pace and depth, sensation, events); **Variation lente** (targets grouped into Pulsation, Sound and Curve gesture); **Stéréo** (fixed position, auto-pan). Desktop layout follows the same columns.
- **Presence on the ring** (v1.61): in the animated view the ring tightens and glows with the felt sensation (intensity × the effect of the carrier frequency), quivers and sends ripples at a pace that follows the carrier (lower = slower, wider), shows the current frequency, and leaves a fading glow on the shaft where it squeezed most.
- **Pace responds right away** (v1.62): the Pace / Tendency slider used to only bias the next random steps, so it took ~20 s to be heard and the randomness hid it. It now shifts the pace directly with a ~2 s glide: fully slow ≈ 0.25 /s, neutral ≈ 0.45 /s, fully fast ≈ 0.95 /s; the randomness narrows near the ends.
- **Frequency follows the pace** (v1.63): slow and deep = slightly lower carrier (fuller), fast and light = slightly higher (finer), gliding over a few seconds, up to ±20 % at 100 % and kept within 450–800 Hz. When it goes lower, the volume is lowered by √(f/f0) so the felt intensity does not rise. Slider in Simple mode and in Back-and-forth › Sensation; 40 % (±8 %) by default in the Back-and-forth presets, 0 = fixed.
- **Pace keeps the randomness** (v1.64): at the ends of the Pace slider the randomness used to be squeezed out, so the rhythm became perfectly regular. Pace now shifts the whole range and the randomness keeps its full width (typical median: 0.23 /s fully slow, 0.53 /s neutral, 0.96 /s fully fast; overall 0.12–1.5 /s). Depth stays at its limit beyond the range.
- **Pace wins over the session arc** (v1.65): Pace and the session arc used to be summed and capped at ±100 %, so at the start of a session (arc at −65 %) moving Pace barely did anything (level 3 and the Back-and-forth preset). They now add up without a common cap, Pace has the bigger weight, and the tempo limits are soft (no flat, perfectly regular rhythm at the ends). Level 3, start of session: ≈ 0.19 /s fully slow, 0.43 /s neutral, 1.2 /s fully fast within 10 s.
- **Main panel, fine settings tucked away** (v1.66): the advanced page now opens on a single **Va-et-vient** panel with the animation, the live readout and plain-language controls: Base (Rhythm as an average in /s, Rhythm variation, Depth, Frequency, Volume), Sensation (Frequency follows the pace, Presence at the bottom, Breathing ends) and Moments (Stops, Deep strokes, Session arc). Everything else (pulse shape, slow drift, detailed sound, auto-pan, fixed balance, detailed back-and-forth) lives under **⚙️ Réglages fins** and keeps its values. The preset list shows only **Va-et-vient (départ)** plus your own saved settings; the other built-in presets stay available for saved settings that use them.
- **New look** (v1.67): plum night, rose gold and ivory palette, serif italic titles, refined sliders. A new **scene** (main panel and Simple mode): a satin shaft seen in three-quarter view, tip on the left, base on the right; the ring slides along it and tightens with the felt sensation; its outline ripples with the carrier (low = a few wide waves, high = many small ones), it sheds tingles on the shaft (wide and diffuse when low, fine and precise when high), leaves a glow where it squeezed, and a word tells the moment (slow and deep, enveloping, lively, suspended…). **Drag horizontally on the scene** to set the rhythm (left = slower and deeper, right = livelier); vertical scrolling still works. Main controls use sensation words: Intensité; Le geste (Rythme, Imprévu, Profondeur); La texture (Texture = frequency, enveloping ↔ prickly; texture follows the gesture; presence at the bottom; the top breathes); Les moments.
- **Push or pull** (v1.68): an **asymmetric carrier** (Onde: symmetric ↔ very asymmetric) adds a cosine 2nd harmonic so each cycle has a short, tall peak of one polarity and a long, soft trough of the other, still charge-balanced. **Sens: Pousse / Aspire** flips which electrode gets the peak (same as swapping the wires), to compare a pressing feel with a pulling, suction-like one while it plays. **Moment fort: Tenu ↔ En remontant** keeps full strength while the stroke rises, then eases the top plateau and the way down (up to −30 %), so the strongest moment lands during the rise. Implemented in the AudioWorklet and the Android native engine (the basic Web Audio fallback keeps a symmetric carrier). Both in the main panel and Simple mode; presets do not change Onde or Sens.
- **Origine / Pousse / Aspire** (v1.69): the Sens control now has three buttons. **Origine** goes back to the usual symmetric sound (Onde 0). Pousse and Aspire make the wave asymmetric and pick the polarity. Pousse and Aspire sound the same to the ear, because a polarity flip is inaudible; the difference is only on the electrodes.
- **Live view of the variation** (v1.48, top of the Variation section): an isometric view with a depth reference. A ring (the lips) slides along a rod graduated in depth (0 to 40 %), with a matching ruler on the floor. It sits near the tip, tight and glowing, at the strong moment, and slides further on the release as the depth grows; the blue bar shows how far the current stroke reaches. Next to it, a scrolling wave of the last 10 s of played intensity, stops shaded yellow, deep strokes violet.
- **Ends** gesture variation — now and then the two ends of the curve move toward its centre (lowered when they are at the top), as if you pulled the end points down in the editor. New **Va-et-vient** preset: Octopus flipped upside down, mirror alternation, back-and-forth and Ends.
- **Flip** the current curve — **↕ upside down** (rises become dips: the signal starts high and drops) or **↔ left/right** (played backwards)

### Frequency sweep
- Low/high range set with a dual slider
- **Invert** and **Double** sweep

### Stereo & panning
- **Balance L/R** — **constant‑power** panning law
- **Auto‑Pan / Orbit**: oscillates the stereo position (both channels move in opposite directions)
  - **Free** mode or **synced to the rhythm** (÷2 / ×1 / ×2)
  - **Speed**, **Phase** (0–360°, 180° = inverted), **Width**, **Ratio** (asymmetry)
  - **Link to amplitude ratio**

### Visualization
- Real‑time **L/R oscilloscope** and **VU meter**, embedded in the sticky header (always visible)

### Presets
- Built‑in: Default, Delta, Theta, Alpha, Sweep ♭, Orbit
- **Save your own custom presets**

### Comfort & system
- **Play / Hold** (freeze the signal)
- **Screen Wake Lock** while playing — keeps the phone from sleeping and cutting the signal
- **Collapsible sections** (accordion), state remembered
- **Audio output device** selection
- **Settings persistence** (localStorage)
- Accessibility: ARIA labels, keyboard navigation, ≥ 44 px touch targets

---

## Usage

Open `index.html` in a browser, or serve it from a web server:

```bash
python3 -m http.server 8080
# then http://localhost:8080
```

> Serve the page over **HTTPS** (or `http://localhost`): some APIs (audio output selection, Wake Lock) are blocked on non‑local HTTP.
> Wake Lock requires **iOS 16.4+** (or a recent browser).

---

## Technical
- **Web Audio API**: carrier (`OscillatorNode` / `PeriodicWave`), amplitude modulation and sweep driven by looping `AudioBufferSourceNode` LFOs, panning via `WaveShaper`, L/R metering via `ChannelSplitter` + `AnalyserNode`.
- No external dependencies, a single `index.html` file.
