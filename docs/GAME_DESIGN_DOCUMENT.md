# ASHEN DAWN Game Design Document

## Game Concept

ASHEN DAWN is planned as a polished 2D side-scrolling zombie survival game built with Java 25, JavaFX, and Maven. The player fights through hazardous environments, manages limited resources, and survives escalating zombie encounters.

The first playable scope will be a small, controlled survival scene. Broad systems should be added only after the player and core encounter loop are stable.

## Core Gameplay Loop

The planned loop is:

1. Enter a scene.
2. Navigate the environment.
3. Locate or respond to threats.
4. Use movement and weapons to survive.
5. Collect resources or objectives.
6. Reach the encounter goal or survive until completion.

The design should remain readable and performance-stable before adding multiple zombie types or complex progression.

## Player Mechanics

### Existing Implementation

- Movement left and right with A/D or arrow keys.
- Jump with Space.
- Ground and air acceleration/deceleration.
- Horizontal movement limits.
- Facing direction.
- Idle, run, jump, shoot, crouch, hurt, and death states.
- Bottom-center sprite anchoring.
- Fixed 1280x720 JavaFX scene.

### Planned Mechanics

- Health and damage.
- One or more player weapon selections.
- Reloading and ammunition.
- Melee combat.
- Knockback and invulnerability timing.
- Crouching as a controllable state.
- Consistent attack and damage hitboxes.
- Respawn or game-over behavior.

## Zombie Types

No zombie types or assets are implemented yet. Future designs must be defined through asset and balance review rather than invented in code.

Candidate categories should not be added until approved as part of asset production:

- Standard walker.
- Fast runner.
- Armored or heavy zombie.
- Ranged or environmental-threat zombie.

These are proposal categories, not confirmed game content.

## Weapons

The existing male player asset set contains separate weapon-arm artwork for:

- Pistol.
- SMG.
- Shotgun.
- Rifle.

Firing, damage, ammunition and reloading are implemented. Unlock rules (approved 2026-12-31):

- The male starts with the pistol. SMG, shotgun and rifle are unlocked by level pickups.
- Locked weapons cannot be selected with Q.
- A first pickup unlocks the weapon with a full magazine and half its maximum reserve, and equips it.
- A repeat pickup adds one magazine to the reserve without changing the weapon in hand. It stays on the ground if the reserve is full.
- A new game resets unlocks and ammunition.
- The female is rifle-only.

Level 1 places the SMG at x=1700, the shotgun at x=2900 and the rifle at x=4220. Positions are in
`Level01`; art is `assets/weapons/pickup_<weapon>.png`, drawn at 0.13 scale. A normal game leaves out
any pickup whose art is missing.

Existing melee slash and muzzle flash FX are art assets, not connected gameplay systems.

## Items

No item system exists yet. Planned item categories will be defined only when needed, but may include:

- Health recovery.
- Ammunition.
- Temporary defense or damage effects.
- Quest or encounter objectives.

## Environment Concepts

The current scene contains a flat dark sky and ground. A final environment may include:

- Street and industrial zones.
- Interior or shelter areas.
- Debris and traversal obstacles.
- Parallax background layers.
- Objective markers and level exits.

No environment artwork beyond the current player assets and minimal placeholder scene exists.

## Game Systems

Planned systems include:

- Animation and sprite atlas loading.
- Input handling.
- Player state management.
- Zombie AI.
- Combat and damage.
- Collision.
- Camera.
- Spawn and encounter management.
- HUD and menus.
- Audio.
- Save/settings support if confirmed as necessary.

## Scope and Design Rules

- Preserve the two existing player characters.
- Do not recreate existing artwork.
- Do not add gameplay features before the project foundation and player integration are complete.
- Prefer data-driven atlases and configuration over hard-coded art assumptions.
- Keep new systems small, tested, and beginner-readable.
