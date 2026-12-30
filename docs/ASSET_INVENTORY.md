# ASHEN DAWN Asset Inventory

## Verification Status

The inventory below distinguishes assets confirmed in the project from missing or planned categories. Dimensions and frame counts are recorded only where they are available in the source atlas or audit documentation.

## Existing Male Player Production Set

Location: `src/main/resources/assets/player/DeadZone_Player_Production_Assets/`

Status: Completed production set; audit reports all 10 checks passing.

| Animation | Frame Count | Source Strip | Source Frame Size | State |
|---|---:|---|---|---|
| Idle | 4 | 384x144 | 96x144 | Completed |
| Walk | 6 | 576x144 | 96x144 | Completed |
| Run | 6 | 576x144 | 96x144 | Completed |
| Jump | 3 | 288x144 | 96x144 | Completed |
| Shoot | 2 | 192x144 | 96x144 | Completed |
| Reload | 4 | 384x144 | 96x144 | Completed |
| Melee | 4 | 384x144 | 96x144 | Completed |
| Hurt | 2 | 192x144 | 96x144 | Completed |
| Death | 6 | 576x144 | 96x144 | Completed |

Total verified body frames: 37.

Other male-set assets:

- Pistol arm: 28x10 game-size; 56x20 2x.
- SMG arm: 36x10 game-size; 72x20 2x.
- Shotgun arm: 48x10 game-size; 96x20 2x.
- Rifle arm: 56x10 game-size; 112x20 2x.
- Muzzle flash FX.
- Melee slash FX.
- PNG and GIF previews.
- JSON atlases and audit metadata.
- Python source-generation scripts.

The male set is not recreated or modified by the current implementation.

## Existing Female Player Production Set

Location: `src/main/resources/assets/player/DeadZone_Female_Production_Assets/`

Status: Completed asset set and currently integrated in `Player.java`.

| Animation | Frame Count | Atlas Frame Size | State |
|---|---:|---:|---|
| Idle | 6 | 96x144 | Completed and integrated |
| Run | 8 | 144x144 | Completed and integrated |
| Jump | 6 | 144x144 | Completed and integrated |
| Shoot | 6 | 144x144 | Completed and integrated |
| Crouch | 6 | 144x144 | Completed and integrated |
| Hurt | 4 | 144x144 | Completed and integrated |
| Death | 6 | 192x144 | Completed and integrated |

Strip dimensions are not listed here unless separately verified. Frame sizes are taken from the JSON atlas metadata.

The female set currently supplies idle, run, jump, shoot, crouch, hurt, and death atlases. The code does not yet trigger shoot, crouch, hurt, or death through gameplay behavior.

## Existing Code and Build Assets

- Java 25 Maven project.
- Maven Wrapper 3.9.9.
- JavaFX Controls 25.0.5.
- JavaFX Maven plugin.
- `AshenDawnApp` and `Launcher`.
- Sprite atlas loader and animation class.
- Input handler.
- Player model and state enum.

Status: Foundation and partial player integration complete.

## Missing Assets

| Category | Status |
|---|---|
| Zombie sprites and animations | Missing |
| Projectile and impact sprites | Missing |
| Blood and combat particle effects beyond existing male-set FX | Missing |
| Item and pickup sprites | Missing |
| Background and parallax assets | Missing |
| Ground, props, and collision art | Missing |
| UI/HUD/menu assets | Missing |
| Sound effects | Missing |
| Music | Missing |

No information for these categories is invented in this inventory.

## Planned Assets

Planned assets must be approved and dimension-verified before implementation. Categories include:

- Zombie walk, run, attack, hurt, and death animations.
- Standard and variant zombie types.
- Projectile and hit effects.
- Pickup and inventory icons.
- Street, shelter, and industrial environment tiles.
- Parallax layers.
- Main menu, pause, game-over, and HUD elements.
- Combat, UI, ambient, and music audio.
