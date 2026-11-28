# SHADOWS OF THE FALLEN — Enemy, Boss & Chapter Bible

## Visual continuity lock
**The Nameless Ronin** is always the same person: a lean adult samurai, charcoal-indigo lamellar cuirass, faded crimson waist sash, short torn dark-red shoulder mantle, dark hakama, weathered iron kabuto with a broken crescent crest, and one old katana with a pale steel edge and dark scabbard. His face remains mostly shadowed. No modern gear, no oversized fantasy armor, no changing hair/helmet between stages. The red sash and broken crescent crest are the silhouette identifiers. The blade is carried at the left hip and drawn in combat.

## Visual language
2D side-scrolling dark-fantasy pixel art. Muted charcoal, ash-grey, indigo and weathered bronze; crimson is reserved for the ronin's sash and important story beats. Blue-green spectral light belongs to the Sunken Temple. Sickly amber light belongs to the Bell Tower. Enemies are readable silhouettes first, ornament second. No photorealistic or low-poly style drift.

## Chapter I — The Ashen Outskirts
### Opening Stage — The Village That Waits
**Narrative beat:** The ronin wakes beside a dying shrine. The village is empty, but its defenders still perform their final orders. The first boss is not evil; it is still protecting the dead villagers.

- **Hollow Peasant:** hunched villager in ash-stiff clothes, broken farming sickle; slow two-step lunge. Teaches spacing.
- **Ashen Guard:** rusted lamellar guard with chipped wakizashi; short guard stance, then a committed horizontal cut. Teaches parry timing.
- **Bell Husk:** thin corpse wrapped in prayer strips; waits under a collapsed roof and dives from a short distance. Teaches awareness.
- **Boss — The Hollow Guardian:** former village gate captain in cracked charcoal armor, a heavy naginata and a wooden ward shield. Phase I: shield shove and broad naginata sweep. At 55% HP the shield splits; Phase II: faster two-hit sweep into a delayed overhead strike. It pauses after the overhead, creating a punish window. On defeat, a child's wooden charm falls from its armor: it had been guarding the village long after everyone died.

**Landmarks:** collapsed torii gate, wind-bent pines, burned houses, a dry well, the Ashen Shrine checkpoint, village gate arena. Hazards: loose roof tiles telegraphed by falling dust; avoidable, never random unavoidable damage.

## Chapter II — The Sunken Temple
### Opening Stage — The Prayer Beneath the Water
**Narrative beat:** The temple preserved the first ritual. Water carries whispers from the souls used to feed the Hollow Flame.

- **Drowned Acolyte:** waterlogged monk with a short ritual blade; slow thrust, then retreats. Weak to interruption.
- **Tide Wraith:** translucent drowned spirit; fades, reappears behind the player, then lunges. Clear ripple telegraph before reappearing.
- **Shrine Leech:** crawling mass of prayer tags and black roots; low profile, short grab, vulnerable after missing.
- **Boss — The Drowned Abbot:** former ritual master bound to a cracked bronze censer. Phase I: censer chain sweep and a slow bell pulse that drains stamina if not dodged. At 50% HP the censer cracks; Phase II: floods part of the arena with spectral water, then sends two visible wave lanes across the floor. Safe raised stone remains available. After the second wave he kneels to recover. Defeat reveals that the Abbot tried to stop the ritual after realizing the souls were conscious.

**Landmarks:** flooded prayer hall, broken bridge, submerged statue corridor, blue-green spirit lanterns, bell chamber arena. Hazards: rising water is a phase cue, not an instant-kill timer; floor waves are clearly telegraphed.

## Chapter III — The Bell Tower
### Opening Stage — The Last Order
**Narrative beat:** The tower's bells keep the dead obedient. The ronin meets the general who once called him brother.

- **Bellbound Archer:** skeletal watchman with a longbow; draws a glowing amber line before firing. The arrow can be dodged or blocked.
- **Iron Penitent:** heavy executioner in riveted armor; slow advancing slam with a long recovery.
- **Ashen Duelist:** fallen samurai with a paired blade; feint into a quick slash, then a longer recovery. Mirrors the ronin's stance without copying his exact silhouette.
- **Boss — The Ashen General:** the ronin's former comrade, wearing faded royal-blue armor, a torn ivory cloak and a long odachi. Phase I: disciplined three-beat sword pattern; parryable final strike. At 60% HP he recognizes the ronin and lowers his blade for a brief story beat. Phase II: removes his broken helmet, fights faster with a two-cut cross pattern and a delayed thrust. A perfect parry opens a long punish window. On defeat, he calls the ronin by the name the player has not yet learned.

**Landmarks:** exterior stair, hanging prayer bells, collapsed armory, wind bridge, bell chamber. Hazards: bell shockwaves travel along the floor with a visible ring; jump/dodge timing is learnable.

## First playable milestone
Complete the three opening Stages above with: consistent ronin silhouette, 3 normal enemy families per stage, one multi-phase boss per stage, readable attack telegraphs, checkpoints at stage entrances, Homura no Utsuwa healing, stamina, dodge, parry, death/soul recovery, and a clear transition after each boss. The Hollow King remains a later final-game boss, not a rushed placeholder in this milestone.

## Narrative delivery
Keep dialogue sparse. Environmental clues and item descriptions reveal the past. Bosses should communicate their old roles through armor, weapons and arena placement. Do not add comic relief, modern slang, or exposition dumps.


## Exploration rewards — treasure and mimics
Every stage contains optional reward detours. Chests are interactable only at close range and never open automatically when the player walks past.
- **Treasure chest:** grants stage-scaled souls and may restore one flask (maximum five). The Bell Tower chest has the richest reward.
- **Mimic chest:** a disguised predator. A subtle eye-glint and unnatural seam are clues, but not a guaranteed warning. Opening it awakens a hostile Mimic with its own health bar; defeating it grants enemy souls.
- Chest placement is optional exploration, not a mandatory gate. Each stage has one ordinary chest and one Mimic chest in the current prototype. Future level expansion may add more only where the stage length supports it.


## Homura no Utsuwa — first discovery
The ronin does not begin with a healing relic in his inventory. In the Ashen Outskirts, a small vessel rests beside the first shrine. Interacting with it grants **Homura no Utsuwa**, which holds a coal taken from the First Flame. The Blind Monk points the ronin toward the vessel and explains that resting at a shrine rekindles its ember. Its initial capacity is three charges; capacity can later be strengthened up to five. Never call it an Estus Flask or Flask in player-facing text.


## Stage hierarchy and uniqueness
Use Chapter → Stage → Sub-area / Secret Area. The three regions described above are opening Stages for Chapters I–III; they do not lock the final number of Stages in any Chapter. Each additional Stage must introduce its own traversal rhythm, landmarks, enemy roster/combinations, environmental hazards and narrative beat. Refer to [STAGE_AND_ENEMY_DESIGN.md](STAGE_AND_ENEMY_DESIGN.md) for the full acceptance checklist and future chapter direction.
