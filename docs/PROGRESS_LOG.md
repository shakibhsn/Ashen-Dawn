# ASHEN DAWN Progress Log

## 2026-12-24

### Completed

- Created the initial Maven project structure.
- Configured Java release 25.
- Added JavaFX Controls 25.0.5.
- Added JavaFX Maven plugin.
- Added Maven Wrapper with Maven 3.9.9.
- Created `AshenDawnApp` and `Launcher`.
- Added a basic JavaFX AnimationTimer loop.
- Added a 1280x720 window, placeholder sky, and ground rendering.
- Added keyboard input handling.
- Added player movement, jumping, acceleration, deceleration, facing, and bounds.
- Added player state enum and sprite animation support.
- Integrated the existing female player production assets.
- Preserved and documented the existing male red-jacket player production set.
- Confirmed the male player production audit passes all 10 checks.
- Verified the project compiles successfully with `mvnw -q -DskipTests compile`.
- Created the ASHEN DAWN documentation set.

### Pending

- Automated tests.
- Complete shoot, crouch, hurt, and death gameplay state transitions.
- Health and damage systems.
- Weapon behavior and combat.
- Zombie assets and AI.
- Effects and pickups.
- Level and world content.
- UI and game-state systems.
- Audio.
- Release packaging.

### Known Issues

- The female player is integrated, but shoot, crouch, hurt, and death states are defined and loaded without gameplay triggers.
- The current physics uses a fixed ground coordinate and simple horizontal bounds.
- There is no zombie or combat implementation.
- There is no camera or scrolling world.
- The current UI is placeholder title and hint text.
- The male asset README documents source-quality limitations, including minor reload/melee pixels and shoot-arm/socket behavior.

### Next Exact Task

Define the primary-player integration scope before implementing new gameplay:

1. Decide whether the integrated player remains the female set or whether the male red-jacket set will become the primary reference.
2. Complete a single-player state map for idle, run, jump, crouch, shoot, hurt, and death.
3. Define health, damage, and respawn behavior only after the player-choice decision.
4. Add focused tests for movement and state transitions after the state map is agreed.
