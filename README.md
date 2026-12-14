# Wave Generator

A minimal web app (one `index.html`, no dependencies) that plays a single sine carrier whose frequency glides between two values in a smooth, repeating pulse. Open it at https://tibalotte.github.io/Wave-generator-mobile/.

## Version 2.0: back to basics

Version 2.0 starts over from a clean base. Everything from 1.x (variations, levels, events, stereo modes, curve editor) was removed. Features will be added back one at a time.

### Controls

- **Impulsion**: the pulse shape over one cycle.
  - *Pieuvre*: octopus jet propulsion. A contraction wave runs along the body; the squeeze pushes toward the tip, then the body glides back while it refills. Both turnarounds are rounded (zero slope), never a V.
    - *Onde* (v2.1): the contraction wave runs head → feet or feet → head.
    - *Poussée* (v2.1): the part that pushes hardest is the head or the feet. What changes the feel is whether that part squeezes first (strong push that then stretches) or last (soft start, strong finish).
    - *Pieuvre ↔ Serpent* (v2.1): the delay between head and feet, from almost all at once (octopus jet) to a wave running along the whole body (snake), which gives a longer, rounder push.
  - *Succion*: the mouth goes down softly, rests briefly at the bottom, then pulls up while sucking (slow start, building, held at the tip).
- **Naturel** (v2.2), all light and smooth:
  - *Hésitation avant l'impulsion*: the motion slows down gently around the rest point before each push, by a different amount each cycle (sometimes almost none).
  - *Variations d'un cycle à l'autre*: each new cycle draws small random changes (cycle length ± 7 %, depth ± 15 %, frequency span ± 10 % at 100 %), followed smoothly (1.2 s) so nothing jumps.
  - *Montée et descente*: a slow session arc (1–20 min): rhythm (×0.85 → ×1.15) and depth (×0.75 → ×1.25) rise, hold at the top, go back down, hold at the bottom, and repeat. Intensity is not changed.
- **Intensité**: volume. Jumps over 12 % are refused; − / + step by 1 % (faster when held).
- **Rythme**: pulses per second (0.1–1.5).
- **Fréquence au repos / au moment fort**: the carrier frequency at the bottom and at the top of the pulse (default 550 → 600 Hz).
- **Profondeur**: how much the amplitude also dips at rest, 0–100 % (0 = frequency only, 100 % = silence at rest); the value also shows the dip in dB. Since v2.3 the ring dims with the played amplitude and the cycle graph shows the intensity curve (dashed).

Both channels get the same signal. Parameter changes are smoothed (50 ms), and switching pulse shape crossfades over 0.4 s.

### Display

The shaft and ring show the motion: the ring slides toward the tip at the strong moment. It squeezes and glows when the pulse changes fast, the shaft dips under it, and fading echoes trail behind it on the side opposite to its motion, so the squeeze wave is visible. The small graph shows one cycle with the current point.

### iPhone

Playback goes through the silent switch (audio session « playback ») and the screen stays on while playing (Wake Lock).

### Android

The Android wrapper (`android/`) is kept but its automatic build is paused; it can be run by hand from the Actions tab. Version 1.x (last: 1.86) stays in the git history.
