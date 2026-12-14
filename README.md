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
- **Back to v1.61** (v1.72): v1.61 (presence at the bottom) is the base again, chosen by ear with the v1.71 version picker. v1.62–v1.71 remain in the git history.
- **Only the Va-et-vient preset** (v1.73): the other built-in presets are hidden. Your own saved presets are kept.
- **Allure sets the tempo** (v1.74): on the v1.61 base, the Allure (trend) now shifts the whole rhythm range directly, with a ~2 s glide, and keeps the randomness. With the Va-et-vient preset, the median rhythm goes from about 0.22/s at −100 % to about 0.85/s at +100 %. The session arc adds to it without capping it. Frequency-by-pace (v1.63) is not brought back.
- **Damped stroke** (v1.75): the Pieuvre inversée / Va-et-vient curve no longer has a V-shaped bottom. Descent and rise use a smootherstep profile, so the stroke speeds up and then slows to zero speed before each turn, at the bottom and at the top. Timing is kept: hold at the top (0.94 → 0.08), descent 0.08 → 0.44, longer rise 0.44 → 0.94. Peak speed drops from 9.4 to 5.3 per cycle and peak acceleration from ~1460 to ~54. Saved curves from v1.58–v1.74 are migrated.
- **Spongieux and hesitant** (v1.76): new Va-et-vient setting **Spongieux** (advanced Va-et-vient › Sensation and Simple mode, Ferme ↔ Souple). The envelope goes through a damped mass-spring filter (second order, smooth): the stroke lags a little, sinks a bit past each turn and comes back softly, like a soft material. Settings run from ζ 0.8 and 5 oscillations per stroke to ζ 0.3 and 2.8 per stroke. The result is rescaled to the curve's range and computed once per table. The Va-et-vient preset uses Spongieux 60 % and a gentle Hésitation (35 %, which comes and goes): the stroke sometimes slows down mid-way, then goes on.
- **New Simple mode layout** (v1.77, from the user's mockup): sober look (blue accent, small uppercase titles, segmented buttons). A fixed bottom bar holds ▶ Démarrer / ■ Stop and 🔒 Figer; Figer is greyed out until playback starts. The main area shows Niveau (with a Calme → Sommet → Retour progress bar when the session arc is on), Intensité, Allure, Profondeur and Sortie, with Mouvement stéréo indented and only in Stéréo. Intensité cannot jump: the track does not react, and jumps over 12 % are refused with a message; − / + go 1 % per tap and speed up to 5 % when held. Réglages du niveau (folded): Forme de sensation (Montée / Alternance / Allure), Creux du cycle, Spongieux, Imprévu, Arrêts, Coups profonds, Inversion (Non / Libre / Avec la montée). Fréquence d'inversion (Rare → Souvent) shows only in Libre. Durée de la séance shows only when the session arc is on.
- **No more double top** (v1.78): Variation › Courbe (random movement of each point) made bumps on the top plateau of the 26-point damped curve. It is now turned off by the levels, and migrated off when Va-et-vient uses that curve. The Spongieux spring also no longer acts near the top (blend fades out from 55 % to 95 % of the curve), so the strong moment stays a clean plateau.
- **One look everywhere** (v1.79): the full settings page now uses the Simple mode look: neutral dark background (#0f1115), cards #181c23 with #2c3442 borders, blue accent #4f8cff for active buttons, toggles, sliders and the curve editor, slim slider tracks with light thumbs, and red Stop / orange Hold. There are two pages only: Simple mode (with its folded "Réglages du niveau") and the full settings.
- **Drawings in the same look** (v1.80): the animated shaft and ring, the 10-second wave, the oscilloscope, the VU meter, the curve editor and the variation-speed editor use the same palette. The ring and wave are blue (#4f8cff, brighter with felt presence), the backgrounds are neutral dark (#12151b), pauses are amber and deep strokes grey. The scope shows the left channel in blue and the right in light blue, and the VU goes blue → amber → red.
- **Octopus movement** (v1.81): in Simple mode, Mouvement › Pieuvre builds the stroke from an octopus jet model. A contraction wave runs along the body (mantle = « fond », arms = « bout »); each squeeze pushes the ring toward the tip, and it glides back while the body refills. Options: Sens (Avance, Recule = the same cycle played backwards, Aller-retour = forward then backward), Départ de l'onde (du fond / du bout), Serrage (fast / slow squeeze) and Décalage de l'onde (0–100 % of a cycle). The ring is drawn as a body whose rings tighten with the wave. Automatic Android APK builds are paused (manual run only).
- **Octopus wave in stereo** (v1.82): with Mouvement › Pieuvre and Stéréo › Mouvement stéréo on, the stereo position follows the contraction wave itself (centre of the tightest part of the body, smoothed). The mantle (« fond ») is on the glans side and the arms (« bout ») on the base side, so the wave travels from one electrode to the other in the chosen direction.
- **Clean top and synced drawing** (v1.83): Variation › Extrémités no longer lowers the two end points of curves that start at the top (it carved an « M » into the strong moment); it now gently raises the bottom of the cycle instead (y + e·(1 − y)², monotone, so no extra bump). In octopus mode the Spongieux spring is critically damped (no rebound bumps after fast strokes). The body rings now squeeze from the motion actually played (ring speed in the history, with the wave delay per ring), and the drawing compensates the audio output latency.
- **Simpler Simple mode** (v1.84): the main screen keeps Niveau, Intensité, Allure, Mouvement (with only Sens and Départ de l'onde for the octopus) and Profondeur. Serrage, Décalage de l'onde and Sortie (mono / stereo) moved into the folded section, renamed « Plus de réglages ». Forme de sensation is hidden while Pieuvre is on.
- **Octopus body drawing** (v1.85): the separate trailing rings are replaced by one soft, continuous sleeve behind the lips (the octopus body). Its radius follows the squeeze of each part with the wave delay, so a glowing constriction visibly travels along the body; tighter = brighter.
- **Body as a wake** (v1.86): the octopus body now trails behind the ring like a wake: toward the base while the ring moves up to the tip, toward the tip while it goes back down (smooth flip). The side where the glow shows tells whether the squeeze happens going up or going down, and where on the shaft.
- **Presence on the ring** (v1.61): in the animated view the ring tightens and glows with the felt sensation (intensity × the effect of the carrier frequency), quivers and sends ripples at a pace that follows the carrier (lower = slower, wider), shows the current frequency, and leaves a fading glow on the shaft where it squeezed most.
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
