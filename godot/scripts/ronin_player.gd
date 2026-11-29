extends CharacterBody2D
class_name RoninPlayer

@export var walk_speed := 138.0
@export var run_speed := 220.0
@export var acceleration := 1350.0
@export var friction := 1750.0
@export var jump_velocity := -390.0
@export var gravity := 1120.0
@export var dodge_speed := 325.0
@export var dodge_duration := 0.34

@onready var animation_controller: RoninAnimationController = $AnimationController

var facing := 1
var _dodge_timer := 0.0
var _was_airborne := false
var _land_lock := 0.0
var _takeoff_lock := 0.0
var _resting := false

func _physics_process(delta: float) -> void:
	if _resting:
		velocity = Vector2.ZERO
		move_and_slide()
		return

	var axis := Input.get_axis("move_left", "move_right")
	if absf(axis) > 0.08 and _dodge_timer <= 0.0:
		facing = 1 if axis > 0.0 else -1
		animation_controller.set_facing(facing)

	if Input.is_action_just_pressed("dodge") and is_on_floor() and _dodge_timer <= 0.0:
		_dodge_timer = dodge_duration
		if absf(axis) > 0.08:
			facing = 1 if axis > 0.0 else -1
		animation_controller.set_facing(facing)

	if Input.is_action_just_pressed("jump") and is_on_floor() and _dodge_timer <= 0.0:
		velocity.y = jump_velocity
		_takeoff_lock = 0.16
		_was_airborne = true
		animation_controller.play_jump_takeoff()

	if not is_on_floor():
		velocity.y += gravity * delta

	if _dodge_timer > 0.0:
		_dodge_timer = maxf(0.0, _dodge_timer - delta)
		velocity.x = facing * dodge_speed
	else:
		var is_running := Input.is_action_pressed("run")
		var target_speed := axis * (run_speed if is_running else walk_speed)
		var rate := acceleration if absf(axis) > 0.08 else friction
		velocity.x = move_toward(velocity.x, target_speed, rate * delta)

	move_and_slide()

	var grounded := is_on_floor()
	_takeoff_lock = maxf(0.0, _takeoff_lock - delta)
	var just_landed := grounded and _was_airborne
	if just_landed:
		_land_lock = 0.12
		_was_airborne = false
	elif not grounded:
		_was_airborne = true
	_land_lock = maxf(0.0, _land_lock - delta)

	if not grounded and _takeoff_lock > 0.0:
		animation_controller.play_jump_takeoff()
	else:
		animation_controller.update_locomotion(
			axis,
			velocity.y,
			grounded,
			_dodge_timer > 0.0,
			just_landed or _land_lock > 0.0,
			Input.is_action_pressed("run")
		)

func set_resting(value: bool) -> void:
	_resting = value
	animation_controller.set_resting(value)
