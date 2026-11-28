# Shadows of the Fallen

Original Android Java 2D side-scrolling dark-fantasy samurai action game.

## Current content milestone
- Three opening playable regions currently represented in the prototype: Ashen Outskirts, Sunken Temple, and Bell Tower. These are the opening journeys of Chapters I–III, not a finalized total Stage count.
- Nine core enemy variants and three main bosses currently specified: The Hollow Guardian, The Drowned Abbot, and The Ashen General.
- Bosses have phase-two transitions; enemies have distinct attack ranges and wind-ups.
- The Nameless Ronin has a locked visual identity: charcoal-indigo lamellar armor, faded crimson sash and torn mantle, broken-crescent kabuto, and one old katana.
- Android Canvas rendering, landscape layout, touch controls, stamina, health, dodge, parry, heavy/light attacks, flasks, checkpoints and souls.

## Source package
The repository will contain the complete Android Studio project source and content bible.

## Build
Requires JDK 17+, Android SDK Platform 35, Android Gradle Plugin 8.7.3 and Gradle 8.9.
Run `gradle --no-daemon :app:assembleDebug` from the project root.
The APK is produced at `app/build/outputs/apk/debug/app-debug.apk`.

## Honest status
This is an expanded prototype source milestone. The Android APK has not yet been built or tested on a physical device, and source compilation still needs CI verification. GitHub Actions is configured to build a debug APK after the project source is pushed.


## Current exploration update
Each of the three stages now contains an optional treasure chest and a Mimic chest. Use the on-screen OPEN control while standing close to a chest. Treasure grants souls and may restore a flask; Mimics awaken and must be defeated.
See [CONTENT_BIBLE.md](CONTENT_BIBLE.md) for the locked lore, stage encounters and exploration rules.


## Combat difficulty standard
The intended difficulty is based on readable telegraphs, stamina commitment, punishable recovery, distinct boss phases, and optional high-risk Mimic encounters. See [DIFFICULTY_AND_COMBAT.md](DIFFICULTY_AND_COMBAT.md). This is the design target; current prototype combat still needs implementation and device playtesting to meet it.


## Animation and weapon production lock
The loadout is capped at three katana variants: Worn Katana, Ashen Fang, and Moonlit Edge. Each has a distinct combat profile and is planned to receive its own light/heavy attack animation. See [ANIMATION_AND_WEAPON_SPEC.md](ANIMATION_AND_WEAPON_SPEC.md). The repository now includes the initial pure-Java katana profiles and delta-time animation clip controller. These are foundations, not proof that final sprite sheets or animations are integrated; the generated Ronin visual is currently a concept reference only.


## Optional exploration content
Sub-area enemy rosters, hidden Secret Areas, secret bosses, discovery conditions and exclusive rewards are documented in [EXPLORATION_BESTIARY.md](EXPLORATION_BESTIARY.md). These are design specifications; they are not yet represented as implemented gameplay content.


## Stage identity standard
The canonical hierarchy is Chapter → Stage → Sub-area / Secret Area. Every Stage must have a distinct visual, traversal, enemy, encounter, boss and narrative identity. Stage counts remain flexible and follow story pacing. See [STAGE_AND_ENEMY_DESIGN.md](STAGE_AND_ENEMY_DESIGN.md) for the production standard and opening campaign map.
