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
  - *Variations*: each new cycle draws small random changes: cycle length ± 7 %, and the effort of the stroke ± 15 % (applied together to depth and frequency span, since v2.5), followed smoothly (1.2 s). Since v2.4 the rhythm (± 18 %), both frequencies (± 18 Hz) and the effort (depth and frequency span, ± 25 %) also drift slowly (sums of 30–90 s sines). A live line shows the values being played.
  - *Montée et descente*: a slow session arc (1–20 min): the rhythm (×0.85 → ×1.15) rises (and the depth follows it down), hold at the top, go back down, hold at the bottom, and repeat. Intensity is not changed.
  - *Baleine* (v2.5): a round, regular undulation with no plateau and no drop. Each half is a half cosine (zero speed at top and bottom). *Descente* sets the share of the cycle spent going down (50–80 %, default 62 %), so the descent is long and even.
  - *1.61* (v2.6): the Va-et-vient curve of version 1.61 (Catmull-Rom spline), in alternation: the stroke, then the same stroke played backwards (the table holds two pulses). The turnaround point is slightly rounded. Choosing it also sets its values: 520 → 650 Hz, depth 16 %, rhythm 0.5 /s.
- **Intensité**: volume. Jumps over 12 % are refused; − / + step by 1 % (faster when held).
- **Rythme**: pulses per second (0.1–1.5).
- **Fréquence au repos / au moment fort**: the carrier frequency at the bottom and at the top of the pulse (default 550 → 600 Hz).
- **Profondeur** (v2.4): how much the amplitude dips at rest, set for 0.5 pulse/s (0–60 %). It adjusts itself to the pace: depth × (0.5 / rhythm)^0.9, never above 60 %, so faster means shallower and the sensation never drops out. The ring dims with the played amplitude and the cycle graph shows the intensity curve (dashed).

Both channels get the same signal. Parameter changes are smoothed (50 ms), and switching pulse shape crossfades over 0.4 s.

### Display

Since v2.7 the drawing shows what is actually heard: the engine reports its real frequency, amplitude and position in the stroke, and the page shows the values at the moment the sound leaves the speaker (output latency included). The ring's position on the shaft is the heard frequency (higher = toward the tip, with a margin for the slow drift); it squeezes and glows with the speed of the frequency change, dims with the played amplitude, the shaft dips under it, and fading echoes trail behind it on the side opposite to its motion. The small graph shows the stroke (one cycle, or two pulses for 1.61) with the current point and the intensity curve (dashed).

### iPhone

Playback goes through the silent switch (audio session « playback ») and the screen stays on while playing (Wake Lock).

### Android

The Android wrapper (`android/`) is kept but its automatic build is paused; it can be run by hand from the Actions tab. Version 1.x (last: 1.86) stays in the git history.
