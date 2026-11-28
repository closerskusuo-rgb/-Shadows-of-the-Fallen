# Combat and Difficulty Standard

This is the difficulty contract for Shadows of the Fallen. The goal is deliberate, learnable, punishing combat—not inflated enemy health.

## Player rules
- Light attack: quick commitment, modest damage, low stamina cost.
- Heavy attack: high commitment and damage, higher stamina cost, punishable recovery.
- Dodge: short invulnerability window; costs stamina. Dodging into a wall or into a telegraphed follow-up is not a free escape.
- Parry: narrow timing window and meaningful stamina cost. A successful parry interrupts the enemy and creates a punish window; a failed parry leaves the player exposed.
- Healing: limited flasks with a visible drinking commitment. Healing near an active enemy is a risk, not a pause button.
- Stamina must recover between actions. Repeatedly mashing attack, dodge, or parry should be unsafe.

## Enemy readability
Every damaging move must have a readable wind-up, a committed active moment, and recovery. Enemies should not damage the player through arbitrary instant hits. Different enemy families must keep distinct range, pace, and pressure:
- Hollow Peasant: slow lunge, easy to read, punishes careless approach.
- Ashen Guard: defensive pause into a broad cut.
- Bell Husk: ambush leap with a clear approach tell.
- Drowned Acolyte: measured thrust and retreat.
- Tide Wraith: visible ripple before repositioning and lunging.
- Shrine Leech: short grab attempt with a punishable miss.
- Bellbound Archer: amber arrow tell and lane pressure.
- Iron Penitent: slow heavy slam and long recovery.
- Ashen Duelist: feint into a quick cut.

## Boss encounter principles
Bosses must have distinct attack rhythms and phase changes, not just larger health bars:
- Hollow Guardian: shield shove and wide naginata sweep; after the shield breaks, faster paired sweep and delayed overhead.
- Drowned Abbot: chain/censer sweep and pulse; after the censer cracks, floor-wave patterns with visible safe ground.
- Ashen General: three-beat odachi sequence; later a faster cross-cut and delayed thrust. A well-timed parry opens a meaningful punish window.
- Hollow King: reserve for the final campaign climax; do not fake a final encounter with a reskinned ordinary enemy.

## Fairness and tuning
- No unavoidable damage on first encounter; visual telegraphs must precede hit frames.
- Bosses may be difficult, but each attack must be learnable through observation.
- Recovery windows reward patience; greed is punishable.
- Checkpoints reduce repetition but do not erase the consequences of combat.
- Mimics are optional risk/reward encounters; a subtle clue should exist, but it should not guarantee safety.
- Difficulty tuning must be tested on-device at actual touch-control scale. Do not call the game balanced until playtests validate it.

## Current implementation status
The current repository is an early playable-structure prototype. Its Canvas visuals, generic boss AI, and combat timing do not yet satisfy every rule above. This document is the target standard, not a claim that all mechanics are already implemented.
