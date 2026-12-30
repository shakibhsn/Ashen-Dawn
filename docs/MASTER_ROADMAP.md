# ASHEN DAWN Master Roadmap

## Phase Status

| Phase | Status | Summary |
|---|---|---|
| 1. Project Foundation | In progress | Java 25, JavaFX 25.0.5, Maven Wrapper, launcher, game loop, and basic rendering are present. |
| 2. Player Character System | In progress | Two production character sets exist; an integrated female character has movement and animation support. |
| 3. Zombie Asset Production | Pending | No zombie assets or zombie entity implementation are currently present. |
| 4. Weapons and Combat Assets | Pending | Male-set pistol, SMG, shotgun, rifle, muzzle flash, and melee slash assets exist, but combat gameplay is not implemented. |
| 5. Effects and Items | Pending | No complete item or environmental effects system is present. |
| 6. Environment and World Design | Pending | Only a minimal flat ground background exists; no world or level asset system is present. |
| 7. Zombie AI and Gameplay | Pending | No zombies or survival gameplay loop are implemented. |
| 8. UI and Game Systems | Pending | No menus, HUD, health/ammo UI, pause system, or settings system are implemented. |
| 9. Sound and Final Polish | Pending | No audio assets or sound system are present. |
| 10. Release Preparation | Pending | No release packaging or distribution process is documented or configured. |

## Phase 1: Project Foundation

### Tasks
- [x] Configure Maven with Java release 25.
- [x] Add JavaFX Controls dependency.
- [x] Add the JavaFX Maven plugin.
- [x] Add Maven Wrapper files.
- [x] Create the main application and IDE-friendly launcher.
- [x] Create a basic AnimationTimer game loop.
- [x] Create a 1280x720 fixed-size window and minimal ground scene.
- [x] Verify the project compiles with the Maven Wrapper.
- [ ] Add automated tests.
- [ ] Complete gameplay configuration and module organization.

### Completion Criteria
- Clean wrapper build.
- Launching reaches a stable JavaFX scene.
- Core systems are separated into understandable packages.

### Dependencies
None. This phase enables all later phases.

## Phase 2: Player Character System

### Tasks
- [x] Create and retain two existing player character asset sets.
- [x] Load female player atlases from classpath resources.
- [x] Implement idle, run, jump, shoot, crouch, hurt, and death state definitions.
- [x] Implement keyboard movement and jumping.
- [x] Implement facing direction, acceleration, deceleration, and ground clamping.
- [ ] Select and fully integrate the intended primary player character.
- [ ] Add complete state transitions for shoot, crouch, hurt, and death.
- [ ] Add player health and damage response.
- [ ] Add collision data independent of sprite rendering.
- [ ] Add tests for movement and state transitions.

### Completion Criteria
- Primary character is consistently selected.
- Movement, jumping, combat states, damage, and death all work through tested systems.
- Existing artwork is reused rather than recreated.

### Dependencies
- Phase 1

## Phase 3: Zombie Asset Production

### Tasks
- [ ] Define zombie type silhouette and visual rules.
- [ ] Produce or acquire approved zombie sprites.
- [ ] Create walk, run, attack, hurt, and death animations.
- [ ] Create sprite atlases and JSON metadata.
- [ ] Perform asset audit and inventory review.

### Dependencies
- Phase 1
- Phase 2
- Art Style Guide

## Phase 4: Weapons and Combat Assets

### Tasks
- [ ] Define weapon roster and combat behavior.
- [ ] Integrate existing male-set weapon arms and FX.
- [ ] Create or source projectile, impact, and reload visual assets.
- [ ] Implement weapon state and ammunition data.
- [ ] Implement hit detection and damage application.

### Dependencies
- Phase 2
- Phase 3 asset contracts

## Phase 5: Effects and Items

### Tasks
- [ ] Define approved item types.
- [ ] Create or source item pickup and effect assets.
- [ ] Implement pickups, temporary effects, and inventory data.
- [ ] Add muzzle, hit, blood, particles, and environmental effects.

### Dependencies
- Phase 3
- Phase 4

## Phase 6: Environment and World Design

### Tasks
- [ ] Define level scale and camera bounds.
- [ ] Create or source parallax backgrounds and tileable ground assets.
- [ ] Create collision and traversal geometry.
- [ ] Implement spawning areas and world streaming or scenes.

### Dependencies
- Phase 1
- Phase 2

## Phase 7: Zombie AI and Gameplay

### Tasks
- [ ] Implement zombie behavior states.
- [ ] Add pursuit, attack, and reaction behavior.
- [ ] Add wave or encounter director.
- [ ] Implement enemy spawning and cleanup.
- [ ] Integrate player damage and survival objectives.

### Dependencies
- Phase 2
- Phase 3
- Phase 4
- Phase 6

## Phase 8: UI and Game Systems

### Tasks
- [ ] Add title, pause, game-over, and settings screens.
- [ ] Add HUD for health, ammo, objectives, and status.
- [ ] Add game-state and scene management.
- [ ] Add save or settings support only when required.

### Dependencies
- Phase 7

## Phase 9: Sound and Final Polish

### Tasks
- [ ] Define sound categories.
- [ ] Source or create approved audio assets.
- [ ] Implement audio playback and volume settings.
- [ ] Tune movement, combat, camera, and visual feedback.

### Dependencies
- Phase 8

## Phase 10: Release Preparation

### Tasks
- [ ] Complete end-to-end playtesting.
- [ ] Package and test distributable builds.
- [ ] Add release metadata and required documentation.
- [ ] Confirm no generated or unrelated build artifacts are shipped.

### Dependencies
- Phase 9

## Current Progress and Pending Work

Completed:
- Maven/JavaFX foundation.
- Maven Wrapper.
- Basic JavaFX application loop and rendering.
- Keyboard input.
- Female and male player asset sets.
- Female player movement and animation loading.
- Male player production asset audit.
- A successful Maven compile verification performed on 2026-12-24.

Pending:
- Automated foundation tests.
- Full player state integration and damage model.
- Zombies and AI.
- Combat.
- Items and effects.
- Environment and world design.
- UI and systems.
- Audio.
- Release preparation.

The next exact development task is to define and implement the intended primary-player integration plan before any new gameplay features.
