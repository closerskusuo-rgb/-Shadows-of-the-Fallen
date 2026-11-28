# Animation & Katana Production Lock

## Production rule
The playable build has exactly three obtainable katana variants at most. No fourth katana, reskin-only duplicate, or random weapon drop may be added without changing this design lock. The Nameless Ronin's armor, kabuto, broken crescent crest, red sash, mantle, body proportions, and silhouette remain consistent across all animations and stages.

## The three katana

### 1. Worn Katana — starting weapon
- Story: the ronin's old, familiar blade.
- Silhouette: modest-length, slightly weathered single-edged blade; dark wrapped hilt and plain iron guard.
- Combat identity: balanced and responsive.
- Light attack: quick horizontal cut.
- Heavy attack: committed diagonal cut with moderate recovery.
- Gameplay: baseline stamina cost, reach, damage, and recovery.

### 2. Ashen Fang — heavy weapon
- Story: forged from iron recovered near the burned royal armory.
- Silhouette: visibly broader spine and heavier tip, soot-darkened steel, restrained ember-colored hamon; not oversized.
- Combat identity: slow, deliberate, high impact.
- Light attack: short heavy draw-cut; slower than Worn Katana.
- Heavy attack: two-handed overhead cleave with a strong impact pause.
- Gameplay: highest damage and stagger, highest stamina cost, longest recovery, slightly shorter effective reach.

### 3. Moonlit Edge — swift weapon
- Story: a temple-forged blade associated with the spirits beneath the Sunken Temple.
- Silhouette: slim pale-steel blade, understated blue-green temper line, dark blue-grey scabbard.
- Combat identity: fast precision and controlled follow-up.
- Light attack: quick rising cut followed by a distinct second-beat follow-up when timed.
- Heavy attack: flowing thrust-and-return cut; lower stagger than Ashen Fang.
- Gameplay: lowest stamina cost, fastest recovery, lower per-hit damage, slightly longer reach.

## Animation deliverables
Every animation uses a consistent pivot, foot baseline, canvas size, palette, and silhouette. No frame may change the helmet, crest, armor layout, sash position, mantle length, or body proportions.

### Ronin
- Idle loop: 4 frames; subtle breathing, mantle movement, blade sheathed.
- Walk: 6 frames; controlled foot placement.
- Run: 8 frames; forward lean and mantle trailing.
- Katana draw: 4 frames; left-hip draw, one-shot.
- Light attacks: weapon-specific; Worn 4 frames, Ashen 5 frames, Moonlit 5 frames.
- Heavy attacks: weapon-specific; Worn 6 frames, Ashen 8 frames, Moonlit 6 frames.
- Dodge/roll: 6 frames.
- Parry: 4 frames, with a distinct successful-parry spark.
- Hit reaction: 3 frames.
- Death: 6 frames.
- Healing: 5 frames, with a committed flask-use pose.

### Enemies and bosses
Each enemy family receives idle, locomotion, telegraph, active attack, recovery, hit, and death poses. Telegraphs must be visually distinguishable from active frames.
- Hollow Peasant, Ashen Guard, Bell Husk.
- Drowned Acolyte, Tide Wraith, Shrine Leech.
- Bellbound Archer, Iron Penitent, Ashen Duelist.
- Hollow Guardian, Drowned Abbot, Ashen General: dedicated phase-transition and signature-attack animations, not generic recolors.
- Mimic: convincing closed-chest idle, readable eye/hinge tell, awakening unfold, lunge, recovery, stagger, and death.

## Implementation requirements
- Store sprite sheets under app/src/main/assets/sprites/ and keep frame metadata in code or a small atlas manifest.
- Use nearest-neighbor sampling; disable filtering and mipmapping for pixel-art sprites.
- Animation timing is delta-time based, not tied to device frame rate.
- Keep a separate attack hitbox active only on designated active frames. Wind-up and recovery frames must not deal damage.
- Hit-stop, hit flash, dust, slash arcs, sparks, and boss phase effects are separate layers.
- Weapon selection changes both the sprite/weapon overlay and combat timing/stat profile.
- Touch controls remain usable in landscape on small Android screens.
- Preserve readable enemy telegraphs, stamina commitment, punish windows, and boss phase rhythms. Difficulty is tuned through playtesting, not inflated enemy HP.

## Acceptance checklist
- All three katana variants are visually distinguishable in gameplay and inventory.
- Each weapon has visibly different light and heavy attack animations.
- No weapon exceeds the three-variant cap.
- Ronin identity remains stable in every frame and stage.
- Every enemy/boss telegraph and active attack can be distinguished.
- No attack damages outside its active frames.
- Animation playback is consistent at variable frame rates.
- Android debug APK builds and the combat loop is tested on-device before being called complete.

## Asset status
A first Ronin sprite-sheet concept has been generated for visual direction. It is not yet integrated or approved as a runtime atlas. Enemy, boss, Mimic, environment, and weapon-specific final sprite sheets remain production work.


## NPC and creature animation coverage
Story NPCs and non-hostile spirits are included in the animation pass; they must not be treated as static background props.
- **Blind Monk:** 4-frame breathing idle, hood/robe sway, prayer-bead hand motion, and a short greeting/pointing gesture when dialogue is implemented. Keep his bowed, blindfolded silhouette and ash-grey robe consistent.
- **Lady Akari:** reserved royal-heir silhouette in layered travel robes, damaged ceremonial hair ornament, cautious idle, walk, turn, and memory-echo dissolve. Do not reveal her full story through animation alone.
- **Temple Spirit:** floating idle, gentle drift, pulse/fade, and dissolve. Blue-green light only; no hostile attack animation.
- **Mimic chest:** subtle breathing and lid twitch while disguised, hinge-jaw unfold on awakening, lunge, recovery, stagger, and death. The pre-awakening tell must remain readable but not obvious.
- **Ambient world actors:** prayer strips, hanging bells, lantern flames, water ripples, drifting ash, and cloth banners use low-cost looping motion tied to delta time.

## Current implementation checkpoint
The Canvas prototype now has procedural movement/pose motion for the ronin and enemy families, an animated Blind Monk presence in the Ashen Outskirts, a drifting Temple Spirit in the Sunken Temple, and a breathing/twitching Mimic chest tell. These are runtime placeholder animations built from Canvas primitives. They are not final pixel-art sprite sheets, do not yet include full NPC dialogue/action sequences, and have not been device-tested. Dedicated sprite sheets and complete boss signature animation sequences remain required.


## Boss-specific motion pass — implementation checkpoint (2026-11-28)

Bosses must never share a single attack pose or rhythm. The current Canvas runtime now branches into dedicated signature poses and attack rhythms:

- **The Hollow Guardian:** shield-forward brace and naginata lift; phase II visibly breaks the ward and shortens the wind-up. Its attacks are deliberate, heavy, and leave a recovery beat.
- **The Drowned Abbot:** censer-chain swing with a lateral sweep; phase II uses a longer ritual wind-up and spectral twin floor-wave lanes. The arena cue is low and horizontal rather than the Guardian's overhead weapon tell.
- **The Ashen General:** odachi angle changes with a three-beat sequence; phase II speeds up the sequence and exposes a brief helmet/face reveal cue. The delayed third beat is the punish opportunity.

Normal enemy families now have separate weapon/limb pose branches: peasant sickle, guard blade, Bell Husk dive posture, Tide Wraith spectral pulse, Leech crawl/grab silhouette, Acolyte ritual thrust, Bellbound Archer bow draw/aim line, and Iron Penitent overhead slam. Blind Monk and Temple Spirit retain their distinct ambient motion; a Lady Akari memory-echo silhouette has been added to the Bell Tower scene.

**Honesty gate:** these are procedural Canvas poses and timing variations, not final pixel-art sprite sheets. Full hand-authored frame sequences, NPC dialogue/interaction, weapon-specific sprite overlays, and on-device combat validation are still outstanding. A boss is not considered finished until its tells, active frames, recovery, phase transition, and punish windows have been tested on an Android device.


## Boss silhouette pass — 2026-11-28
The runtime now renders the three bosses through separate silhouette routines instead of the shared generic body block:
- **Hollow Guardian:** broad gate-captain plate, planted heavy stance, raised ward shield that rotates into the wind-up, broken-ward marks in phase II.
- **Drowned Abbot:** floating ceremonial robe, hood and blindfold detail, moving censer glow, stronger spectral halo in phase II.
- **Ashen General:** narrow royal-blue duelist profile, ivory cloak movement, restrained helmet line and phase-II cloak reveal.

These are still procedural Canvas drawings. They improve boss readability and animation identity in the prototype, but do not replace final pixel-art frame sheets or device playtesting. Do not mark boss animation complete until each boss has tested idle, locomotion, telegraph, active attack, recovery, hit reaction, phase transition, stagger and death sequences.


## Boss strike and recovery animation pass — 2026-11-28
Runtime Foe state now tracks a distinct active-strike window and recovery beat for boss attacks, separate from wind-up. Dedicated Canvas cues are emitted only during the active beat:
- **Hollow Guardian:** naginata strike extension and a broad amber sweep arc; longer planted recovery.
- **Drowned Abbot:** censer-chain whip and wide low twin-waterline pulse; longest ritual recovery.
- **Ashen General:** odachi follow-through arc with a short, sharp active window; compact duel recovery.

These are procedural timing and pose layers, not completed hand-drawn sprite animation. Boss encounter acceptance still requires on-device verification of telegraph clarity, hit timing, dodge/parry fairness, recovery punish windows, and phase transitions.



## Boss animation pass — defeat and phase transition update (2026-11-28)
The Canvas prototype now keeps defeated bosses visible for a dedicated death beat before the stage advances. Each boss has a different fall direction and weapon/prop silhouette during the defeat sequence:
- Hollow Guardian sinks with its ward shield and naginata.
- Drowned Abbot collapses with the censer-chain and fading water light.
- Ashen General falls as the odachi and ivory cloak trail away.
Phase-transition effects are now boss-specific: fractured ward shards for the Guardian, expanding water/bell rings for the Abbot, and a sweeping amber arc/helmet reveal for the General.

These remain procedural runtime animation passes. They are not final hand-authored pixel-art sprite sheets. The remaining completion gate is to author and integrate full frame-by-frame sprite atlases, verify all attack active/recovery timings against gameplay, and pass Android compilation plus on-device playtesting. Do not label boss animation production complete until those gates pass.
