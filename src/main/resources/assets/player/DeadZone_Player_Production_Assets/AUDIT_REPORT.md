# DEAD ZONE Player — Quality Audit

Run automatically on the files in this folder.

| # | Check | Result | Pass | Warn | Fail |
|---|---|---|---|---|---|
| 1 | Frame count | **PASS** | 10 | 0 | 0 |
| 2 | Dimensions | **PASS** | 46 | 0 | 0 |
| 3 | RGBA/transparency | **PASS** | 37 | 0 | 0 |
| 4 | Baseline | **PASS** | 37 | 0 | 0 |
| 5 | Proportions | **PASS** | 20 | 0 | 0 |
| 6 | Identity | **PASS** | 37 | 0 | 0 |
| 7 | Frame order | **PASS** | 37 | 0 | 0 |
| 8 | Background | **PASS** | 37 | 0 | 0 |
| 9 | No embedded weapon | **PASS** | 9 | 0 | 0 |
| 10 | Weapon arms | **PASS** | 9 | 0 | 0 |

## Details

### 1 Frame count
- PASS — 37 body frames in total (expected 37)
- PASS — idle: 4 frames (expected 4)
- PASS — walk: 6 frames (expected 6)
- PASS — run: 6 frames (expected 6)
- PASS — jump: 3 frames (expected 3)
- PASS — shoot: 2 frames (expected 2)
- PASS — reload: 4 frames (expected 4)
- PASS — melee: 4 frames (expected 4)
- PASS — hurt: 2 frames (expected 2)
- PASS — death: 6 frames (expected 6)

### 2 Dimensions
- PASS — idle strip 384x144
- PASS — idle_00.png 96x144
- PASS — idle_01.png 96x144
- PASS — idle_02.png 96x144
- PASS — idle_03.png 96x144
- PASS — walk strip 576x144
- PASS — walk_00.png 96x144
- PASS — walk_01.png 96x144
- PASS — walk_02.png 96x144
- PASS — walk_03.png 96x144
- PASS — walk_04.png 96x144
- PASS — walk_05.png 96x144
- PASS — run strip 576x144
- PASS — run_00.png 96x144
- PASS — run_01.png 96x144
- PASS — run_02.png 96x144
- PASS — run_03.png 96x144
- PASS — run_04.png 96x144
- PASS — run_05.png 96x144
- PASS — jump strip 288x144
- PASS — jump_00.png 96x144
- PASS — jump_01.png 96x144
- PASS — jump_02.png 96x144
- PASS — shoot strip 192x144
- PASS — shoot_00.png 96x144
- PASS — shoot_01.png 96x144
- PASS — reload strip 384x144
- PASS — reload_00.png 96x144
- PASS — reload_01.png 96x144
- PASS — reload_02.png 96x144
- PASS — reload_03.png 96x144
- PASS — melee strip 384x144
- PASS — melee_00.png 96x144
- PASS — melee_01.png 96x144
- PASS — melee_02.png 96x144
- PASS — melee_03.png 96x144
- PASS — hurt strip 192x144
- PASS — hurt_00.png 96x144
- PASS — hurt_01.png 96x144
- PASS — death strip 576x144
- PASS — death_00.png 96x144
- PASS — death_01.png 96x144
- PASS — death_02.png 96x144
- PASS — death_03.png 96x144
- PASS — death_04.png 96x144
- PASS — death_05.png 96x144

### 3 RGBA/transparency
- PASS — idle_00.png mode RGBA, 58% fully transparent
- PASS — idle_01.png mode RGBA, 58% fully transparent
- PASS — idle_02.png mode RGBA, 58% fully transparent
- PASS — idle_03.png mode RGBA, 58% fully transparent
- PASS — walk_00.png mode RGBA, 59% fully transparent
- PASS — walk_01.png mode RGBA, 62% fully transparent
- PASS — walk_02.png mode RGBA, 60% fully transparent
- PASS — walk_03.png mode RGBA, 58% fully transparent
- PASS — walk_04.png mode RGBA, 60% fully transparent
- PASS — walk_05.png mode RGBA, 59% fully transparent
- PASS — run_00.png mode RGBA, 59% fully transparent
- PASS — run_01.png mode RGBA, 61% fully transparent
- PASS — run_02.png mode RGBA, 62% fully transparent
- PASS — run_03.png mode RGBA, 61% fully transparent
- PASS — run_04.png mode RGBA, 61% fully transparent
- PASS — run_05.png mode RGBA, 60% fully transparent
- PASS — jump_00.png mode RGBA, 57% fully transparent
- PASS — jump_01.png mode RGBA, 58% fully transparent
- PASS — jump_02.png mode RGBA, 56% fully transparent
- PASS — shoot_00.png mode RGBA, 58% fully transparent
- PASS — shoot_01.png mode RGBA, 58% fully transparent
- PASS — reload_00.png mode RGBA, 59% fully transparent
- PASS — reload_01.png mode RGBA, 61% fully transparent
- PASS — reload_02.png mode RGBA, 62% fully transparent
- PASS — reload_03.png mode RGBA, 61% fully transparent
- PASS — melee_00.png mode RGBA, 59% fully transparent
- PASS — melee_01.png mode RGBA, 63% fully transparent
- PASS — melee_02.png mode RGBA, 58% fully transparent
- PASS — melee_03.png mode RGBA, 60% fully transparent
- PASS — hurt_00.png mode RGBA, 57% fully transparent
- PASS — hurt_01.png mode RGBA, 56% fully transparent
- PASS — death_00.png mode RGBA, 58% fully transparent
- PASS — death_01.png mode RGBA, 61% fully transparent
- PASS — death_02.png mode RGBA, 60% fully transparent
- PASS — death_03.png mode RGBA, 61% fully transparent
- PASS — death_04.png mode RGBA, 64% fully transparent
- PASS — death_05.png mode RGBA, 77% fully transparent

### 4 Baseline
- PASS — idle_00.png lowest solid pixel y=142
- PASS — idle_01.png lowest solid pixel y=142
- PASS — idle_02.png lowest solid pixel y=142
- PASS — idle_03.png lowest solid pixel y=142
- PASS — walk_00.png lowest solid pixel y=142
- PASS — walk_01.png lowest solid pixel y=142
- PASS — walk_02.png lowest solid pixel y=142
- PASS — walk_03.png lowest solid pixel y=142
- PASS — walk_04.png lowest solid pixel y=142
- PASS — walk_05.png lowest solid pixel y=142
- PASS — run_00.png lowest solid pixel y=142
- PASS — run_01.png lowest solid pixel y=142
- PASS — run_02.png lowest solid pixel y=142
- PASS — run_03.png lowest solid pixel y=142
- PASS — run_04.png lowest solid pixel y=142
- PASS — run_05.png lowest solid pixel y=142
- PASS — jump_00.png lowest solid pixel y=142
- PASS — jump_01.png lowest solid pixel y=142
- PASS — jump_02.png lowest solid pixel y=142
- PASS — shoot_00.png lowest solid pixel y=142
- PASS — shoot_01.png lowest solid pixel y=142
- PASS — reload_00.png lowest solid pixel y=142
- PASS — reload_01.png lowest solid pixel y=142
- PASS — reload_02.png lowest solid pixel y=142
- PASS — reload_03.png lowest solid pixel y=142
- PASS — melee_00.png lowest solid pixel y=142
- PASS — melee_01.png lowest solid pixel y=142
- PASS — melee_02.png lowest solid pixel y=142
- PASS — melee_03.png lowest solid pixel y=142
- PASS — hurt_00.png lowest solid pixel y=142
- PASS — hurt_01.png lowest solid pixel y=142
- PASS — death_00.png lowest solid pixel y=142
- PASS — death_01.png lowest solid pixel y=142
- PASS — death_02.png lowest solid pixel y=142
- PASS — death_03.png lowest solid pixel y=142
- PASS — death_04.png lowest solid pixel y=142
- PASS — death_05.png lowest solid pixel y=142

### 5 Proportions
- PASS — idle[0] standing height 132px (median 135), hair width 48px (median 49)
- PASS — idle[1] standing height 132px (median 135), hair width 49px (median 49)
- PASS — idle[2] standing height 131px (median 135), hair width 48px (median 49)
- PASS — idle[3] standing height 132px (median 135), hair width 49px (median 49)
- PASS — walk[0] standing height 133px (median 135), hair width 50px (median 49)
- PASS — walk[1] standing height 135px (median 135), hair width 49px (median 49)
- PASS — walk[2] standing height 135px (median 135), hair width 49px (median 49)
- PASS — walk[3] standing height 136px (median 135), hair width 50px (median 49)
- PASS — walk[4] standing height 135px (median 135), hair width 49px (median 49)
- PASS — walk[5] standing height 136px (median 135), hair width 50px (median 49)
- PASS — shoot[0] standing height 135px (median 135), hair width 51px (median 49)
- PASS — shoot[1] standing height 135px (median 135), hair width 51px (median 49)
- PASS — reload[0] standing height 137px (median 135), hair width 50px (median 49)
- PASS — reload[1] standing height 136px (median 135), hair width 49px (median 49)
- PASS — reload[2] standing height 135px (median 135), hair width 48px (median 49)
- PASS — reload[3] standing height 135px (median 135), hair width 50px (median 49)
- PASS — hurt[0] standing height 129px (median 135), hair width 52px (median 49)
- PASS — hurt[1] standing height 130px (median 135), hair width 53px (median 49)
- PASS — death[0] standing height 126px (median 135), hair width 48px (median 49) — staggering crouch, shorter by pose
- PASS — death[1] standing height 129px (median 135), hair width 49px (median 49)

### 6 Identity
- PASS — idle_00.png hair_black 50%, jacket_maroon 10%, white_stripe_shirt 5%, skin 7%
- PASS — idle_01.png hair_black 50%, jacket_maroon 10%, white_stripe_shirt 5%, skin 8%
- PASS — idle_02.png hair_black 50%, jacket_maroon 10%, white_stripe_shirt 5%, skin 8%
- PASS — idle_03.png hair_black 50%, jacket_maroon 10%, white_stripe_shirt 5%, skin 8%
- PASS — walk_00.png hair_black 50%, jacket_maroon 11%, white_stripe_shirt 5%, skin 8%
- PASS — walk_01.png hair_black 50%, jacket_maroon 11%, white_stripe_shirt 4%, skin 8%
- PASS — walk_02.png hair_black 51%, jacket_maroon 10%, white_stripe_shirt 5%, skin 9%
- PASS — walk_03.png hair_black 53%, jacket_maroon 10%, white_stripe_shirt 4%, skin 8%
- PASS — walk_04.png hair_black 51%, jacket_maroon 10%, white_stripe_shirt 5%, skin 8%
- PASS — walk_05.png hair_black 52%, jacket_maroon 11%, white_stripe_shirt 4%, skin 9%
- PASS — run_00.png hair_black 54%, jacket_maroon 10%, white_stripe_shirt 3%, skin 9%
- PASS — run_01.png hair_black 56%, jacket_maroon 10%, white_stripe_shirt 3%, skin 7%
- PASS — run_02.png hair_black 55%, jacket_maroon 9%, white_stripe_shirt 3%, skin 8%
- PASS — run_03.png hair_black 56%, jacket_maroon 9%, white_stripe_shirt 3%, skin 8%
- PASS — run_04.png hair_black 57%, jacket_maroon 8%, white_stripe_shirt 3%, skin 8%
- PASS — run_05.png hair_black 59%, jacket_maroon 8%, white_stripe_shirt 2%, skin 8%
- PASS — jump_00.png hair_black 52%, jacket_maroon 10%, white_stripe_shirt 3%, skin 10%
- PASS — jump_01.png hair_black 52%, jacket_maroon 10%, white_stripe_shirt 3%, skin 11%
- PASS — jump_02.png hair_black 55%, jacket_maroon 10%, white_stripe_shirt 3%, skin 9%
- PASS — shoot_00.png hair_black 55%, jacket_maroon 9%, white_stripe_shirt 3%, skin 4%
- PASS — shoot_01.png hair_black 56%, jacket_maroon 9%, white_stripe_shirt 3%, skin 4%
- PASS — reload_00.png hair_black 59%, jacket_maroon 8%, white_stripe_shirt 2%, skin 7%
- PASS — reload_01.png hair_black 59%, jacket_maroon 8%, white_stripe_shirt 2%, skin 7%
- PASS — reload_02.png hair_black 57%, jacket_maroon 8%, white_stripe_shirt 3%, skin 6%
- PASS — reload_03.png hair_black 58%, jacket_maroon 8%, white_stripe_shirt 3%, skin 6%
- PASS — melee_00.png hair_black 55%, jacket_maroon 10%, white_stripe_shirt 3%, skin 6%
- PASS — melee_01.png hair_black 57%, jacket_maroon 8%, white_stripe_shirt 2%, skin 7%
- PASS — melee_02.png hair_black 55%, jacket_maroon 9%, white_stripe_shirt 3%, skin 7%
- PASS — melee_03.png hair_black 57%, jacket_maroon 9%, white_stripe_shirt 3%, skin 7%
- PASS — hurt_00.png hair_black 53%, jacket_maroon 10%, white_stripe_shirt 3%, skin 9%
- PASS — hurt_01.png hair_black 52%, jacket_maroon 10%, white_stripe_shirt 3%, skin 9%
- PASS — death_00.png hair_black 51%, jacket_maroon 11%, white_stripe_shirt 4%, skin 7%
- PASS — death_01.png hair_black 51%, jacket_maroon 10%, white_stripe_shirt 4%, skin 8%
- PASS — death_02.png hair_black 54%, jacket_maroon 10%, white_stripe_shirt 3%, skin 8%
- PASS — death_03.png hair_black 52%, jacket_maroon 10%, white_stripe_shirt 3%, skin 7%
- PASS — death_04.png hair_black 51%, jacket_maroon 12%, white_stripe_shirt 2%, skin 11%
- PASS — death_05.png hair_black 59%, jacket_maroon 12%, white_stripe_shirt 1%, skin 6%

### 7 Frame order
- PASS — idle[0] = idle_00.png = strip cell 0 = atlas entry 0
- PASS — idle[1] = idle_01.png = strip cell 1 = atlas entry 1
- PASS — idle[2] = idle_02.png = strip cell 2 = atlas entry 2
- PASS — idle[3] = idle_03.png = strip cell 3 = atlas entry 3
- PASS — walk[0] = walk_00.png = strip cell 0 = atlas entry 0
- PASS — walk[1] = walk_01.png = strip cell 1 = atlas entry 1
- PASS — walk[2] = walk_02.png = strip cell 2 = atlas entry 2
- PASS — walk[3] = walk_03.png = strip cell 3 = atlas entry 3
- PASS — walk[4] = walk_04.png = strip cell 4 = atlas entry 4
- PASS — walk[5] = walk_05.png = strip cell 5 = atlas entry 5
- PASS — run[0] = run_00.png = strip cell 0 = atlas entry 0
- PASS — run[1] = run_01.png = strip cell 1 = atlas entry 1
- PASS — run[2] = run_02.png = strip cell 2 = atlas entry 2
- PASS — run[3] = run_03.png = strip cell 3 = atlas entry 3
- PASS — run[4] = run_04.png = strip cell 4 = atlas entry 4
- PASS — run[5] = run_05.png = strip cell 5 = atlas entry 5
- PASS — jump[0] = jump_00.png = strip cell 0 = atlas entry 0
- PASS — jump[1] = jump_01.png = strip cell 1 = atlas entry 1
- PASS — jump[2] = jump_02.png = strip cell 2 = atlas entry 2
- PASS — shoot[0] = shoot_00.png = strip cell 0 = atlas entry 0
- PASS — shoot[1] = shoot_01.png = strip cell 1 = atlas entry 1
- PASS — reload[0] = reload_00.png = strip cell 0 = atlas entry 0
- PASS — reload[1] = reload_01.png = strip cell 1 = atlas entry 1
- PASS — reload[2] = reload_02.png = strip cell 2 = atlas entry 2
- PASS — reload[3] = reload_03.png = strip cell 3 = atlas entry 3
- PASS — melee[0] = melee_00.png = strip cell 0 = atlas entry 0
- PASS — melee[1] = melee_01.png = strip cell 1 = atlas entry 1
- PASS — melee[2] = melee_02.png = strip cell 2 = atlas entry 2
- PASS — melee[3] = melee_03.png = strip cell 3 = atlas entry 3
- PASS — hurt[0] = hurt_00.png = strip cell 0 = atlas entry 0
- PASS — hurt[1] = hurt_01.png = strip cell 1 = atlas entry 1
- PASS — death[0] = death_00.png = strip cell 0 = atlas entry 0
- PASS — death[1] = death_01.png = strip cell 1 = atlas entry 1
- PASS — death[2] = death_02.png = strip cell 2 = atlas entry 2
- PASS — death[3] = death_03.png = strip cell 3 = atlas entry 3
- PASS — death[4] = death_04.png = strip cell 4 = atlas entry 4
- PASS — death[5] = death_05.png = strip cell 5 = atlas entry 5

### 8 Background
- PASS — idle_00.png edges clear, 0 detached piece(s), stray pixels=0
- PASS — idle_01.png edges clear, 0 detached piece(s), stray pixels=0
- PASS — idle_02.png edges clear, 0 detached piece(s), stray pixels=0
- PASS — idle_03.png edges clear, 0 detached piece(s), stray pixels=0
- PASS — walk_00.png edges clear, 0 detached piece(s), stray pixels=0
- PASS — walk_01.png edges clear, 0 detached piece(s), stray pixels=0
- PASS — walk_02.png edges clear, 0 detached piece(s), stray pixels=0
- PASS — walk_03.png edges clear, 0 detached piece(s), stray pixels=0
- PASS — walk_04.png edges clear, 0 detached piece(s), stray pixels=0
- PASS — walk_05.png edges clear, 0 detached piece(s), stray pixels=0
- PASS — run_00.png edges clear, 0 detached piece(s), stray pixels=0
- PASS — run_01.png edges clear, 0 detached piece(s), stray pixels=0
- PASS — run_02.png edges clear, 0 detached piece(s), stray pixels=0
- PASS — run_03.png edges clear, 0 detached piece(s), stray pixels=0
- PASS — run_04.png edges clear, 0 detached piece(s), stray pixels=0
- PASS — run_05.png edges clear, 0 detached piece(s), stray pixels=0
- PASS — jump_00.png edges clear, 0 detached piece(s), stray pixels=0
- PASS — jump_01.png edges clear, 0 detached piece(s), stray pixels=0
- PASS — jump_02.png edges clear, 0 detached piece(s), stray pixels=0
- PASS — shoot_00.png edges clear, 0 detached piece(s), stray pixels=0
- PASS — shoot_01.png edges clear, 0 detached piece(s), stray pixels=0
- PASS — reload_00.png edges clear, 0 detached piece(s), stray pixels=0
- PASS — reload_01.png edges clear, 0 detached piece(s), stray pixels=0
- PASS — reload_02.png edges clear, 0 detached piece(s), stray pixels=0
- PASS — reload_03.png edges clear, 0 detached piece(s), stray pixels=0
- PASS — melee_00.png edges clear, 0 detached piece(s), stray pixels=0
- PASS — melee_01.png edges clear, 2 detached piece(s), stray pixels=2
- PASS — melee_02.png edges clear, 0 detached piece(s), stray pixels=0
- PASS — melee_03.png edges clear, 0 detached piece(s), stray pixels=0
- PASS — hurt_00.png edges clear, 0 detached piece(s), stray pixels=0
- PASS — hurt_01.png edges clear, 0 detached piece(s), stray pixels=0
- PASS — death_00.png edges clear, 0 detached piece(s), stray pixels=0
- PASS — death_01.png edges clear, 0 detached piece(s), stray pixels=0
- PASS — death_02.png edges clear, 0 detached piece(s), stray pixels=0
- PASS — death_03.png edges clear, 0 detached piece(s), stray pixels=0
- PASS — death_04.png edges clear, 0 detached piece(s), stray pixels=0
- PASS — death_05.png edges clear, 0 detached piece(s), stray pixels=0

### 9 No embedded weapon
- PASS — idle: master pose, no weapon
- PASS — walk: sheet walk drawings, no weapon
- PASS — run: no weapon
- PASS — jump: no weapon
- PASS — shoot: pistol + flash removed, aiming forearm cut at the socket
- PASS — reload: pistol removed, area refilled from jacket/jeans
- PASS — melee: knife removed from strike/recovery, slash moved to FX
- PASS — hurt: no weapon
- PASS — death: no weapon

### 10 Weapon arms
- PASS — pistol: 28x10 RGBA, pivot (0.0, 7.25) on sleeve, muzzle (24.0, 1.5), offset consistent
- PASS — pistol@2x: 56x20
- PASS — smg: 36x10 RGBA, pivot (0.0, 7.25) on sleeve, muzzle (34.0, 4.0), offset consistent
- PASS — smg@2x: 72x20
- PASS — shotgun: 48x10 RGBA, pivot (0.0, 7.25) on sleeve, muzzle (37.5, 3.25), offset consistent
- PASS — shotgun@2x: 96x20
- PASS — rifle: 56x10 RGBA, pivot (0.0, 7.25) on sleeve, muzzle (41.5, 3.75), offset consistent
- PASS — rifle@2x: 112x20
- PASS — rotation test: pivot stays attached and muzzle formula hits the barrel at -45..+45 deg
