# Shadows of the Fallen — Godot migration

Active project: Godot 4.3, 2D side-scroller. The legacy Java/Canvas prototype is retained only as historical source; new gameplay work belongs under this folder.

## Current motion prototype
- CharacterBody2D with grounded/air acceleration, friction, jump buffering, coyote time, variable jump height, and faster fall gravity.
- Directional dodge with a tunable invulnerability window and recovery.
- Dedicated locomotion animation bank; combat uses a separate SpriteFrames bank and is not populated with reused movement frames.
- Test floor, camera, keyboard/gamepad actions, and Android touch controls.

## Controls
- A / D or Left / Right: move
- Space: jump (tap for a short hop, hold for full height)
- Shift: dodge
- Ctrl: run

## Animation clips
Idle, walk, run, jump takeoff, airborne, fall, landing, dodge, and bonfire sit. The current atlas has a single authored frame for several actions; multi-frame redraws are a separate art pass, not synthesized from copied frames.

## Combat animation bank
A dedicated 4×4 Ronin combat atlas is imported separately from the locomotion atlas. Current clips: light combo, heavy overhead, running slash, jump attack, and parry. Keyboard: J light attack, K heavy attack, L parry. Touch buttons are present in the motion test scene. These are animation-only test hooks; hitboxes, damage, stamina costs, and enemy reactions are not implemented yet.
