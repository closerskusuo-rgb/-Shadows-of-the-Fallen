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
	draw_circle(Vector2(0, -7), 52, Color(0.95, 0.22, 0.06, 0.08))
	draw_circle(Vector2(0, -7), 34, Color(1.0, 0.36, 0.06, 0.10))
	draw_line(Vector2(-29, 7), Vector2(28, -1), Color(0.20, 0.13, 0.12), 12.0, true)
	draw_line(Vector2(-27, -2), Vector2(28, 8), Color(0.32, 0.20, 0.15), 10.0, true)
	draw_colored_polygon(PackedVector2Array([
		Vector2(-18, 5), Vector2(-15, -18 - flicker), Vector2(-7, -38 - flicker),
		Vector2(0, -58 - flicker), Vector2(8, -35 + flicker), Vector2(15, -18),
		Vector2(18, 5)
	]), Color(1.0, 0.36, 0.05, 0.95))
	draw_colored_polygon(PackedVector2Array([
		Vector2(-9, 4), Vector2(-7, -17 + flicker), Vector2(1, -39 - flicker),
		Vector2(9, -15), Vector2(8, 4)
	]), Color(1.0, 0.78, 0.25, 1.0))
	draw_circle(Vector2(-24, 12), 3.0, Color(1.0, 0.42, 0.12, 0.9))
	draw_circle(Vector2(19, 10), 2.0, Color(1.0, 0.55, 0.16, 0.8))
