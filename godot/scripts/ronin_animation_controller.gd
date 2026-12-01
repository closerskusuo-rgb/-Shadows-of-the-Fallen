extends Node
class_name RoninAnimationController

signal locomotion_animation_changed(animation_name: StringName)

@export var locomotion_atlas: Texture2D
@export var combat_atlas: Texture2D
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

var _cell_size := Vector2i(32, 32)
var _locomotion_scale := Vector2(6.0, 6.0)
var _bonfire_atlas: Texture2D
var _bonfire_scale := Vector2(3.0, 3.0)
var _legacy_locomotion_atlas: Texture2D
var _legacy_cell_size := Vector2i(192, 171)
var _legacy_scale := Vector2(1.1, 1.1)
const ATLAS_COLUMNS := 8
const COMBAT_CELL_SIZE := Vector2i(64, 57)

func _ready() -> void:
	if locomotion_atlas == null:
		locomotion_atlas = load("res://assets/ronin_locomotion_v3_32.png") as Texture2D
	if locomotion_atlas == null:
		locomotion_atlas = load("res://assets/ronin_locomotion_v2_64px.png") as Texture2D
	if locomotion_atlas == null:
		locomotion_atlas = load("res://assets/ronin_locomotion_v2.png") as Texture2D
	if locomotion_atlas == null:
		locomotion_atlas = load("res://assets/ronin_locomotion_sheet.png") as Texture2D
	_bonfire_atlas = load("res://assets/ronin_locomotion_v2_64px.png") as Texture2D
	_legacy_locomotion_atlas = load("res://assets/ronin_locomotion_sheet.png") as Texture2D
	if locomotion_atlas != null and locomotion_atlas.get_size() == Vector2(256, 96):
		_cell_size = Vector2i(32, 32)
		_locomotion_scale = Vector2(6.0, 6.0)
	elif locomotion_atlas != null and locomotion_atlas.get_size() == Vector2(1024, 1536):
		_cell_size = Vector2i(256, 256)
		_locomotion_scale = Vector2(0.75, 0.75)
	elif locomotion_atlas != null and locomotion_atlas.get_size() == Vector2(768, 513):
		_cell_size = Vector2i(192, 171)
		_locomotion_scale = Vector2(1.1, 1.1)
	if combat_atlas == null:
		combat_atlas = load("res://assets/ronin_combat_sheet.png") as Texture2D
	_build_locomotion_bank()
	_build_combat_bank()
	if sprite != null:
		sprite.sprite_frames = locomotion_frames
		sprite.scale = _locomotion_scale
		sprite.animation = &"idle"
		sprite.animation_finished.connect(_on_animation_finished)
		sprite.play()
		_active_bank = &"locomotion"

func _build_locomotion_bank() -> void:
	locomotion_frames = SpriteFrames.new()
	var clips := {
		"idle": {"cells": [0, 1, 2, 3], "fps": 4.0, "loop": true},
		"walk": {"cells": [8, 9, 10, 11, 12, 13], "fps": 8.0, "loop": true},
		"run": {"cells": [16, 17, 18, 19, 20, 21, 22, 23], "fps": 11.0, "loop": true}
	}
	for clip_name in clips:
		locomotion_frames.add_animation(clip_name)
		locomotion_frames.set_animation_speed(clip_name, clips[clip_name].fps)
		locomotion_frames.set_animation_loop(clip_name, clips[clip_name].loop)
		for cell_index in clips[clip_name].cells:
			var frame := AtlasTexture.new()
			frame.atlas = locomotion_atlas
			var cell_number: int = int(cell_index)
			var col: int = cell_number % ATLAS_COLUMNS
			var row: int = int(cell_number / ATLAS_COLUMNS)
			frame.region = Rect2(col * _cell_size.x, row * _cell_size.y, _cell_size.x, _cell_size.y)
			locomotion_frames.add_frame(clip_name, frame)

	# Keep the existing sit/stand sequence on its original 64px atlas.
	if _bonfire_atlas != null:
		var rest_clips := {
			"bonfire_sit_down": {"cells": [16, 17, 18, 19], "fps": 7.0, "loop": false},
			"bonfire_sit": {"cells": [12, 13, 14, 15], "fps": 2.5, "loop": true},
			"bonfire_stand_up": {"cells": [20, 21, 22, 23], "fps": 7.0, "loop": false}
		}
		for clip_name in rest_clips:
			locomotion_frames.add_animation(clip_name)
			locomotion_frames.set_animation_speed(clip_name, rest_clips[clip_name].fps)
			locomotion_frames.set_animation_loop(clip_name, rest_clips[clip_name].loop)
			for cell_index in rest_clips[clip_name].cells:
				var frame := AtlasTexture.new()
				frame.atlas = _bonfire_atlas
				var cell_number: int = int(cell_index)
				var col: int = cell_number % 4
				var row: int = int(cell_number / 4)
				frame.region = Rect2(col * 64, row * 64, 64, 64)
				locomotion_frames.add_frame(clip_name, frame)

	# Keep the existing jump and dodge animations on their original atlas.
	if _legacy_locomotion_atlas != null:
		var legacy_clips := {
			"jump_takeoff": {"cells": [4, 5], "fps": 9.0, "loop": false},
			"jump_air": {"cells": [6, 7], "fps": 4.0, "loop": true},
			"fall": {"cells": [8, 9], "fps": 4.0, "loop": true},
			"landing": {"cells": [5, 4], "fps": 10.0, "loop": false},
			"dodge": {"cells": [8, 9, 10, 11], "fps": 13.0, "loop": false}
		}
		for clip_name in legacy_clips:
			locomotion_frames.add_animation(clip_name)
			locomotion_frames.set_animation_speed(clip_name, legacy_clips[clip_name].fps)
			locomotion_frames.set_animation_loop(clip_name, legacy_clips[clip_name].loop)
			for cell_index in legacy_clips[clip_name].cells:
				var frame := AtlasTexture.new()
				frame.atlas = _legacy_locomotion_atlas
				var cell_number: int = int(cell_index)
				var col: int = cell_number % 4
				var row: int = int(cell_number / 4)
				frame.region = Rect2(col * _legacy_cell_size.x, row * _legacy_cell_size.y, _legacy_cell_size.x, _legacy_cell_size.y)
				locomotion_frames.add_frame(clip_name, frame)

func _build_combat_bank() -> void:
	_combat_frames = SpriteFrames.new()
	if combat_atlas == null:
		return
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
			var frame := AtlasTexture.new()
			frame.atlas = combat_atlas
			var cell_number: int = int(cell_index)
			frame.region = Rect2((cell_number % 4) * COMBAT_CELL_SIZE.x, int(cell_number / 4) * COMBAT_CELL_SIZE.y, COMBAT_CELL_SIZE.x, COMBAT_CELL_SIZE.y)
			_combat_frames.add_frame(clip_name, frame)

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
	if value:
		_combo_stage = 0
		_play_one_shot(&"bonfire_sit_down")
	else:
		_play_one_shot(&"bonfire_stand_up")

func update_locomotion(axis: float, vertical_speed: float, grounded: bool, dodging: bool, just_landed: bool = false, running: bool = false) -> void:
	if sprite == null or _resting or _one_shot_lock:
		return
	if dodging:
		_play_locomotion(&"dodge")
	elif not grounded:
		if vertical_speed < -35.0:
			_play_locomotion(&"jump_air")
		else:
			_play_locomotion(&"fall")
	elif just_landed:
		_play_one_shot(&"landing")
	elif absf(axis) > 0.1:
		_play_locomotion(&"run" if running else &"walk")
	else:
		_play_locomotion(&"idle")

func play_jump_takeoff() -> void:
	_play_one_shot(&"jump_takeoff")

func play_landing() -> void:
	_play_one_shot(&"landing")

func play_dodge() -> void:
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
	_one_shot_lock = true
	sprite.play(animation_name)
	return true

func return_to_locomotion(animation_name: StringName = &"idle") -> void:
	_one_shot_lock = false
	_play_locomotion(animation_name)

func _play_one_shot(animation_name: StringName) -> void:
	if sprite == null or locomotion_frames == null or not locomotion_frames.has_animation(animation_name):
		return
	if _last_animation == animation_name and _one_shot_lock and sprite.is_playing():
		return
	_use_locomotion_bank()
	sprite.scale = _legacy_scale if animation_name in [&"jump_takeoff", &"jump_air", &"fall", &"landing", &"dodge"] else (_bonfire_scale if animation_name in [&"bonfire_sit_down", &"bonfire_sit", &"bonfire_stand_up"] else _locomotion_scale)
	sprite.stop()
	sprite.frame = 0
	sprite.frame_progress = 0.0
	_last_animation = animation_name
	_one_shot_name = animation_name
	_one_shot_lock = true
	sprite.play(animation_name)

func _play_locomotion(animation_name: StringName) -> void:
	if sprite == null or locomotion_frames == null:
		return
	_use_locomotion_bank()
	sprite.scale = _legacy_scale if animation_name in [&"jump_takeoff", &"jump_air", &"fall", &"landing", &"dodge"] else (_bonfire_scale if animation_name in [&"bonfire_sit_down", &"bonfire_sit", &"bonfire_stand_up"] else _locomotion_scale)
	if _last_animation == animation_name and sprite.is_playing():
		return
	_last_animation = animation_name
	_one_shot_lock = false
	_one_shot_name = &""
	sprite.play(animation_name)
	locomotion_animation_changed.emit(animation_name)

func _use_locomotion_bank() -> void:
	if _active_bank != &"locomotion":
		sprite.stop()
		sprite.sprite_frames = locomotion_frames
		sprite.scale = _locomotion_scale
		_active_bank = &"locomotion"
		_last_animation = &""

func _on_animation_finished() -> void:
	if not _one_shot_lock or sprite == null or sprite.animation != _one_shot_name:
		return
	var finished := _one_shot_name
	_one_shot_lock = false
	_one_shot_name = &""
	if _active_bank == &"combat":
		_combo_stage = 0
		_play_locomotion(&"idle")
	elif finished == &"bonfire_sit_down":
		_play_locomotion(&"bonfire_sit")
	elif finished == &"bonfire_stand_up":
		_play_locomotion(&"idle")
	else:
		_play_locomotion(&"idle")
