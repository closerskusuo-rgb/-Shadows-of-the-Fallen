# Stage & Enemy Production Standard

## Canonical world hierarchy

- **Chapter** — a major region and narrative movement.
- **Stage** — a distinct playable journey inside a Chapter, with its own entrance, traversal identity, encounter rhythm, landmark set, checkpoint flow and narrative beat.
- **Sub-area** — an optional branch connected to a Stage. It may provide a shortcut, NPC, lore, upgrade material or optional encounter.
- **Secret Area** — a concealed optional location with its own discovery condition, visual identity, encounter roster, dedicated boss and exclusive reward.

A Chapter may contain as many Stages as its story and geography justify. Do not force equal Stage counts between Chapters. Sub-areas and Secret Areas are not counted as main Stages.

## What makes a Stage unique

Every Stage must be approved against all of these pillars before production:

1. **Visual identity:** a distinct palette, architecture, silhouettes, lighting, weather/atmosphere and recognizable landmark.
2. **Traversal identity:** a different spatial rhythm (vertical climb, flooded route, tight interior, open battlefield, looping fortress, etc.). Reuse of a familiar mechanic is acceptable; copying the same layout is not.
3. **Enemy identity:** a stage-specific enemy mix and combat roles. A new enemy must change at least one of silhouette, movement, range, attack timing, defense, battlefield role or interaction with terrain. Recolouring an existing enemy is not a new variant.
4. **Encounter identity:** formations and enemy pairings should teach the Stage's combat language. Do not stack several enemies that all demand the same response.
5. **Boss identity:** a boss must belong to the region's history and use a distinct weapon language, arena interaction, attack rhythm and phase transition. Main bosses advance the central story; Secret bosses deepen optional lore.
6. **Narrative identity:** environmental clues, NPC encounters and item descriptions reveal something specific that cannot be moved unchanged to another Stage.
7. **Reward identity:** rewards should reinforce exploration and build choices, not simply inflate stats.

## Combat and fairness rules

- Every dangerous move needs a readable tell: pose, sound, projectile trail, floor mark, dust, water ripple, chain movement or another consistent cue.
- Enemies need recovery windows and punishable mistakes. Difficulty comes from timing, positioning, stamina commitment and enemy combinations—not inflated HP alone.
- Avoid unavoidable damage, off-screen attacks without warning, and overlapping effects that hide tells.
- Each enemy archetype needs a clear battlefield role (pressure, reach control, ambush, ranged support, area denial, guard/counter, or elite duelist).
- A stage should introduce a small number of new ideas, then remix them. Do not introduce every enemy gimmick at once.
- Reuse a familiar enemy only when its context changes meaningfully (for example, a supported archer position or a new enemy pairing), not as filler.

## Current opening campaign map

The following names are the current design direction for the opening playable journey. They are not a claim that all of these Stages or encounters are already implemented in the APK. The exact number and boundaries of later Stages remain flexible until the complete route and pacing are laid out.

### Chapter I — The Ashen Outskirts
- **Opening Stage — The Village That Waits:** burned farming village, dry well, collapsed torii, first shrine and first encounter with the Hollow Guardian. Teaches spacing, basic enemy wind-ups, healing discovery and checkpoint use.
- **Optional branches:** Widow's Orchard and Old Charcoal Road.
- **Secret Area:** The Rootbound Ossuary.
- **Secret Boss:** Kuchinawa, the Root-Bound Widow.
- **Enemy language:** desperate villagers, root-bound dead, hunting beasts, road guards and ember hazards.

### Chapter II — The Sunken Temple
- **Opening Stage — The Prayer Beneath the Water:** flooded ritual complex, broken bridge, submerged statue corridor and spectral water. Teaches lane reading, water-current tells and stamina management under pressure.
- **Optional branches:** Silted Reliquary and Moonwell Aqueduct.
- **Secret Area:** The Black Pearl Grotto.
- **Secret Boss:** Mizuchi, the Drowned Serpent-Saint.
- **Enemy language:** drowned clergy, water spirits, parasites, armored temple wardens and enemies that use currents or visibility.

### Chapter III — The Bell Tower
- **Opening Stage — The Last Order:** exterior stair, chainwalk, collapsed armory, wind bridge and bell chamber. Teaches vertical awareness, ranged pressure, chain hazards and disciplined duels.
- **Optional branches:** Chainwalk Barracks and Wind-Hushed Belfry.
- **Secret Area:** The Bell-Eater's Vault.
- **Secret Boss:** Kane-no-Kyojin, the Bell-Eater.
- **Enemy language:** disciplined dead soldiers, bell-driven constructs, marksmen, chain fighters and silence/sound hazards.

### Chapter IV — The Fallen Kingdom
- **Region direction:** ruined capital, royal districts and siege-scarred processional roads. Its Stages must feel more open and politically haunted than the village, temple or tower.
- **Optional concept:** The Shattered Daimyo Road.
- **Secret Area concept:** The Emperor's Unlit Garden.
- **Secret Boss concept:** Shigure, the Last Onna-Bugeisha.
- **Main story role:** reveal the kingdom's collapse and the royal guard's final orders. Do not lock the Stage count until the route between the capital gates, inner districts and palace is designed.

### Chapter V — The Hollow Flame
- **Region direction:** the ritual's buried source, ember channels and the place where the First Flame was corrupted. It must feel primordial and uncanny, not like another ruined castle.
- **Optional concept:** The Cinder Vein.
- **Secret Area concept:** The Womb of Embers.
- **Secret Boss concept:** Enma of the First Ash.
- **Main story role:** resolve the Nameless Ronin's role in the ritual and lead to the Hollow King. Keep the secret boss separate from the main final boss.

## Enemy roster production template

For every new enemy, record:
- Name and region/faction.
- Silhouette, size and movement style.
- Combat role and preferred range.
- At least two attacks with distinct telegraphs.
- Recovery/punish condition.
- Defensive trait or weakness, if any.
- How it behaves when paired with another enemy.
- Loot/lore purpose.
- Sprite and animation requirements.

For every Stage, record:
- Entrance-to-exit route and shortcut loop.
- Main and optional checkpoint placement.
- Landmark and palette sheet.
- Common enemy roster, elite variant and encounter groups.
- Hazards and their tells.
- NPC/lore beats and reward placements.
- Main boss, arena and transition.
- Accessibility/readability pass on a phone screen.

## Production status language

- **Designed:** written in this document or the exploration bestiary.
- **In production:** art/code is actively being created.
- **Implemented:** present in the source project.
- **Build verified:** included in a successful CI build.
- **Playtested:** tested in the actual Android build; report device/testing scope honestly.

A design document is not proof of an implemented feature. Keep these statuses separate in all progress reports.
