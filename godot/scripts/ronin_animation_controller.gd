extends Node
class_name RoninAnimationController

## Locomotion and combat are separate animation banks. Combat clips are never
## borrowed from locomotion; assign a dedicated SpriteFrames resource when ready.
signal locomotion_animation_changed(animation_name: StringName)

@export var locomotion_atlas: Texture2D
@export var combat_atlas: Texture2D
@export var combat_frames: SpriteFrames
@onready var sprite: AnimatedSprite2D = get_node_or_null("../BodySprite") as AnimatedSprite2D

var locomotion_frames: SpriteFrames
var _combat_frames: SpriteFrames
var _active_bank: StringName = &""
var _last_animation: StringName = &""
var _facing := 1
var _combo_stage := 0
var _resting := false
var _one_shot_lock := false
var _one_shot_name: StringName = &""

const CELL_SIZE := Vector2i(192, 171)
const ATLAS_COLUMNS := 4

func _ready() -> void:
	if locomotion_atlas == null:
		locomotion_atlas = load("res://assets/ronin_locomotion_sheet.png") as Texture2D
	_build_locomotion_bank()
	if combat_atlas == null:
		combat_atlas = load("res://assets/ronin_combat_sheet.png") as Texture2D
	_build_combat_bank()
	if sprite != null:
		sprite.sprite_frames = locomotion_frames
		sprite.animation = &"idle"
		sprite.animation_finished.connect(_on_animation_finished)
		sprite.play()
		_active_bank = &"locomotion"

func _build_locomotion_bank() -> void:
	locomotion_frames = SpriteFrames.new()
	var clips := {
		"idle": {"cells": [0, 1], "fps": 3.0, "loop": true},
		"walk": {"cells": [2, 3], "fps": 7.0, "loop": true},
		"run": {"cells": [4, 5], "fps": 10.0, "loop": true},
		"jump_takeoff": {"cells": [0, 1], "fps": 9.0, "loop": false},
		"jump_air": {"cells": [1, 0], "fps": 4.0, "loop": true},
		"fall": {"cells": [0, 1], "fps": 3.0, "loop": true},
		"landing": {"cells": [9, 10], "fps": 10.0, "loop": false},
		"dodge": {"cells": [6, 7, 8], "fps": 12.0, "loop": false},
		"bonfire_sit": {"cells": [11], "fps": 1.0, "loop": true}
	}
	for clip_name in clips:
		locomotion_frames.add_animation(clip_name)
		locomotion_frames.set_animation_speed(clip_name, clips[clip_name].fps)
		locomotion_frames.set_animation_loop(clip_name, clips[clip_name].loop)
		for cell_index in clips[clip_name].cells:
			var atlas_frame := AtlasTexture.new()
			atlas_frame.atlas = locomotion_atlas
			var cell_number: int = int(cell_index)
			var col: int = cell_number % ATLAS_COLUMNS
			var row: int = int(cell_number / ATLAS_COLUMNS)
			atlas_frame.region = Rect2(col * CELL_SIZE.x, row * CELL_SIZE.y, CELL_SIZE.x, CELL_SIZE.y)
			locomotion_frames.add_frame(clip_name, atlas_frame)

func _build_combat_bank() -> void:
	if combat_atlas == null:
		_combat_frames = null
		return
	_combat_frames = SpriteFrames.new()
	var clips := {
		"light_attack": {"cells": [0, 1, 2, 3], "fps": 9.0},
		"light_attack_2": {"cells": [4, 5, 6, 7], "fps": 9.0},
		"light_attack_3": {"cells": [8, 9, 10, 11], "fps": 9.0},
		"heavy_attack": {"cells": [4, 5, 6, 7], "fps": 6.0},
		"running_attack": {"cells": [8, 9, 10, 11], "fps": 9.0},
		"jump_attack": {"cells": [8, 9, 10, 11], "fps": 8.0},
		"parry": {"cells": [12, 13, 14, 15], "fps": 10.0},
		"hit_reaction": {"cells": [15], "fps": 10.0}
	}
	for clip_name in clips:
		_combat_frames.add_animation(clip_name)
		_combat_frames.set_animation_speed(clip_name, clips[clip_name].fps)
		_combat_frames.set_animation_loop(clip_name, false)
		for cell_index in clips[clip_name].cells:
			var atlas_frame := AtlasTexture.new()
			atlas_frame.atlas = combat_atlas
			var cell_number: int = int(cell_index)
			var col: int = cell_number % 4
			var row: int = int(cell_number / 4)
			atlas_frame.region = Rect2(col * 64, row * 57, 64, 57)
			_combat_frames.add_frame(clip_name, atlas_frame)

func is_action_locked() -> bool:
	return _one_shot_lock

func set_facing(direction: int) -> void:
	if direction == 0:
		return
	_facing = 1 if direction > 0 else -1
	if sprite != null:
		sprite.flip_h = _facing < 0

func set_resting(value: bool) -> void:
	_resting = value
	if _resting:
		_one_shot_lock = false
		_play_locomotion(&"bonfire_sit")
	else:
		_play_locomotion(&"idle")

func update_locomotion(axis: float, vertical_speed: float, grounded: bool, dodging: bool, just_landed: bool = false, running: bool = false) -> void:
	if sprite == null or _resting or _one_shot_lock:
		return
	if dodging:
		play_dodge()
	elif not grounded:
		if vertical_speed < -35.0:
			_play_locomotion(&"jump_air")
		else:
			_play_locomotion(&"fall")
	elif absf(axis) > 0.1:
		if running:
			_play_locomotion(&"run")
		else:
			_play_locomotion(&"walk")
	else:
		_play_locomotion(&"idle")

func play_jump_takeoff() -> void:
	_play_one_shot(&"jump_takeoff")

func play_landing() -> void:
	_play_one_shot(&"landing")

func play_dodge() -> void:
		"dodge": {"cells": [6, 7, 8], "fps": 12.0, "loop": false},
		_play_one_shot(&"dodge")

func play_combat(animation_name: StringName) -> bool:
	if _combat_frames == null or sprite == null:
		return false
	if animation_name == &"light_attack" and _one_shot_lock and _active_bank == &"combat":
		if _combo_stage >= 1 and _combo_stage < 3 and _one_shot_name in [&"light_attack", &"light_attack_2", &"light_attack_3"] and sprite.frame >= 1:
			_combo_stage += 1
			animation_name = [&"light_attack", &"light_attack_2", &"light_attack_3"][_combo_stage - 1]
		else:
			return false
	elif _one_shot_lock:
		return false
	if not _combat_frames.has_animation(animation_name):
		return false
	sprite.stop()
	sprite.sprite_frames = _combat_frames
	sprite.scale = Vector2(3.3, 3.3)
	sprite.frame = 0
	sprite.frame_progress = 0.0
	_active_bank = &"combat"
	_last_animation = animation_name
	_one_shot_name = animation_name
	if animation_name == &"light_attack":
		_combo_stage = 1
	elif animation_name not in [&"light_attack_2", &"light_attack_3"]:
		_combo_stage = 0
	_one_shot_lock = not _combat_frames.get_animation_loop(animation_name)
	sprite.play(animation_name)
	return true

func return_to_locomotion(animation_name: StringName = &"idle") -> void:
	_one_shot_lock = false
	_play_locomotion(animation_name)

func _play_one_shot(animation_name: StringName) -> void:
	if sprite == null or locomotion_frames == null:
		return
	if _active_bank != &"locomotion":
		sprite.sprite_frames = locomotion_frames
		sprite.scale = Vector2(1.1, 1.1)
		_active_bank = &"locomotion"
	if _last_animation == animation_name and _one_shot_lock:
		return
	_last_animation = animation_name
	_one_shot_name = animation_name
	_one_shot_lock = true
	sprite.play(animation_name)

func _play_locomotion(animation_name: StringName) -> void:
	if sprite == null or locomotion_frames == null:
		return
	if _active_bank != &"locomotion":
		sprite.sprite_frames = locomotion_frames
		sprite.scale = Vector2(1.1, 1.1)
		_active_bank = &"locomotion"
		_last_animation = &""
	if _last_animation == animation_name and sprite.is_playing():
		return
	_last_animation = animation_name
	_one_shot_lock = false
	_one_shot_name = &""
	sprite.play(animation_name)
	locomotion_animation_changed.emit(animation_name)

func _on_animation_finished() -> void:
	if not _one_shot_lock or sprite == null:
		return
	if sprite.animation != _one_shot_name:
		return
	_one_shot_lock = false
	_one_shot_name = &""
	if _active_bank == &"combat":
		_combo_stage = 0
		_play_locomotion(&"idle")
