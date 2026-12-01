extends CharacterBody3D

const MOVE_SPEED := 3.2
const LOOK_SENSITIVITY := 0.003
const JOYSTICK_RADIUS := 76.0

var camera: Camera3D
var pitch := 0.0
var joystick_vector := Vector2.ZERO
var joystick_touch := -1
var look_touch := -1
var look_last := Vector2.ZERO
var joystick_center := Vector2(112, -112)
var ui_layer: CanvasLayer
var joystick_base: ColorRect
var joystick_knob: ColorRect
var hint: Label

func _ready() -> void:
    _build_player()
    _build_mobile_controls()
    if not OS.has_feature("mobile"):
        Input.mouse_mode = Input.MOUSE_MODE_CAPTURED

func _build_player() -> void:
    var collider := CollisionShape3D.new()
    var capsule := CapsuleShape3D.new()
    capsule.radius = 0.32
    capsule.height = 1.7
    collider.shape = capsule
    collider.position.y = 0.85
    add_child(collider)

    camera = Camera3D.new()
    camera.position.y = 1.55
    camera.current = true
    add_child(camera)

func _build_mobile_controls() -> void:
    ui_layer = CanvasLayer.new()
    add_child(ui_layer)

    joystick_base = ColorRect.new()
    joystick_base.color = Color(0.15, 0.16, 0.18, 0.42)
    joystick_base.size = Vector2(132, 132)
    joystick_base.position = Vector2(42, -174)
    joystick_base.set_anchors_preset(Control.PRESET_BOTTOM_LEFT)
    ui_layer.add_child(joystick_base)

    joystick_knob = ColorRect.new()
    joystick_knob.color = Color(0.75, 0.77, 0.8, 0.7)
    joystick_knob.size = Vector2(54, 54)
    joystick_knob.position = Vector2(39, 39)
    joystick_base.add_child(joystick_knob)

    hint = Label.new()
    hint.text = "Левый круг — движение   •   Правая часть экрана — обзор"
    hint.add_theme_font_size_override("font_size", 17)
    hint.add_theme_color_override("font_color", Color(0.9, 0.9, 0.9, 0.85))
    hint.set_anchors_preset(Control.PRESET_BOTTOM_WIDE)
    hint.position = Vector2(190, -42)
    ui_layer.add_child(hint)

func _physics_process(_delta: float) -> void:
    var input_vector := joystick_vector
    if Input.is_key_pressed(KEY_W) or Input.is_key_pressed(KEY_UP):
        input_vector.y -= 1.0
    if Input.is_key_pressed(KEY_S) or Input.is_key_pressed(KEY_DOWN):
        input_vector.y += 1.0
    if Input.is_key_pressed(KEY_A) or Input.is_key_pressed(KEY_LEFT):
        input_vector.x -= 1.0
    if Input.is_key_pressed(KEY_D) or Input.is_key_pressed(KEY_RIGHT):
        input_vector.x += 1.0
    input_vector = input_vector.limit_length(1.0)

    var direction := (global_transform.basis * Vector3(input_vector.x, 0, input_vector.y)).normalized()
    velocity.x = direction.x * MOVE_SPEED
    velocity.z = direction.z * MOVE_SPEED
    if not is_on_floor():
        velocity.y -= 18.0 * _delta
    else:
        velocity.y = -0.2
    move_and_slide()

func _unhandled_input(event: InputEvent) -> void:
    if event is InputEventMouseMotion and Input.mouse_mode == Input.MOUSE_MODE_CAPTURED:
        _rotate_view(event.relative)
    elif event is InputEventMouseButton and event.pressed and event.button_index == MOUSE_BUTTON_LEFT:
        if not OS.has_feature("mobile"):
            Input.mouse_mode = Input.MOUSE_MODE_CAPTURED
    elif event is InputEventScreenTouch:
        if event.pressed:
            if event.position.x < get_viewport().get_visible_rect().size.x * 0.45 and joystick_touch == -1:
                joystick_touch = event.index
                _update_joystick(event.position)
            elif look_touch == -1:
                look_touch = event.index
                look_last = event.position
        else:
            if event.index == joystick_touch:
                joystick_touch = -1
                joystick_vector = Vector2.ZERO
                joystick_knob.position = Vector2(39, 39)
            if event.index == look_touch:
                look_touch = -1
    elif event is InputEventScreenDrag:
        if event.index == joystick_touch:
            _update_joystick(event.position)
        elif event.index == look_touch:
            _rotate_view(event.relative)

func _update_joystick(screen_pos: Vector2) -> void:
    var rect := get_viewport().get_visible_rect()
    var center := Vector2(108, rect.size.y - 108)
    var offset := (screen_pos - center).limit_length(JOYSTICK_RADIUS)
    joystick_vector = Vector2(offset.x, offset.y) / JOYSTICK_RADIUS
    joystick_knob.position = Vector2(39, 39) + offset * 0.42

func _rotate_view(relative: Vector2) -> void:
    rotate_y(-relative.x * LOOK_SENSITIVITY)
    pitch = clamp(pitch - relative.y * LOOK_SENSITIVITY, deg_to_rad(-75), deg_to_rad(75))
    camera.rotation.x = pitch
