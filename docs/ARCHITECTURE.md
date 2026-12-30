# ASHEN DAWN Planned JavaFX Architecture

## Beginner-Friendly Overview

ASHEN DAWN uses Java classes for game logic and JavaFX canvas rendering. The current loop updates game state and redraws the scene every frame.

The intended structure is:

```text
Application
  -> Scene and Canvas
  -> AnimationTimer
  -> InputHandler
  -> GameState or World
  -> Entity updates
  -> Collision and camera systems
  -> Canvas rendering
  -> Resource loading
```

## Current Application

- `AshenDawnApp` owns the JavaFX stage, canvas, scene, input, player, and animation loop.
- `Launcher` starts the JavaFX application for IDE use.
- `InputHandler` stores key state for movement and jumping.
- `Player` owns movement, velocity, ground state, facing direction, and current state.
- `SpriteAtlasLoader` reads JSON metadata and loads sprite sheets.
- `SpriteAnimation` advances frames and draws anchored sprite cells.

## Rendering

Rendering uses `GraphicsContext` on a 1280x720 JavaFX `Canvas`.

Current responsibilities:

- Clear and fill the sky.
- Draw the ground and ground line.
- Draw the player.
- Draw title text and control hints.

Future responsibilities should be split from `AshenDawnApp` into scene, world, entity, UI, and effect renderers.

## Animation

Each atlas supplies:

- Sprite strip path.
- Frame width and height.
- Loop behavior.
- Anchor.
- Duration per frame.

`SpriteAtlasLoader` resolves relative atlas image paths and loads them from the classpath. `SpriteAnimation` advances frames using delta time and draws the correct source rectangle.

Future animated entities should use the same atlas contract instead of separate ad hoc drawing code.

## Input

`InputHandler.attach(Scene)` listens for key press and release events.

Supported controls currently:

- A or Left: move left.
- D or Right: move right.
- Space: jump.

Future input systems should expose action names such as MoveLeft and Fire so keyboard, controller, and remapping support can share the same API.

## Player

`Player` owns:

- Position and velocity.
- Ground state.
- Facing direction.
- State selection.
- Animation selection.
- Movement and jump behavior.

Future additions should separate physics, combat, and health into dedicated components or managers while keeping `Player` as the entity coordinator.

## Zombie and AI

No zombie architecture or implementation exists yet.

Planned responsibilities:

- Zombie entity identity and hit points.
- State machine for idle, chase, attack, hurt, and death.
- Target selection.
- Path or ground movement.
- Attack timing.
- Spawn and pool management.

## Combat

No combat architecture is implemented yet.

Planned responsibilities:

- Weapon definitions and ammunition.
- Fire and melee actions.
- Projectile movement.
- Hit or damage resolution.
- Hitboxes and hurtboxes.
- Effects and event notifications.

## Collision

The current player code uses a simple ground coordinate and horizontal bounds. A future collision system should:

- Store physics rectangles separately from rendered sprites.
- Check ground, obstacles, entities, and attack volumes.
- Resolve movement and avoid sprite-pixel-based collision.
- Use delta time for stable updates.

## Camera

No camera system exists yet. The first implementation may follow the player with horizontal constraints and fixed screen interpolation. Camera movement must remain separate from player physics.

## Asset Loading

Assets are stored under `src/main/resources/assets`.

The loader should:

- Resolve paths from the classpath.
- Throw clear resource-loading errors.
- Read atlas metadata before use.
- Cache repeated assets where appropriate.
- Keep source atlases separate from target build output.

## Suggested Package Evolution

- `com.ashendawn.app` for application lifecycle.
- `com.ashendawn.animation` for atlas and animation systems.
- `com.ashendawn.input` for input.
- `com.ashendawn.player` for player implementation.
- `com.ashendawn.entities` for shared entity behavior.
- `com.ashendawn.combat` for weapons, projectiles, and damage.
- `com.ashendawn.world` for levels and collision.
- `com.ashendawn.ui` for HUD and menus.
- `com.ashendawn.audio` for audio.

Package moves should be done carefully and tested; they are not required for the next task.
