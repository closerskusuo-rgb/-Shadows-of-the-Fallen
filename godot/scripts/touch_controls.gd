extends CanvasLayer

const BUTTON_STYLE := {
	"bg": Color(0.09, 0.075, 0.085, 0.78),
	"border": Color(0.56, 0.31, 0.29, 0.9),
	"pressed": Color(0.34, 0.15, 0.16, 0.92),
	"text": Color(0.91, 0.84, 0.77, 1.0)
}

func _ready() -> void:
	_add_action_button("◀", "move_left", Vector2(34, 568), Vector2(76, 76))
	_add_action_button("▶", "move_right", Vector2(120, 568), Vector2(76, 76))
	_add_action_button("JUMP", "jump", Vector2(1120, 520), Vector2(100, 72))
	_add_action_button("DODGE", "dodge", Vector2(1000, 620), Vector2(95, 60))
	_add_action_button("RUN", "run", Vector2(1110, 620), Vector2(95, 60))
	_add_action_button("ATTACK", "light_attack", Vector2(1170, 420), Vector2(92, 72))
	_add_action_button("HEAVY", "heavy_attack", Vector2(1065, 430), Vector2(90, 64))
	_add_action_button("PARRY", "parry", Vector2(960, 430), Vector2(90, 64))

func _add_action_button(label_text: String, action_name: String, button_position: Vector2, button_size: Vector2) -> void:
	var button := Button.new()
	button.text = label_text
	button.position = button_position
	button.size = button_size
	button.focus_mode = Control.FOCUS_NONE
	button.mouse_filter = Control.MOUSE_FILTER_STOP
	button.add_theme_font_size_override("font_size", 15 if label_text.length() > 2 else 30)
	button.add_theme_color_override("font_color", BUTTON_STYLE.text)
	button.add_theme_color_override("font_hover_color", BUTTON_STYLE.text)
	button.add_theme_color_override("font_pressed_color", Color.WHITE)
	var normal := StyleBoxFlat.new()
	normal.bg_color = BUTTON_STYLE.bg
	normal.border_color = BUTTON_STYLE.border
	normal.set_border_width_all(2)
	normal.set_corner_radius_all(12)
	var pressed := normal.duplicate() as StyleBoxFlat
	pressed.bg_color = BUTTON_STYLE.pressed
	button.add_theme_stylebox_override("normal", normal)
	button.add_theme_stylebox_override("hover", normal)
	button.add_theme_stylebox_override("pressed", pressed)
	button.button_down.connect(func(): Input.action_press(action_name))
	button.button_up.connect(func(): Input.action_release(action_name))
	add_child(button)
