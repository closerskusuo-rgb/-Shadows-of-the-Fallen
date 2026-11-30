extends CharacterBody2D
class_name RoninPlayer

signal dodge_started
signal dodge_finished
signal landed(impact_speed: float)

@export_category("Movement")
@export var walk_speed := 138.0
@export var run_speed := 220.0
@export var ground_acceleration := 1550.0
@export var ground_friction := 1900.0
@export var air_acceleration := 780.0
@export var air_friction := 260.0
@export_range(0.0, 1.0) var attack_move_multiplier := 0.28
@export var jump_velocity := -390.0
@export var gravity := 1120.0
@export var fall_gravity_multiplier := 1.18
@export var jump_cut_multiplier := 0.48
@export var coyote_time := 0.105
@export var jump_buffer_time := 0.12

@export_category("Dodge")
@export var dodge_speed := 325.0
@export var dodge_duration := 0.34
@export var dodge_recovery := 0.12
@export_range(0.0, 1.0) var dodge_invulnerability_start := 0.08
@export_range(0.0, 1.0) var dodge_invulnerability_end := 0.76

@onready var animation_controller: RoninAnimationController = $AnimationController

var facing := 1
var invulnerable := false
var _dodge_timer := 0.0
var _dodge_direction := 1
var _dodge_total := 0.0
var _dodge_recovery_timer := 0.0
var _coyote_timer := 0.0
var _jump_buffer_timer := 0.0
var _was_grounded := false
var _resting := false

func _physics_process(delta: float) -> void:
	if _resting:
		velocity = Vector2.ZERO
		move_and_slide()
		return

	var grounded_before := is_on_floor()
	if grounded_before:
		_coyote_timer = coyote_time
	else:
		_coyote_timer = maxf(0.0, _coyote_timer - delta)

	if Input.is_action_just_pressed("jump"):
		_jump_buffer_timer = jump_buffer_time
	_jump_buffer_timer = maxf(0.0, _jump_buffer_timer - delta)

	var axis := Input.get_axis("move_left", "move_right")
	if absf(axis) > 0.08 and _dodge_timer <= 0.0:
		facing = 1 if axis > 0.0 else -1
		animation_controller.set_facing(facing)

	if Input.is_action_just_pressed("parry"):
		_try_combat(&"parry")
	elif Input.is_action_just_pressed("heavy_attack"):
		_try_combat(&"heavy_attack")
	elif Input.is_action_just_pressed("light_attack"):
		if not grounded_before:
			_try_combat(&"jump_attack")
		elif Input.is_action_pressed("run") and absf(velocity.x) > walk_speed * 0.6:
			_try_combat(&"running_attack")
		else:
			_try_combat(&"light_attack")
	if Input.is_action_just_pressed("dodge") and grounded_before and _dodge_timer <= 0.0 and _dodge_recovery_timer <= 0.0:
		# Snapshot directional input on the same frame as dodge. This matters
		# on touch screens where two fingers can press together.
		if axis > 0.08:
			_dodge_direction = 1
		elif axis < -0.08:
			_dodge_direction = -1
		else:
			_dodge_direction = facing
		facing = _dodge_direction
		_start_dodge(_dodge_direction)

	if _jump_buffer_timer > 0.0 and _coyote_timer > 0.0 and _dodge_timer <= 0.0:
		velocity.y = jump_velocity
		_jump_buffer_timer = 0.0
		_coyote_timer = 0.0
		animation_controller.play_jump_takeoff()

	if Input.is_action_just_released("jump"):
		if velocity.y < 0.0:
			velocity.y *= jump_cut_multiplier

	if _dodge_timer > 0.0:
		_dodge_timer = maxf(0.0, _dodge_timer - delta)
		var progress := 1.0 - (_dodge_timer / maxf(_dodge_total, 0.001))
		invulnerable = progress >= dodge_invulnerability_start and progress <= dodge_invulnerability_end
		velocity.x = _dodge_direction * dodge_speed
		velocity.y = 0.0
		if _dodge_timer <= 0.0:
			invulnerable = false
			_dodge_recovery_timer = dodge_recovery
			dodge_finished.emit()
	else:
		invulnerable = false
		_dodge_recovery_timer = maxf(0.0, _dodge_recovery_timer - delta)
		var running := Input.is_action_pressed("run")
		var movement_scale := attack_move_multiplier if animation_controller.is_action_locked() else 1.0
		var target_speed := axis * (run_speed if running else walk_speed) * movement_scale
		if grounded_before:
			var rate := ground_acceleration if absf(axis) > 0.08 else ground_friction
			velocity.x = move_toward(velocity.x, target_speed, rate * delta)
		elif absf(axis) > 0.08:
			velocity.x = move_toward(velocity.x, target_speed, air_acceleration * delta)
		else:
			velocity.x = move_toward(velocity.x, 0.0, air_friction * delta)

		if not grounded_before:
			var gravity_scale := fall_gravity_multiplier if velocity.y > 0.0 else 1.0
			velocity.y += gravity * gravity_scale * delta

	var pre_collision_vertical_speed := velocity.y
	move_and_slide()

	var grounded_now := is_on_floor()
	var just_landed := grounded_now and not _was_grounded
	if just_landed:
		landed.emit(maxf(0.0, pre_collision_vertical_speed))
		animation_controller.play_landing()
		_coyote_timer = coyote_time
	_was_grounded = grounded_now

	if _dodge_timer > 0.0:
		animation_controller.play_dodge()
	else:
		animation_controller.update_locomotion(
			axis,
			velocity.y,
			grounded_now,
			false,
			false,
			Input.is_action_pressed("run")
		)

func _try_combat(animation_name: StringName) -> void:
	if _dodge_timer > 0.0 or _resting:
		return
	if animation_controller.is_action_locked() and animation_name != &"light_attack":
		return
	animation_controller.play_combat(animation_name)

func _start_dodge(direction: int) -> void:
	_dodge_direction = 1 if direction >= 0 else -1
	facing = _dodge_direction
	_dodge_total = dodge_duration
	_dodge_timer = dodge_duration
	velocity.x = _dodge_direction * dodge_speed
	invulnerable = false
	animation_controller.set_facing(_dodge_direction)
	animation_controller.play_dodge()
	dodge_started.emit()

func is_resting() -> bool:
	return _resting

func set_resting(value: bool) -> void:
	if _resting == value:
		return
	_resting = value
	invulnerable = false
	if value:
		_dodge_timer = 0.0
		_dodge_recovery_timer = 0.0
		velocity = Vector2.ZERO
	animation_controller.set_resting(true)
	else:
		animation_controller.set_resting(false)
