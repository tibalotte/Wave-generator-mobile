# Wave Generator

A minimal web app (one `index.html`, no dependencies) that plays a single sine carrier whose frequency glides between two values in a smooth, repeating pulse. Open it at https://tibalotte.github.io/Wave-generator-mobile/.

## Version 2.69: frequencies down to 100 Hz

- *Fréquence au repos* and *Fréquence au moment fort* now go down to 100 Hz (was 300 Hz). Below 300 Hz a short note appears under the sliders: nerves can follow each cycle of the sine there, so the sensation becomes a more marked pulsing, and a small transformer passes low frequencies less well; lower the intensity before going down, then raise it slowly.
- The played frequency never goes below 60 Hz, even with the drift and the squeeze (no effect above that). Bursts keep at least 4 carrier cycles at low frequencies too.
- Measured on the engine: at 300 Hz and above the output is v2.68 sample for sample; at 200, 150 and 100 Hz the played frequency stays where set, peak never above the plain sine, no DC, no click.

## Version 2.68: slow bursts, and bursts locked to the gesture

- **Rafales par seconde** now goes from one burst every 4 s (0.25 /s) to 80 /s, on a logarithmic slider (one burst every 4 s, every 2 s, 1 /s, 3 /s, 15 /s, 60 /s…). Below 1 /s the value reads "une toutes les … s".
- **Rafales calées sur le geste** (new switch in *Vibration en rafales*): the bursts follow the gesture's rhythm instead of their own. **Rafales par cycle**: one every 4 cycles, one every 2 cycles, 1, 2, 3, 4, 6 or 8 per cycle. **Où tombe la rafale** (0–95 % of the cycle): where the burst is centred, 0 % = the start of the cycle (the top of the curve, the strong moment). The bursts follow the gesture's real progress, hesitations and stops included, so they always fall at the same place in the movement and speed up or slow down with it. A changed setting glides into place (about 1 s); switching between free and locked bursts crossfades over about 2.5 s.
- Free bursts now advance with a continuous phase, so changing the rate never cuts a burst. *Irrégularité* only applies to free bursts.
- Measured on the engine: at 0 % vibration the output is v2.67 sample for sample; free rates 0.25, 1 and 3 /s measured at 0.250, 1.000 and 3.000 /s; locked bursts give exactly 1, 2 or ½ burst per cycle, centred where set (0 % → cycle start, 50 % → middle); peak never above the plain sine, no DC, largest sample step equal to the plain sine (no click), also while switching modes and changing the count mid-play.

## Version 2.67: program toward the peak, gentle arrival at the strong moment

- **Programme vers le sommet** (*Le rythme dans le temps*, off by default; when off the sound is exactly v2.66, sample for sample). Your settings stay the base: they are the top of each wave. The program only softens them elsewhere, never goes above them: intensity down to 85 %, less of the burst vibration, rhythm toward the slow end of your range. Warm-up with the soft sine (15 % of the duration), then N waves (3–8, default 5) that each rise (75 % of the wave) to a higher top than the last, then ebb gently (25 %) to a higher rest. The last wave rises to your full settings: the peak, held as long as you want. *Avancer* at the peak starts a slow 3-minute descent, then it stays there. *Durée jusqu'au sommet*: 8–40 min (default 15).
- **Reculer / Avancer** (pilot column, or the ← → keys) move to the previous or next step; every jump glides over about 5–15 s. *Figer* keeps the current step. While on, the program replaces *Montée sur la séance*.
- The intensity follows the level so that the felt sensation rises evenly: amplitude^3.5 follows the level in a straight line (Stevens's power law gives an exponent of 3.5 for electric current), instead of a straight amplitude ramp that feels like it speeds up at the end.
- **Arrivée douce au moment fort** (*Le mouvement*, 0–100 %, default 0): the gesture value becomes 1 − (1 − e)^p, p from 1 to 3, for the frequency, the dip and the vibration zone. The sound leaves rest a bit sooner and slows down as it nears the strong moment. Measured on a rise from 610 to 525 Hz (frequency at 0 / 25 / 50 / 75 / 100 % of the rise): off 610 → 598 → 568 → 538 → 525; 50 % 610 → 588 → 547 → 527 → 525. The rhythm and the drawing do not change.
- *Rafales par seconde* now goes up to 80.
- Measured with a typical setting (vibration at rest, 60 /s, 525–610 Hz): peak never above the plain settings, no DC, largest sample step equal to the plain settings (no click), level never changes by more than 2.4 % in one second, also when jumping steps.

## Version 2.66: vibration in soft bursts

New group *Vibration en rafales* in *Le son*, off by default (at 0 % the signal is exactly the v2.65 sine, sample for sample).

- **Part de la vibration** (0–100 %): the carrier is cut into soft bursts, like the pulses of an ET312 but with rounded edges (Tukey window). The peak never goes above the plain sine; the average is lower, so raise the intensity slowly.
- **Rafales par seconde** (15–60, default 40): below about 30–35 /s each burst is felt on its own, 35–55 /s is a flutter, above that the bursts start to blend (felt-rate bands from the restim wiki).
- **Forme des rafales** (0–100 %, default 40 %): from a round beat (sin² over the whole period, no silence) to a short burst (30 % of the period, then silence). A burst always keeps at least 4 carrier cycles, so the spectrum stays around the carrier.
- **Où, la vibration**: everywhere, with the gesture (full at the strong moment, fading out at rest) or at rest.
- **Irrégularité** (0–100 %): the gap between bursts varies at random, up to ± 35 %; the burst itself stays the same.
- Every change glides in over about 2.5 s, like the other sound settings. Measured: no DC (worst 50 ms mean 0.004 of a 0.5 peak, the same as the plain sine), energy below 60 Hz under 0.05 %, largest sample step identical to the plain sine (no click), envelope at the set rate (40 → 40 Hz, 60 → 60 Hz).

## Version 2.65: light, delicate rotation beat

- With *Écart = le rythme*, the sines now share the carrier frequency and differ only by a small phase offset between neighbours: zero at the strong moment (full sound), largest at the bottom. The new slider **Force du battement** (0–100 %, default 15 %) sets the hollow at the bottom directly; an internal table converts it to the phase offset for five or three sines, so the depth is the same with both.
- Measured (RMS by cycle position): 15 % → 0.34 at the strong moment, 0.29 at the bottom; 50 % → 0.34 and 0.17. Same with a drifting rhythm.
- The free mode (fixed gap, 0–1 Hz) is unchanged. Switching between the two modes crossfades in the engine (no click: max sample step equals that of a plain sine).

## Version 2.64: rotation beat locked to the gesture

- With *Écart = le rythme*, the beat is now phase-locked to the gesture: two neighbouring sines always have a phase difference equal to the position in the cycle, so they meet in phase (the sound swells) at the strong moment and cancel around the bottom, every cycle, even when the rhythm glides, hesitates or stops. The gap follows the instantaneous pace.
- When a sine wraps around the band (its volume is zero at that instant), its phase is re-anchored to its new neighbour, so the lock never drifts.
- Measured (RMS by position in the cycle, 0 = strong moment): five sines 0.34 at the strong moment down to 0.01 at the bottom; three sines 0.34 down to 0.07. *Part de la rotation* sets how much of it is kept.

## Version 2.63: rotation spacing in 0–1 Hz, or locked to the rhythm

- The rotation is now set by the **gap between neighbouring sines** (*Écart entre sinus voisins*, 0–1 Hz in 0.05 Hz steps, default 0.5 Hz) instead of the total width. The gap is the beat rate: at 0.5 Hz the sound swells and hollows once every 2 s, a slow movement. The total band is gap × number of sines.
- New option, on by default: **Écart = le rythme** (one beat per cycle). The gap follows the gesture's current rhythm (paliers and glides included) and changes smoothly with it. Measured envelope: main component at 0.50 Hz for a 0.5 Hz rhythm and at 0.25 Hz for 0.25 Hz, with small side bands from the passage. The beat is not phase-locked to the strong moment.
- Engine: each voice set uses its own spacing (5 × gap or 3 × gap), so the gap stays the same with three or five sines.

## Version 2.62: finer rotation width at the low end

- The *Largeur de la rotation* slider is now finer near zero: width = position² / 100 (1 Hz at 10 %, 2 Hz at 14 %, 4 Hz at 20 %, 25 Hz at 50 %, 100 Hz at the end), in 0.1 Hz steps below 4 Hz. The value shows the width and the resulting beat rate between neighbouring sines (width / number of sines), e.g. "2 Hz · 0,4 battement/s".

## Version 2.61: textures removed

- *Mordant* (bite) and *grain* are gone: controls, engine code, the ring's grain shimmer in the drawing, and the keys in saved state and *Mes réglages*. The carrier is the pure sine (or the endless rotation), with the slow timbre drift as the only change of timbre.

## Version 2.60: curve editor usable on iOS

- The curve drawing can no longer be selected: no text selection, magnifier or "Copier / Chercher" menu during a long press (CSS user-select and touch-callout off, touchstart default prevented on the canvas, as in v1.61's editor).

## Version 2.59: dashed line for the shape playing right now

- While playing, the movement drawing shows a dashed white line: the shape actually playing at this moment. It appears while the engine fades from the previous curve to a newly edited one (1.5 s), and when the strong moment relaxes (slow drift), as in v1.61's editor. It is hidden when it matches the blue played curve.

## Version 2.58: drawing errors no longer stop the animation

- The animation loop schedules the next frame first and catches any drawing error, so one failure can no longer freeze every drawing. The movement drawing (curve, points) is drawn in its own protected step.
- If a drawing error happens (reported on iOS: curve not updating, no control points), its message is written under the movement drawing, so it can be reported.

## Version 2.57: slow drifts from v1.61

New group *Dérives lentes* in *Le rythme dans le temps*. Each drift follows its own slow random spline (a new random point every 25 s, joined by Catmull-Rom, like v1.61's random variation at 0.02 Hz):

- **Dérive de la fréquence** (0–20 %): the whole frequency (rest and peak) drifts up and down by up to ± this amount.
- **Dérive du timbre** (0–100 %): part of the time, the carrier slides toward a triangle wave (2/π·asin of the sine), by up to this amount. Peak level unchanged.
- **Relâchement du moment fort** (0–30 points): part of the time, the top of the gesture is lowered by up to this amount (e − rel·e³: the rest is untouched, the curve stays monotone), which softens both the intensity and the frequency at the strong moment.

Model 1.61 now sets them like the original v1.61 preset: ± 10 % frequency, timbre up to 30 %, relaxation up to 30 points. The other models keep them off.

## Version 2.56: three or five sines in the rotation

- New choice in *Rotation sans fin*: **Nombre de sinus** (five or three). With three, the sines are spread over the same width, so neighbours are further apart (width / 3) and beat faster; the sound is a little fuller (RMS 0.24 instead of 0.19 at full rotation, 100 Hz). Peak level unchanged (0.48).
- Both sets run all the time and the engine crossfades between them (about 2.5 s), so switching never clicks. The rotation wave works with both.

## Version 2.55: curve editor (like v1.61) replaces the shape sliders

- **La courbe du geste**: the movement drawing is now an editor. Tap an empty spot to add a point (up to 8), drag a point to move it, long-press a point to remove it. The pale blue point (start and end of the cycle) only moves up and down. Two points at the same height make a hold. A "Courbe du modèle" button brings back the model's curve.
- The points are joined by a closed monotone Hermite curve (Fritsch-Carlson): it goes through every point without overshooting, is flat at every peak and trough (never a V), then gets the same light rounding as before. The thin white line is the drawn curve; the thick blue line is the played curve (rounded, scaled from rest to peak).
- The four models are now point sets fitted to their previous shapes (RMS difference 0.8–1.5 %). Old saved state and old *Mes réglages* are converted to points automatically.
- Removed sliders: Tenue en haut, Descente, Tenue au fond, and the four slopes.
- While dragging, the page layout does not move; the modified-settings list updates on release.
- **Rotation width** now 0–100 Hz in 1 Hz steps. At 0 Hz the five sines play the same frequency (a single sine; with the rotation wave, only the intensity wave remains).

## Version 2.54: wave inside the rotation, tidier interface

- **Wave inside the rotation** (new slider in *Rotation sans fin*, 0–100 %): an intensity crest travels through the five rotating sines in the opposite direction. Each sine swells as it crosses the crest, then recedes, so the whole sound swells and ebbs once per passage. Gain is compensated so the crest keeps the normal peak level (0.48); at 100 % the trough is about one third of the crest. Mono, both channels identical.
- **Lips and tongue removed** (controls and engine code). The squeeze at the bottom (*Écrasement au fond*) stays.
- **Collapsible groups**: secondary settings now sit in groups closed by default, each with a short status in its title: *Pentes*, *Onde et alternance*, *Écrasement au fond* (Le mouvement); *Arrêts, coups profonds*, *La séance* (Le rythme); *Rotation sans fin*, *Texture : mordant et grain*, *Autres nuances* (Le son). A group holding a modified setting shows the orange count in its title and opens by itself when the page loads. The old "Affiner les pentes" toggle is replaced by its group.
- Desktop grid no longer stretches *Le mouvement* over two rows.

## Version 2.53: endless rotation (Shepard-style carrier)

- **Rotation sans fin** (*Le son*, 0–100 %): the carrier becomes five sines spaced by 1/5 that glide through a band centred on the played frequency (e.g. 550 → 650 Hz around 600 Hz). Each fades in at one end and fades out at the other (sin² gain, zero at both ends, so nothing clicks), so the rotation never ends. The slider mixes it with the single sine.
- **Largeur de la rotation** (20–300 Hz), **Durée d'un passage** (2–40 s) and **Sens**: rises forever, falls forever, or winds up then unwinds (it slows to a stop and turns back, two passages each way).
- The gains always sum to 2.5, so the peak never exceeds a single sine. Neighbouring sines beat against each other at width ÷ 5 (20 beats/s for 100 Hz): the intensity pulses almost to zero and feels about 45 % softer on average at 100 %.
- The frequency graph shows the five sines as dots on the right, sized by their volume.

## Version 2.52: choose where the frequency moves, with a picture

- **Comment la fréquence bouge** (*Le son*): four illustrated cards replace the old slider.
  - *Suit le geste*: high at the top, low at the bottom; it goes down with the descent and back up with the rise.
  - *Aller-retour partout*: a round trip (strong → rest → strong) in the descent and again in the rise.
  - *Aller-retour en descente*: the round trip happens only in the descent; during the rise the frequency stays at the strong value.
  - *Aller-retour en montée*: the same, only in the rise.
- **Ampleur de l'aller-retour** (shown for the last three) sets how far the round trip goes.
- A live graph shows one cycle: the gesture in grey, the frequency in colour (blue = low, orange = high), the descent and rise bands, and a dot that moves with the sound.
- The cards and the graph use your gesture, so they change when you change the movement. The two rules give the same value at the top and at the bottom, so switching between them never jumps.

## Version 2.51: export the settings

- **⇩ Exporter les réglages (fichier)**, under *Mes réglages*: downloads a JSON file with every current setting, the values sent to the engine and everything the app keeps (saved settings).
- The archived v1.61 (`/v161/`) gets the same: a **⇩ Exporter** button next to Play / Hold. Its sound engine is unchanged.

## Version 2.50: frequency from the very top

- **Fréquence dès le haut, régulière jusqu'au fond** (*Le son*, off by default): the frequency no longer follows the gesture curve, whose start is soft. It moves at an even speed from the moment the descent leaves the top until it reaches the bottom, and comes back the same way during the rise. The change glides in and follows shape changes with the same 1.5 s crossfade.

## Version 2.49: the release ends as the rise begins

- The lips' release no longer starts at the bottom. It starts during the descent and ends, with the lips closed again, exactly when the rise begins. Its length is still *Durée du relâchement*; if the descent is shorter than that, the release is shortened to fit. On a cycle with a squeeze, the squeeze replaces it.

## Version 2.48: slow lip release

- **Durée du relâchement (au fond)**: the lips' release at the bottom has its own duration, 0.3 to 3 s (default 1.2 s, was about 0.2–0.4 s). It is a slow, soft dip. The closure at the top keeps its short duration (*Durée de la fermeture*).

## Version 2.47: the pair (out and back) and handles on the drawing

- **Entre-deux** (shown when *Alternance* is on, 25–75 %): where the strong moment between the two movements sits in the pair. Earlier means a quick first movement and a slower return; at 50 % both last the same.
- **Arc de la paire** (0–100 %): intensity and frequency rise to the entre-deux and fall back, weakest at the start and end of the pair (down to 65 % intensity at 100 %). At 100 % the frequency follows the arc (rest → strong → rest) instead of each movement. Both use smooth half-cosines with no corner, and both glide in.
- **Handles on the movement drawing**: drag the white dot to move the bottom (descent shorter or longer), the bars to lengthen the holds at the top and at the bottom, and the orange dot to move the entre-deux. The sliders follow, and the sound changes gently as with the sliders. Horizontal drags only, so the page still scrolls on a phone.

## Version 2.46: the gesture slows down for the squeeze

- When a squeeze is due (decided at the start of the cycle), the gesture slows down gently as it nears the bottom. The lips close at the lowest point, then the gesture lifts off again gently. The slowdown is a smooth bell around the bottom, sized to the squeeze duration: the time spent near the bottom is roughly 2–4× longer than usual.

## Version 2.45: squeeze at the bottom

- **Écrasement au fond** (*Le mouvement*, under Lèvres et langue): now and then, every 3 to 10 cycles at random, the lips close slowly at the lowest point of the gesture. It is a soft sin² press that fills the dip and goes a little past the peak (up to 115 %), a little lower in pitch (−50 Hz), and then lets go. It replaces the lips' release at the bottom for that cycle.
- **Durée de l'écrasement**: 0.4 to 2 s (default 0.9 s).

## Version 2.44: model 1.61 back to a pure sine

- Model 1.61 no longer adds bite (pure sine, like v1.61) and no longer alternates the gesture with its mirror. Choose 1.61 again to apply it.

## Version 2.43: closer to 1.61, new drawing (contributed version)

- **Model 1.61 drifts like v1.61 did**: the pace takes a new random step about every 6 s and glides smoothly between steps (no long plateaus). Depth follows the pace: 28 % when slow, about 8 % at 1 /s. The rhythm status reads « dérive ».
- **Model 1.61 settings** follow the v1.61 screenshots: 450–650 Hz, depth 28 %, 0.25–1 /s, alternation on, stops, deep strokes, 10-minute rise, a light bite (10 %).
- **New drawing**: the ring's place on the rod is only the depth reached, read on a 0–40/60 % ruler. Frequency and intensity change its look (tightness, glow, shimmer), not its place. The right graph now shows the intensity played over the last 10 s, coloured by frequency, with stops (amber) and deep strokes (violet). In stereo, the two electrodes light up with their channel and balance.

## Version 2.42: balance

- **Balance gauche ↔ droite** (*Stéréo et sortie*, −100 … +100 %, step 2): lowers one channel to even out the two outputs. The side you move toward keeps its full strength and the other one is reduced (at +30 %, left is at 70 %). It works in mono and in stereo, glides in over 0.3 s, and is kept when choosing a model, like intensity.

## Version 2.41: lips and tongue

New in *Le mouvement*, under *Lèvres et langue*. Both are off by default, so the models are unchanged.

- **Lèvres** (0–100 %): a soft tap tied to the gesture. At the arrival at the top, the lips close: a brief pressure (up to +30 % intensity and 80 Hz lower). At the arrival at the bottom, the suction lets go: a small dip (up to −50 %, 40 Hz higher), slightly longer. *Où, les lèvres*: both ends, closing only, or release only. *Durée de la tape*: 60–300 ms (default 140).
- **Langue** (0–100 %): small double flicks at random moments during the strong moment; more frequent and a little stronger as the slider rises.
- Each tap is a sin² bump (no corners), so no clicks. The ring tightens on a closing tap and opens on a release.

## Version 2.40: the 1.61 model reproduces your 1.61

Recording the 1.61 page with the settings actually used (Va-et-vient 0.25–1 /s, depth 28 → 8 %, *Présence au fond* 50 %, 650 Hz, volume 100 %, custom curve) showed that its softness comes from a **light dip (≈15 %)** with a **large frequency drop at the bottom (≈620 → 500 Hz)**, and from a **lower output level**: at 100 %, v2 was about twice as strong (+6 dB).

- **Volume like 1.61**: linear, and 100 % now gives the same level as 1.61 at 100 %. Intensity values from before feel different: re-adjust by ear.
- **1.61 model** = your 1.61: curve fitted to your custom curve (long hold at the strong moment, fast descent, slow rise; 1.8 % RMS), 500/620 Hz, depth 15 %, pace 0.25–1 /s, no hésitation, light variations, no *geste plus court*.
- Measured: level, dip (rest at 85–86 % of the peak) and frequency (≈500–620 Hz, following the intensity) match the 1.61 recording.

## Version 2.39: the softness of 1.61

Recording both versions showed three differences: v2.38 dipped twice as deep (rest at 50 % of the peak vs 79 %), moved the frequency with every gesture, and had sharper corners. Fixes:

- **Fixed depth**: the dip played is the dip set, whatever the pace (it used to grow up to ×2.3 at slow paces). *Plus rapide = geste plus court* now only shortens the frequency travel.
- **Steady frequency by default**: models now use nearly equal frequencies (590/600 Hz; 1.61: 640/650 Hz). A wider frequency span is still available in *Le son*.
- **Rounder corners**: the played curve is smoothed over about 6 % of the cycle (was 2 %), so starts and arrivals blend.

Measured with default settings: rest/peak 0.78 (v1.61: 0.79), envelope changes slightly slower than v1.61, no clicks.

## Older version kept online

- **v1.61** (presence at the bottom: the carrier gets lower as the stroke goes down) is served unchanged at https://tibalotte.github.io/Wave-generator-mobile/v161/. It keeps its own saved settings, separate from the current app.

## Version 2.38: two things move the ring toward fond

- The ring's place on the rod now combines **both** drops: the drop in intensity (60 % dip = the whole rod) and the drop in frequency below the higher of the two frequencies (150 Hz lower = the whole rod). They add up without going past *fond*. High and strong = at *bout*.
- So with the frequencies swapped (low at the strong moment, high at rest), the ring spends more time toward *fond* at the top of the cycle and comes back toward *bout* at rest, as the sensation does.

## Version 2.37: drawing shows intensity, colour shows frequency

- **Small cycle graph** = the intensity actually played over one cycle. *Profondeur* lifts the bottom: at 0 the line is flat, at 60 % it uses the full height. The Hz labels are gone. The **colour and thickness** of the line show the frequency at each moment: low = blue and thin, high = warm orange and thick. *Fréquence en aller-retour* shows as orange coming back at the bottom.
- **Ring**: its travel along the rod follows the played intensity (low depth = short travel; 0 = it stays at *bout*). Its **colour** and diameter follow the frequency (same blue → orange scale); its thickness and glow follow the intensity; it still shivers with the grain.

## Version 2.36: simpler screen, phone first

- **Main screen = essentials**: Modèle (with the list of modified settings and *Revenir au modèle*), Rythme (slowest / fastest), **Profondeur** (moved here) and *Mes réglages* on one line.
- **Phone**: a fixed bottom bar holds **intensity − / +** (hold to repeat), **Démarrer / Stop** and **Figer**; the drawing stays at the top. The intensity slider shows only on a wide screen.
- **Four sections, grouped by sensation**, one open at a time on a phone:
  - **Le mouvement**: holds, descent, *Affiner les pentes* (the four start and arrival slopes, hidden unless asked for or modified), décalage, alternance.
  - **Le rythme dans le temps**: tendance, montée sur la séance, stops, deep strokes, waves, hésitation, variations.
  - **Le son**: both frequencies, swap, round trip, *geste plus court*, presence at rest, mordant, grain.
  - **Stéréo et sortie**: stereo, left → right shift, output device.
- Each section title shows how many of its settings differ from the model (● 2), and a **↺ Remettre cette section comme le modèle** button appears inside.
- **Finesse du grain** now goes down to 0.5 Hz (0.5–40 Hz): very slow, a soft swell.

## Version 2.35: never lose track of a setting, lighter screen

- **Models reset everything** except intensity, the audio output and the name of *Mes réglages*. Stereo and *Garder la présence au repos* are now reset too.
- **Modified settings are marked**: every setting that differs from the chosen model gets an orange dot in front of its name, and its panel title gets one too (handy on a phone, where panels are closed). Under the model, a line lists them ("3 réglages modifiés : …") with a **↺ Revenir au modèle** button.
- **Explanations hidden by default**: the help texts under the settings are hidden; the **? Explications** button (top right) shows them again. Live states (fades) stay visible.
- **⇅ Inverser les deux fréquences** (Fréquences panel): swaps the rest and strong-moment frequencies in one click, gliding. Used with *Fréquence en aller-retour* at 100 %, it gives the mirror effect (e.g. 580 → 680 halfway down → 580 at the bottom → 680 halfway up → 580).
- The cycle graph always puts the higher frequency at the top, even when the two are swapped.

## Version 2.34: honest round-trip hint

- Below 100 %, the *Fréquence en aller-retour* hint now gives the real values: how low the frequency goes during the descent and how high it comes back at rest (the bump). At 100 % it goes all the way to *Fréquence au repos* halfway and back to *Fréquence au moment fort* at rest.

## Version 2.33: frequency round trip

- **Fréquence en aller-retour** (Fréquences et profondeur panel, 0–100 %, default 0, reset by the models). At 100 % the frequency no longer follows the gesture from the strong moment to rest. It starts at *Fréquence au moment fort*, reaches *Fréquence au repos* halfway down the descent, comes back to the strong-moment frequency at rest, then does the same round trip on the way up. Swap the two frequencies to get the opposite.
- "Halfway" is measured on the played curve, so it follows the shape (descent %, holds, slopes). The turn is rounded (cosine), never a V. In-between values blend the two behaviours, and every change glides over about 2.5 s.
- The gesture itself (intensity, ring position) is unchanged; the ring diameter and the cycle graph show the round-trip frequency.

## Version 2.32: no sound, no motion

- When nothing is heard (stopped and the fade-out finished, or intensity at 0), the drawing stays still: the ring, the cycle dot and the curves freeze where they are. It moves again as soon as sound comes back (including during the fade-in and fade-out). Settings changes are still redrawn.

## Version 2.31: the ring drawing

- **Position of the ring on the rod** = position in the cycle (the played gesture): strong moment toward *bout*, rest toward *fond*. The travel gets shorter when the pace speeds up (*Plus rapide = geste plus court*).
- **Diameter of the ring** = heard frequency: the higher the frequency, the more it closes; the lower, the more it opens. The rod dips slightly under it when it is closed.
- **Grain** makes the ring shiver, with a faint halo, according to the grain amount and its zone in the cycle.

## Version 2.30: presence at rest

- **Garder la présence au repos** (Fréquences et profondeur panel, off by default): sets a floor, *Le repos ne descend pas sous* (5–60 % of intensity, default 15 %). The dip of the curve never takes the rest level below it. At low intensity the dip shrinks; at or below the floor there is no dip at all and only the frequency moves. As intensity rises, the dip gets back to its set depth. Set the floor where you can barely feel the signal.
- The hint shows whether the dip is limited at the current intensity. The option and its floor are kept when choosing a model, like intensity. Changes glide over about 2.5 s.

## Version 2.29: where textures apply, panel order

- **Où, le mordant / Où, le grain**: each texture can apply *Partout* (everywhere), *Au moment fort* (full at the top, fading on the way down), *Au point bas* (full at rest, to add presence there) or *En mouvement* (full in the middle of the descent and the rise, smooth at the top and bottom). The zone follows the played curve, so it adapts to every shape setting (holds, hésitation, stops, décalage, alternance, stereo). Changing the zone glides over about 2.5 s. Defaults: mordant at the strong moment, grain everywhere. The old "le mordant suit le geste" switch is converted automatically.
- **Panel order**: Forme de l'impulsion, then Pilotage du rythme, then Fréquences et profondeur, then Sortie audio. On a wide screen, Forme sits on the left, Fréquences and Sortie on the right, and Pilotage across the full width below.

## Version 2.28: carrier texture

Two settings in the Fréquences et profondeur panel. Both are off by default, and choosing a model resets them.

- **Texture : mordant** (*Lisse → Mordant*): rounds the sine toward a square with soft corners (soft saturation). The peak stays the same, but harmonics are added, so the sensation is more present and has more bite. *Le mordant suit le geste* (on by default) makes it full at the strong moment and smooth at rest; off, it is constant.
- **Texture : grain** (*Aucun → Marqué*): a gentle fast pulse of the amplitude (up to 60 % dip) that gives a shimmer or tingle. *Finesse du grain* goes from 5 Hz (slow, undulating) to 40 Hz (fine, shivering). The peak is unchanged; the average level is a bit lower.
- Every texture change glides in over about 2.5 s. The panel summary shows "texture" when one is active.

## Version 2.27: session waves

- **Vagues de séance** (Pilotage du rythme panel, *Aucune → Marquées*, off by default): over several minutes the effort (depth of the pulse and frequency span) slowly rises, then recedes, like waves. At 100 % the effort goes from ×0.5 to ×1.5; at 50 %, from ×0.75 to ×1.25. Intensity (volume) is never touched.
- **Durée d'une vague** (2–10 min, default 5): each wave lasts this long ±20 %, chosen at random, so they never feel mechanical. A session starts at the bottom of a wave. *Figer* pauses the wave. The hint below shows whether the wave is rising or receding, and the current effort.
- Waves are independent of *Tendance*: tendance moves the pace (slower or faster), waves move the effort. Waves work the same with a downward or an upward tendance.

## Version 2.26: stereo

- **Stéréo** (Forme de l'impulsion panel, off by default): the left channel plays the gesture of the head, the right channel the same gesture of the feet, shifted by *Décalage gauche → droite* (−50 … +50 % of a cycle, default 25 %; positive = left first). Each channel has its own frequency and amplitude; at 50 % the two channels are in opposition. Turning stereo on or off and changing the shift glide in over about 2.5 s. In mono both channels stay identical. The stereo switch is kept when choosing a model; the panel graph shows the right channel dashed.

## Version 2.25: fades and personal settings

- **Fades**: Démarrer fades the sound in over 4 s and Stop fades it out over 4 s (smoothstep). Pressing Démarrer again during a fade-out resumes from where it is, without a jump. The line under Intensité shows the fade progress.
- **Mes réglages** (pilot column, under Modèle): *Enregistrer* saves every setting (model, movement, frequencies, rhythm, pilot) under a name; picking it from the list brings it back smoothly; *Supprimer* deletes it. Intensity and audio output are never saved or changed. « modifié » shows when the current settings differ from the chosen one. Stored in the browser (localStorage, key `wg2mine`).

## Version 2.23: duplicates removed

- *Le creux* (Largeur, Hauteur, Forme des côtés, v2.11–2.22) is removed: Hauteur did the same as Fréquence au repos + Profondeur, Forme des côtés and Largeur the same as the hold and start/end sliders. A light fixed rounding (2 % of the cycle) still keeps every turnaround round. The models were refitted to sound as in v2.22 (RMS difference 1–2 %): Pieuvre 25 / 54 / 5–40 / 11 / 0–10, Succion 5 / 41 / 15–0 / 19 / 0–0, Baleine 0 / 59 / 10–0 / 11 / 0–5, 1.61 7 / 24 / 30–65 / 16 / 90–0 + Alternance (Tenue en haut / Descente / descent start–end / Tenue au fond / climb start–end).
- *Ampleur selon le rythme* and the automatic depth scaling are merged into one setting, **Plus rapide = geste plus court** (0–100 %, default 60 %): frequency span × (0.25 / pace)^(1.2 × k), never below 25 %, and depth × (0.5 / pace)^(1.5 × k), at most 60 % (k = 60 % gives the previous behaviour). At 0 the gesture stays the same at any pace.
- The *Manuel / Automatique* choice is removed: *Le plus lent* and *Le plus rapide* sit under Rythme in the pilot column; equal values = constant pace (old manual settings are converted). The panel is renamed *Pilotage du rythme*.

## Version 2.0: back to basics

Version 2.0 starts over from a clean base. Everything from 1.x (variations, levels, events, stereo modes, curve editor) was removed. Features will be added back one at a time.

### Layout (v2.13)

The page follows the layout mock-up: a **pilot column** (Impulsion, the shaft-and-ring drawing, Intensité, Rythme, session bar, Démarrer / Figer) and **panels**: Pilotage automatique, Forme de l'impulsion, Mouvement de la pieuvre, Fréquences et profondeur, Sortie audio. On a computer (≥ 900 px) the pilot column stays in view and all panels are open (2 × 2 grid); on a phone the panels are accordions, one open at a time, and Démarrer / Figer sit in a fixed bottom bar. Since v2.21, on a phone the drawing (shaft, ring and cycle curve) stays pinned at the top of the screen; the panels scroll underneath. Shortcuts: Space = start / stop, F = Figer, ↑ ↓ = intensity ± 2 %. The intensity slider only moves by dragging its knob.

New in v2.13 (all off by default except Automatique, so the sound is unchanged until you touch them):
- **Manuel / Automatique**: Manuel = one fixed pace (glided to slowly); Automatique = the plateau-and-glide range (bar with the current pace).
- **Pace changes by hand** (v2.16): moving the manual pace or a range bound so the current pace falls outside it glides there in 4.5 s (smootherstep), e.g. 1 → 0.1 Hz in 4.5 s instead of about a minute; also while Figé. Automatic plateaus and glides keep their slow timing.
- **Figer**: freezes the automatic pace (and the session clock) where it is.
- **Tendance** (−50 … +50): new plateaus lean toward the slow or the fast end of the range. Strengthened in v2.24: targets are drawn as lo + band × random^(2^(−tendance/12.5)), and the rule that a new plateau must move away from the current one (35 % of the range) relaxes with the tendance (down to 5 % at ±50); with a tendance the pace stays on its side instead of bouncing to the other end. Simulated over 1 h at 0.2–0.6 Hz, average pace: 0.27 Hz (−50), 0.34 (−25), 0.39 (0), 0.50 (+25), 0.56 Hz (+50).
- **Montée sur la séance** (5–45 min): the pace window moves from the slow end (Calme) to the fast end (Sommet, at 70 % of the session) then partly back (Retour); a dot shows the progress.
- **Arrêts au moment fort**: now and then (up to 30 % of cycles) the motion slows smoothly to a stop at the top of the stroke, holds 1.5–4 s, then resumes.
- **Coups profonds**: now and then (up to 25 % of cycles) a fuller stroke: deeper dip (× 1.4) and wider frequency span (× 1.3), depth still capped at 60 %.
- **Ampleur selon le rythme** (v2.14, Fréquences et profondeur panel, 0–100 %, default 60 %): like a fish or an octopus swimming, the faster the pace, the shorter the stroke. Full span up to 0.25 Hz, then the frequency span is multiplied by (0.25 / pace)^(1.2 × setting), never below 25 %. The strong moment (top frequency) stays; the bottom of the dip comes up. The ring travel and the cycle graph shrink with it. (The amplitude depth already followed the pace since v2.4.)
- **Descente** (replaces the Baleine-only slider, which is now fixed at 62 %): stretches the time from the top to the bottom of the dip, up to 85 % of the cycle, and shortens the climb accordingly. No effect on 1.61 (two pulses per table).

### Controls

- **Modèle** (v2.18; before, *Impulsion* with four separate pulse shapes): Pieuvre, Succion, Baleine and 1.61 are now starting points of one adjustable gesture. Choosing one sets the *Le mouvement* sliders (1.61 also sets 520 → 650 Hz, depth 16 %, rhythm 0.4–0.6 Hz). Since v2.22 a model is a complete setting: every other parameter (creux, frequencies, depth, amplitude, rhythm, automatic pilot, natural variations) also returns to its default value; only the intensity and the audio output are kept. All values glide in smoothly. Then everything can be adjusted, and the name shows « (ajusté) » as soon as any setting differs from the model. The model values were fitted to the v2.17 curves (RMS difference 1–2 %), so each model sounds as before:

  | Model | Tenue en haut | Descente | Descente départ / arrivée | Tenue au fond | Remontée départ / arrivée | Alternance |
  |---|---|---|---|---|---|---|
  | Pieuvre | 35 % | 62 % | 0 / 60 | 11 % | 0 / 20 | no |
  | Succion | 15 % | 39 % | 0 / 20 | 18 % | 0 / 20 | no |
  | Baleine | 0 | 62 % | 0 / 0 | 0 | 0 / 0 | no |
  | 1.61 | 16 % | 23 % | 0 / 20 | 7 % | 100 / 0 | yes |

  (v2.20 values, refitted to the v2.17 curves: RMS difference 0.7–1.6 %.)

- **Forme de l'impulsion — Le mouvement** (v2.18), for every model. Since v2.20 the panel's graph, at its top and kept in view while scrolling, shows the curve actually played (blue), updated with every setting of the panel (creux included); with a wave delay it also shows the head (orange) and feet (grey). The gesture: hold at the top → descent → hold at the bottom → climb → hold at the top; every segment starts and ends with zero slope (never a V).
  - *Descente*: share of the moving time spent going down (20–85 %); the climb gets the rest.
  - *Tenue en haut* (0–50 % of the cycle) and *Tenue au fond* (0–30 %).
  - *Descente : départ / arrivée au fond* and *Remontée : départ / arrivée en haut* (v2.20, each 0–100, Doux → Fort; replaces the two *Élan* sliders of v2.18–2.19): the start and the end of each movement are set separately, so every combination exists (soft–soft, strong–soft, soft–strong, strong–strong). Each movement is a cubic Hermite curve whose start and end speeds go from 0 (soft) to 2.5 (strong); a light final rounding (2 % of the cycle) keeps the turnarounds round even when a start or an end is strong.
  - *Décalage de l'onde* (0–90 %, now for every model): the body (head … feet) makes the same gesture, each part a bit later, head weighted most; what is played is the sum, from all at once (0) to a wave running along the body (snake). A graph shows the head (orange) and feet (blue) gestures and the playing position. It replaces the v2.1–2.17 octopus-only settings (*Onde*, *Poussée*, *Décalage*).
  - *Alternance*: the gesture, then the same played backwards (two pulses per table), as in 1.61.
  - The v2.13 *Descente* stretch and the Baleine-only descent are replaced by *Descente* above.
- **Le creux** (v2.12; v2.11 had a single *Adoucir le creux*), three settings applied to every shape, shown on the graph:
  - *Largeur* (0–100 %, default 40 %): the pulse is smoothed then brought back to full height, so the dip gets wider, with a slower descent and climb.
  - *Hauteur* (20–100 %, default 100 %): how far the dip goes down toward the rest values (frequency and amplitude).
  - *Forme des côtés* (−50 to +100, default +50): the curve of the sides (power 2^(x/100)). Negative = sides held high, pointier dip (still rounded at the bottom); positive = sides lowered, round U bottom.
- **Naturel** (v2.2), all light and smooth:
  - *Hésitation avant l'impulsion*: the motion slows down gently around the rest point before each push, by a different amount each cycle (sometimes almost none).
  - *Variations*: each new cycle draws small random changes: cycle length ± 3 % (± 7 % before v2.8), and the effort of the stroke ± 15 % (applied together to depth and frequency span, since v2.5), followed smoothly (1.2 s). Since v2.4 both frequencies (± 18 Hz) and the effort (depth and frequency span, ± 25 %) also drift slowly (sums of 30–90 s sines). A live line shows the values being played.
  - (The *Montée et descente* session arc of v2.2–2.7 was replaced by the rhythm plateaus in v2.8.)
  - *Baleine* (v2.5): a round, regular undulation with no plateau and no drop. Each half is a half cosine (zero speed at top and bottom). *Descente* sets the share of the cycle spent going down (50–80 %, default 62 %), so the descent is long and even.
  - *1.61* (v2.6): the Va-et-vient curve of version 1.61 (Catmull-Rom spline), in alternation: the stroke, then the same stroke played backwards (the table holds two pulses). The turnaround point is slightly rounded. Choosing it also sets its values: 520 → 650 Hz, depth 16 %, rhythm 0.5 /s.
- **Intensité**: volume. Jumps over 12 % are refused; − / + step by 1 % (faster when held).
- **Rythme** (v2.8, shown in Hz since v2.13): a range, *Le plus lent* to *Le plus rapide* (0.1–1 pulse/s, default 0.2–0.4). The pace holds steady plateaus (15–50 s), then glides slowly and smoothly (smootherstep, 15 s and more) to another pace in the range, and so on; it never exceeds 1 /s. A live line shows the plateau or the glide. Equal values = constant pace.
- **Fréquence au repos / au moment fort**: the carrier frequency at the bottom and at the top of the pulse (default 550 → 600 Hz).
- **Profondeur** (v2.4): how much the amplitude dips at rest, set for 0.5 pulse/s (0–60 %). It adjusts itself to the pace: depth × (0.5 / rhythm)^0.9, never above 60 %, so faster means shallower and the sensation never drops out. The ring dims with the played amplitude and the cycle graph shows the intensity curve (dashed).

- **Sortie audio** (v2.10, computer browsers): picks the output device (e.g. the Stereostim box instead of the speakers). The choice is saved and applied even if made before Démarrer; if that device is unplugged, sound goes to the default output and comes back when it is plugged in again. Device names only appear after a one-time microphone permission (button *Afficher le nom des sorties*); the microphone is released immediately. Hidden where the browser can't route Web Audio (iPhone, Firefox).

**Smooth changes** (v2.17): every change glides in. Frequencies, depth, *Variations* and *Ampleur selon le rythme* follow over about 2.5 s; intensity over 0.3 s; a manual pace change over 4.5 s. Any change of pulse shape or of a shape setting (width, height, sides, descent, octopus settings) crossfades over 1.5 s (smoothstep) starting from the curve actually being played, even if a previous crossfade is still running. Switching to or from 1.61 (two pulses per table) also glides the pulse length over 1.5 s.

Both channels get the same signal. Since v2.8, frequency and depth changes made by hand glide in over about 2.5 s and intensity over 0.3 s; switching pulse shape crossfades over 0.4 s.

### Display

Since v2.7 the drawing shows what is actually heard: the engine reports its real frequency, amplitude and position in the stroke, and the page shows the values at the moment the sound leaves the speaker (output latency included). The ring's position on the shaft is the heard frequency (higher = toward the tip, with a margin for the slow drift); it squeezes and glows with the speed of the frequency change, dims with the played amplitude, the shaft dips under it, and fading echoes trail behind it on the side opposite to its motion. The small graph shows the stroke (one cycle, or two pulses for 1.61) with the current point and the intensity curve (dashed).

### iPhone

Playback goes through the silent switch (audio session « playback ») and the screen stays on while playing (Wake Lock).

### Android

The Android wrapper (`android/`) is kept but its automatic build is paused; it can be run by hand from the Actions tab. Version 1.x (last: 1.86) stays in the git history.
