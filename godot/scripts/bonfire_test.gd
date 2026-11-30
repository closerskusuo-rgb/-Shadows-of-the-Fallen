extends Node2D
class_name TestBonfire

@export var interaction_radius := 150.0
@onready var player: RoninPlayer = get_node_or_null("../Player") as RoninPlayer
@onready var prompt: Label = get_node_or_null("Prompt") as Label
var _phase := 0.0

func _ready() -> void:
	if prompt != null:
		prompt.visible = false

func _process(delta: float) -> void:
	_phase += delta
	queue_redraw()
	if player == null:
		return
	var in_range := global_position.distance_to(player.global_position) <= interaction_radius
	if prompt != null:
		prompt.visible = in_range
	if in_range and Input.is_action_just_pressed("interact"):
		player.set_resting(not player.is_resting())

func _draw() -> void:
	var flicker := sin(_phase * 11.0) * 3.0
	var ember := sin(_phase * 7.0) * 2.0
	# Warm light pool and a small stone fire ring.
	draw_circle(Vector2(0, -9), 66, Color(1.0, 0.25, 0.035, 0.055))
	draw_circle(Vector2(0, -9), 42, Color(1.0, 0.43, 0.06, 0.09))
	for i in range(7):
		var angle := TAU * float(i) / 7.0
		var p := Vector2(cos(angle) * 31.0, sin(angle) * 8.0 + 5.0)
		draw_circle(p, 7.0, Color(0.25, 0.23, 0.22, 1.0))
		draw_circle(p + Vector2(-1.0, -2.0), 3.0, Color(0.42, 0.38, 0.34, 1.0))
	# Crossed charred logs.
	draw_line(Vector2(-29, 7), Vector2(28, -1), Color(0.12, 0.09, 0.085), 13.0, true)
	draw_line(Vector2(-27, -2), Vector2(28, 8), Color(0.32, 0.20, 0.15), 10.0, true)
	# Sword planted behind the flame, with a visible hilt.
	draw_line(Vector2(26, 1), Vector2(31, -70), Color(0.62, 0.66, 0.70), 3.0, true)
	draw_line(Vector2(19, -63), Vector2(40, -61), Color(0.52, 0.34, 0.22), 5.0, true)
	draw_line(Vector2(29, -68), Vector2(34, -79), Color(0.24, 0.18, 0.15), 4.0, true)
	# Layered flame flicker.
	draw_colored_polygon(PackedVector2Array([
		Vector2(-18, 7), Vector2(-15, -18 - flicker), Vector2(-7, -38 - flicker),
		Vector2(0, -58 - flicker), Vector2(8, -35 + flicker), Vector2(15, -18),
		Vector2(18, 7)
	]), Color(1.0, 0.30, 0.035, 0.96))
	draw_colored_polygon(PackedVector2Array([
		Vector2(-9, 6), Vector2(-7, -17 + flicker), Vector2(1, -39 - flicker),
		Vector2(9, -15), Vector2(8, 6)
	]), Color(1.0, 0.76, 0.24, 1.0))
	draw_circle(Vector2(-24, -20 + ember), 2.5, Color(1.0, 0.55, 0.12, 0.9))
	draw_circle(Vector2(19, -33 - ember), 2.0, Color(1.0, 0.48, 0.08, 0.85))
	draw_circle(Vector2(-5, -65 - flicker), 1.8, Color(1.0, 0.72, 0.3, 0.9))
