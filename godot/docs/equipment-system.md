# Equipment and Armor Architecture

This is a design contract for the playable Ronin. The starting dark armor is equipment, not the character's permanent body design.

## Equipment slots

- Head: helmet, mask, head accessories.
- Body: chest armor, robes, coats.
- Arms: gloves, sleeves, arm guards.
- Legs: hakama, trousers, greaves.
- Weapon: katana and future weapon variants.

The player may unequip armor. The base character must remain clothed in a modest underlayer; no nude model or exposed anatomy is required.

## Rendering and animation requirements

- Keep the Ronin's base body and underlayer separate from wearable armor.
- Render equipment as modular sprite layers aligned to the same pixel grid, frame dimensions, pivot, facing, and animation timing.
- Equipment layers must follow the same locomotion/combat animation state; changing armor must not require duplicating the whole player controller.
- Each equipment item should declare which slots it occupies and which animation set or weapon pose family it supports.
- Hide or replace only the relevant layer when a slot is unequipped or another item is equipped.
- Preserve silhouette readability and consistent pixel-art scale across all layers.

## Production order

1. Finish and verify the current Ronin movement/combat test build.
2. Create a clean base-body + underlayer sprite set with matching animation frames.
3. Split the current default armor design into aligned wearable layers.
4. Add the equipment data/loadout model and inventory UI.
5. Add and test alternate armor sets.

Do not fake modularity by simply recoloring the full-body sprite. Do not block the first playable test build on the full equipment system.
