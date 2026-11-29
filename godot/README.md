# Shadows of the Fallen — Godot migration

This is the first Godot 4 project foundation for the Nameless Ronin motion prototype.

## Current scope
- Native Godot 4 2D project, landscape 1280×720 viewport, nearest-neighbor texture filtering, GL Compatibility renderer.
- `CharacterBody2D` movement with acceleration, deceleration, jump, gravity, and dodge.
- Separate locomotion and combat animation banks in `RoninAnimationController`.
- Locomotion atlas clips: idle, walk, run, jump takeoff, jump airborne, fall, landing, dodge, and bonfire sit.
- A minimal test floor and camera to tune character motion before building levels.

## Controls
- A / D or Left / Right: move
- Space: jump
- Shift: dodge
- Ctrl: run

Combat animation bank is deliberately left unassigned until its own clean sprite sheet is ready. It is not faked by reusing locomotion frames.
