extends Node3D

const PLAYER_SCRIPT = preload("res://player.gd")

func _ready() -> void:
    _make_world()
    var player := CharacterBody3D.new()
    player.name = "Player"
    player.set_script(PLAYER_SCRIPT)
    add_child(player)
    player.position = Vector3(0, 0, 2.8)
    _make_room_details()

func _material(color: Color, roughness: float = 0.9) -> StandardMaterial3D:
    var mat := StandardMaterial3D.new()
    mat.albedo_color = color
    mat.roughness = roughness
    return mat

func _box(parent: Node3D, name: String, size: Vector3, pos: Vector3, mat: Material) -> MeshInstance3D:
    var mesh_instance := MeshInstance3D.new()
    mesh_instance.name = name
    var mesh := BoxMesh.new()
    mesh.size = size
    mesh_instance.mesh = mesh
    mesh_instance.position = pos
    mesh_instance.material_override = mat
    parent.add_child(mesh_instance)
    var body := StaticBody3D.new()
    body.name = name + "Collision"
    mesh_instance.add_child(body)
    var collision := CollisionShape3D.new()
    var shape := BoxShape3D.new()
    shape.size = size
    collision.shape = shape
    body.add_child(collision)
    return mesh_instance

func _make_world() -> void:
    var world_env := WorldEnvironment.new()
    var env := Environment.new()
    env.background_mode = Environment.BG_COLOR
    env.background_color = Color(0.012, 0.015, 0.022)
    env.ambient_light_source = Environment.AMBIENT_SOURCE_COLOR
    env.ambient_light_color = Color(0.23, 0.25, 0.30)
    env.ambient_light_energy = 0.35
    env.tonemap_mode = Environment.TONE_MAPPER_FILMIC
    world_env.environment = env
    add_child(world_env)

    var room := Node3D.new()
    room.name = "Room"
    add_child(room)
    var wall := _material(Color(0.24, 0.23, 0.21))
    var floor_mat := _material(Color(0.16, 0.14, 0.12))
    var ceiling := _material(Color(0.10, 0.105, 0.11))
    var wood := _material(Color(0.20, 0.12, 0.075))
    _box(room, "Floor", Vector3(10, 0.2, 10), Vector3(0, -0.1, 0), floor_mat)
    _box(room, "Ceiling", Vector3(10, 0.2, 10), Vector3(0, 3.2, 0), ceiling)
    _box(room, "BackWall", Vector3(10, 3.2, 0.2), Vector3(0, 1.5, -5), wall)
    _box(room, "LeftWall", Vector3(0.2, 3.2, 10), Vector3(-5, 1.5, 0), wall)
    _box(room, "RightWall", Vector3(0.2, 3.2, 10), Vector3(5, 1.5, 0), wall)
    _box(room, "FrontWallLeft", Vector3(3.2, 3.2, 0.2), Vector3(-3.4, 1.5, 5), wall)
    _box(room, "FrontWallRight", Vector3(3.2, 3.2, 0.2), Vector3(3.4, 1.5, 5), wall)
    _box(room, "Door", Vector3(1.6, 2.5, 0.12), Vector3(0, 1.15, 5), wood)

    var lamp := OmniLight3D.new()
    lamp.name = "OldCeilingLamp"
    lamp.position = Vector3(0, 2.85, 0)
    lamp.light_color = Color(1.0, 0.72, 0.45)
    lamp.light_energy = 1.1
    lamp.omni_range = 7.0
    lamp.shadow_enabled = true
    add_child(lamp)

    var bed := _box(room, "OldBed", Vector3(2.4, 0.45, 1.5), Vector3(-2.8, 0.35, -2.7), wood)
    bed.rotation.y = -0.18
    _box(room, "Nightstand", Vector3(0.7, 0.8, 0.65), Vector3(2.8, 0.4, -3.2), wood)
    _box(room, "Wardrobe", Vector3(1.4, 2.4, 0.8), Vector3(3.7, 1.2, -1.5), wood)

func _make_room_details() -> void:
    var dust_light := OmniLight3D.new()
    dust_light.position = Vector3(-3.5, 2.0, -3.0)
    dust_light.light_color = Color(0.55, 0.65, 0.8)
    dust_light.light_energy = 0.25
    dust_light.omni_range = 3.0
    add_child(dust_light)
