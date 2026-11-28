# Shadows of the Fallen

Original Android Java 2D side-scrolling dark-fantasy samurai action game.

## Current content milestone
- Three stages: Ashen Outskirts, Sunken Temple, and Bell Tower.
- Nine regular enemy variants and three stage bosses: The Hollow Guardian, The Drowned Abbot, and The Ashen General.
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
This is an expanded prototype source milestone. Java syntax was checked with local Android API stubs, but the Android APK has not yet been built or tested on a physical device. GitHub Actions is configured to build a debug APK after the project source is pushed.


## Current exploration update
Each of the three stages now contains an optional treasure chest and a Mimic chest. Use the on-screen OPEN control while standing close to a chest. Treasure grants souls and may restore a flask; Mimics awaken and must be defeated.
See [CONTENT_BIBLE.md](CONTENT_BIBLE.md) for the locked lore, stage encounters and exploration rules.
