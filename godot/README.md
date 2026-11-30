# Shadows of the Fallen — Godot migration

Active project: Godot 4.3, 2D side-scroller. The legacy Java/Canvas prototype is retained only as historical source; new gameplay work belongs under this folder.

## Current motion prototype
- CharacterBody2D with grounded/air acceleration, friction, jump buffering, coyote time, variable jump height, and faster fall gravity.
- Directional dodge with a tunable invulnerability window and recovery.
- Separate locomotion and combat SpriteFrames banks. Combat animations use their own committed atlas; movement frames are never reused as attacks.
- Test floor, camera, keyboard/gamepad actions, and Android touch controls.

## Controls
- A / D or Left / Right: move
- Space: jump (tap for a short hop, hold for full height)
- Shift: dodge
- Ctrl: run
- J: light attack (jump attack while airborne, running attack while sprinting)
- K: heavy attack
- L: parry

## Animation clips
Locomotion: idle, walk, run, jump takeoff, airborne, fall, landing, dodge, and bonfire sit. The current locomotion atlas still has a single authored frame for several actions; multi-frame redraws are a separate art pass.

Combat atlas: dedicated 4×4 pose sheet with light attack, heavy attack, running attack, jump attack, parry, and hit-reaction clips. These clips are wired to the separate combat bank. This is an animation/input prototype only: hitboxes, damage, stamina costs, enemy reactions, and final balance are not implemented yet.

## Test status
The GitHub Actions Godot validation workflow checks project import/script parsing and a headless scene launch. A successful workflow does not replace hands-on Android touch and visual testing.
