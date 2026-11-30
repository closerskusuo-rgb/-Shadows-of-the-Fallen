extends CanvasLayer

const BUTTON_STYLE := {
	"bg": Color(0.09, 0.075, 0.085, 0.78),
	"border": Color(0.56, 0.31, 0.29, 0.9),
	"pressed": Color(0.34, 0.15, 0.16, 0.92),
	"text": Color(0.91, 0.84, 0.77, 1.0)
}

# Track every finger independently. This allows (for example) holding RIGHT
# and RUN while tapping DODGE without one button stealing the other touch.
var _buttons: Dictionary = {}
var _touch_actions: Dictionary = {}
var _action_holders: Dictionary = {}
var _mouse_action: StringName = &""

const CONTROL_LAYOUT := {
	"move_left": {"label": "◀", "center": Vector2(0.09, 0.82), "size": Vector2(76, 76), "font": 30},
	"move_right": {"label": "▶", "center": Vector2(0.18, 0.82), "size": Vector2(76, 76), "font": 30},
	"parry": {"label": "PARRY", "center": Vector2(0.73, 0.61), "size": Vector2(90, 64), "font": 15},
	"heavy_attack": {"label": "HEAVY", "center": Vector2(0.83, 0.61), "size": Vector2(90, 64), "font": 15},
	"light_attack": {"label": "ATTACK", "center": Vector2(0.93, 0.61), "size": Vector2(92, 72), "font": 15},
	"jump": {"label": "JUMP", "center": Vector2(0.92, 0.78), "size": Vector2(100, 72), "font": 15},
	"dodge": {"label": "DODGE", "center": Vector2(0.80, 0.89), "size": Vector2(95, 60), "font": 15},
	"run": {"label": "RUN", "center": Vector2(0.90, 0.89), "size": Vector2(95, 60), "font": 15},
	"interact": {"label": "REST", "center": Vector2(0.52, 0.90), "size": Vector2(92, 58), "font": 15}
}

func _ready() -> void:
	for action_name in CONTROL_LAYOUT:
		_create_visual_button(action_name, CONTROL_LAYOUT[action_name])
	_layout_controls()
	get_viewport().size_changed.connect(_layout_controls)

func _create_visual_button(action_name: String, spec: Dictionary) -> void:
	var button := Button.new()
	button.text = spec.label
	button.size = spec.size
	button.focus_mode = Control.FOCUS_NONE
	# Input is handled below, not by GUI focus, so multiple fingers can act at once.
	button.mouse_filter = Control.MOUSE_FILTER_IGNORE
	button.add_theme_font_size_override("font_size", spec.font)
	button.add_theme_color_override("font_color", BUTTON_STYLE.text)
	button.add_theme_color_override("font_hover_color", BUTTON_STYLE.text)
	button.add_theme_color_override("font_pressed_color", Color.WHITE)
	var normal := StyleBoxFlat.new()
	normal.bg_color = BUTTON_STYLE.bg
	normal.border_color = BUTTON_STYLE.border
	normal.set_border_width_all(2)
	normal.set_corner_radius_all(12)
	button.add_theme_stylebox_override("normal", normal)
	button.add_theme_stylebox_override("hover", normal)
	button.add_theme_stylebox_override("pressed", normal)
	add_child(button)
	_buttons[action_name] = button

func _layout_controls() -> void:
	var viewport_size := get_viewport().get_visible_rect().size
	for action_name in CONTROL_LAYOUT:
		var spec: Dictionary = CONTROL_LAYOUT[action_name]
		var button: Button = _buttons[action_name]
		button.position = Vector2(viewport_size.x * spec.center.x, viewport_size.y * spec.center.y) - button.size * 0.5

func _action_at(position: Vector2) -> StringName:
	for action_name in _buttons:
		var button: Button = _buttons[action_name]
		if Rect2(button.position, button.size).has_point(position):
			return StringName(action_name)
	return &""

func _hold_action(action: StringName) -> void:
	var holders: int = int(_action_holders.get(action, 0))
	_action_holders[action] = holders + 1
	if holders == 0:
		Input.action_press(action)
	var button: Button = _buttons.get(String(action))
	if button != null:
		button.modulate = Color(1.25, 1.12, 1.05, 1.0)

func _release_action(action: StringName) -> void:
	var holders: int = int(_action_holders.get(action, 0))
	if holders <= 1:
		_action_holders.erase(action)
		Input.action_release(action)
		var button: Button = _buttons.get(String(action))
		if button != null:
			button.modulate = Color.WHITE
	else:
		_action_holders[action] = holders - 1

func _input(event: InputEvent) -> void:
	if event is InputEventScreenTouch:
		if event.pressed:
			var action := _action_at(event.position)
			if action != &"":
				_touch_actions[event.index] = action
				_hold_action(action)
				get_viewport().set_input_as_handled()
		elif _touch_actions.has(event.index):
			var action: StringName = _touch_actions[event.index]
			_release_action(action)
			_touch_actions.erase(event.index)
			get_viewport().set_input_as_handled()
	elif event is InputEventMouseButton and event.button_index == MOUSE_BUTTON_LEFT:
		if event.pressed:
			_mouse_action = _action_at(event.position)
			if _mouse_action != &"":
				_hold_action(_mouse_action)
				get_viewport().set_input_as_handled()
		elif _mouse_action != &"":
			_release_action(_mouse_action)
			_mouse_action = &""
			get_viewport().set_input_as_handled()

func _exit_tree() -> void:
	for action in _action_holders.keys():
		Input.action_release(action)
	_action_holders.clear()
	_touch_actions.clear()
	if _mouse_action != &"":
		_mouse_action = &""
