# Roadmap Phase 2 - Level 1 in the game

Branch `phase-2`, from `phase-1`. Nothing pushed. (docs/PHASE_2_REPORT.md is from an earlier numbering and is unchanged.)

## Done
- Level 1 Abandoned City, 5120px long, ground line y=580.
- Camera with a dead zone at screen x 560-720, stopping at both ends; player limited to x 48-5072.
- Parallax: sky 0.05, skyline 0.25, street and road 1.0, foreground 1.25. Whole-pixel positions.
- Four road versions, one per screen. Twelve props. Fire, smoke, fog and ash.
- Asset problems are shown on screen with the exact resource path; no substitute art.
- Level files copied into src/main/resources/assets/levels/level-01/; originals untouched.
- Temporary fire and weathered props listed in that folder's TEMPORARY_ASSETS.md.

## Frame timing
Intel Iris Xe, 60Hz. Intervals between JavaFX animation pulses while walking the whole level.

| Run | Average FPS | Median | p95 | p99 | Max | Frames over 20ms | Over 33.4ms |
|---|---|---|---|---|---|---|---|
| Male, right | 60.0 | 16.03 | 17.20 | 32.34 | 32.98 | 45 of 1079 | 0 |
| Male, left | 60.0 | 16.05 | 17.06 | 32.54 | 33.25 | 28 of 629 | 0 |
| Female, right | 60.0 | 16.03 | 17.13 | 32.61 | 33.54 | 45 of 1080 | 1 |
| Female, left | 60.0 | 16.04 | 17.06 | 32.44 | 33.20 | 26 of 630 | 0 |
| Phase 1 flat screen, male, right | 60.0 | 16.05 | 17.18 | 32.60 | 33.27 | 46 of 1079 | 0 |

About 4% of frames take two refresh intervals. The flat Phase 1 screen does the same, so the level
drawing is not the cause. The cause has not been identified.

## Checks on the built game
- `mvnw javafx:run` opens on the selection screen and closes normally.
- Screenshots {male,female}_{start,middle,end}.png come from a harness that launched the built game and
  sent key and click events in-process. A physical keyboard and mouse were not used.
- With one level file, then one player file, removed from a throwaway copy of the build, the game showed
  the exact missing path (missing_file_screen.png). Character files report only the first one missing.

## Known limits
- Buildings repeat every 1280px until a second street section exists.
- Props have no collision (not in this phase). Characters are taller than the doors.

## Tests
`mvnw clean test`: 42 tests, 0 failures, 0 errors, 0 skipped (21 existing, 21 new).

| Test class | Test |
|---|---|
| CharacterSelectionTest | `choosingAgainReplacesTheChoice` |
| CharacterSelectionTest | `nothingIsSelectedAtFirstSoTheGameCannotStart` |
| GameConfigTest | `usesRequestedWindowDimensions` |
| GameSessionTest | `jumpPressedInTheAirIsNotSavedForLanding` |
| GameSessionTest | `movesRunsAndStops(PlayerCharacter)[1]` |
| GameSessionTest | `movesRunsAndStops(PlayerCharacter)[2]` |
| GameSessionTest | `mouseChoiceCarriesIntoGameplay` |
| GameSessionTest | `nothingChangesTheCharacterDuringGameplay(PlayerCharacter)[1]` |
| GameSessionTest | `nothingChangesTheCharacterDuringGameplay(PlayerCharacter)[2]` |
| GameSessionTest | `keyboardChoiceCarriesIntoGameplay` |
| GameSessionTest | `startButtonIsDisabledWithoutAChoice` |
| GameSessionTest | `releasingAllKeysStopsTheRunner` |
| GameSessionTest | `enterDoesNothingUntilACharacterIsChosen` |
| GameSessionTest | `holdingSpaceJumpsOnlyOnce(PlayerCharacter)[1]` |
| GameSessionTest | `holdingSpaceJumpsOnlyOnce(PlayerCharacter)[2]` |
| InputManagerTest | `keyRepeatIsNotANewPress` |
| InputManagerTest | `unusedPressExpiresAtEndOfFrame` |
| InputManagerTest | `losingFocusReleasesEveryKey` |
| LevelBoundaryTest | `playerAndCameraStopAtBothEnds(PlayerCharacter)[1]` |
| LevelBoundaryTest | `playerAndCameraStopAtBothEnds(PlayerCharacter)[2]` |
| CameraTest | `positionIsAlwaysAWholePixel` |
| CameraTest | `followsOnceTheTargetLeavesTheDeadZone` |
| CameraTest | `stopsAtTheLeftBoundary` |
| CameraTest | `stopsAtTheRightBoundary` |
| CameraTest | `staysStillInsideTheDeadZone` |
| CameraTest | `aLevelNarrowerThanTheViewDoesNotScroll` |
| LevelAssetsTest | `everyLevelFileIsPresentWithTheExpectedSize` |
| LevelAssetsTest | `aWrongSizedFileIsReportedAndNotUsed` |
| LevelAssetsTest | `neighbouringRoadSegmentsJoinWithoutGapsOrSteps` |
| LevelAssetsTest | `propsStandInsideTheLevel` |
| LevelAssetsTest | `aMissingFileIsReportedByItsExactName` |
| LevelAssetsTest | `roadSegmentsFillTheLevelExactly` |
| LevelAssetsTest | `aDamagedFileIsReported` |
| ParallaxTest | `layersMoveInProportionToTheCamera` |
| ParallaxTest | `theScreenStaysCoveredAcrossTheWholeLevel(double)[1]` |
| ParallaxTest | `theScreenStaysCoveredAcrossTheWholeLevel(double)[2]` |
| ParallaxTest | `theScreenStaysCoveredAcrossTheWholeLevel(double)[3]` |
| ParallaxTest | `theScreenStaysCoveredAcrossTheWholeLevel(double)[4]` |
| ParallaxTest | `level01UsesTheApprovedSpeeds` |
| PlayerAnimationControllerTest | `runCycleMatchesActualSpeedDuringAccelerationAndDeceleration` |
| PlayerConfigurationTest | `eachSurvivorUsesItsOwnArtwork` |
| PlayerConfigurationTest | `bothSurvivorsShareGameplayValues` |

## Files (against phase-1)

A = added, M = modified. Nothing was deleted or renamed. This report is also new.

```
A	docs/phase-2/PHASE_2_COMPLETION_REPORT.md
A	docs/phase-2/female_end.png
A	docs/phase-2/female_middle.png
A	docs/phase-2/female_start.png
A	docs/phase-2/male_end.png
A	docs/phase-2/male_middle.png
A	docs/phase-2/male_start.png
A	docs/phase-2/missing_file_screen.png
M	src/main/java/com/ashendawn/Game.java
M	src/main/java/com/ashendawn/GameSession.java
A	src/main/java/com/ashendawn/level/Camera.java
A	src/main/java/com/ashendawn/level/Level01.java
A	src/main/java/com/ashendawn/level/LevelAssets.java
A	src/main/java/com/ashendawn/level/LevelDefinition.java
A	src/main/java/com/ashendawn/level/LevelRenderer.java
A	src/main/java/com/ashendawn/level/Parallax.java
A	src/main/resources/assets/levels/level-01/TEMPORARY_ASSETS.md
A	src/main/resources/assets/levels/level-01/background/bg_sky_dawn.png
A	src/main/resources/assets/levels/level-01/background/bg_skyline_far.png
A	src/main/resources/assets/levels/level-01/effects/fx_floating_ash.png
A	src/main/resources/assets/levels/level-01/effects/fx_ground_fog.png
A	src/main/resources/assets/levels/level-01/effects/fx_small_fire_anim_strip.png
A	src/main/resources/assets/levels/level-01/effects/fx_smoke.png
A	src/main/resources/assets/levels/level-01/foreground/foreground_debris.png
A	src/main/resources/assets/levels/level-01/ground/ground_road_layer_v2.png
A	src/main/resources/assets/levels/level-01/ground/ground_road_var_cracked.png
A	src/main/resources/assets/levels/level-01/ground/ground_road_var_overgrown.png
A	src/main/resources/assets/levels/level-01/ground/ground_road_var_stones.png
A	src/main/resources/assets/levels/level-01/midground/midground_city_v2.png
A	src/main/resources/assets/levels/level-01/objects/obj_abandoned_car.png
A	src/main/resources/assets/levels/level-01/objects/obj_broken_concrete_wall_v2.png
A	src/main/resources/assets/levels/level-01/objects/obj_damaged_car.png
A	src/main/resources/assets/levels/level-01/objects/obj_fire_hydrant_v2.png
A	src/main/resources/assets/levels/level-01/objects/obj_garbage_pile.png
A	src/main/resources/assets/levels/level-01/objects/obj_metal_barrels_v2.png
A	src/main/resources/assets/levels/level-01/objects/obj_road_barricade.png
A	src/main/resources/assets/levels/level-01/objects/obj_road_debris_v2.png
A	src/main/resources/assets/levels/level-01/objects/obj_traffic_cone_v2.png
A	src/main/resources/assets/levels/level-01/objects/obj_trash_bin_v2.png
A	src/main/resources/assets/levels/level-01/objects/obj_wooden_crates_v2.png
A	src/test/java/com/ashendawn/LevelBoundaryTest.java
A	src/test/java/com/ashendawn/level/CameraTest.java
A	src/test/java/com/ashendawn/level/LevelAssetsTest.java
A	src/test/java/com/ashendawn/level/ParallaxTest.java
```
