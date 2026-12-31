package com.ashendawn.player;

import com.ashendawn.animation.SpriteAnimation;
import com.ashendawn.animation.SpriteAtlasLoader;
import com.ashendawn.assets.AssetManager;
import javafx.scene.canvas.GraphicsContext;

import java.util.EnumMap;
import java.util.Map;

/**
 * Manages loading, transitioning, updating, and rendering animations for the active player character.
 */
public class PlayerAnimationController {

    private final Map<PlayerState, SpriteAnimation> animations = new EnumMap<>(PlayerState.class);
    private PlayerState currentState = PlayerState.IDLE;
    private boolean standingUp;

    public PlayerAnimationController(PlayerConfiguration config) {
        loadForConfiguration(config);
    }

    public void loadForConfiguration(PlayerConfiguration config) {
        animations.clear();
        String base = config.getAtlasBasePath();

        // Required animations present in both character packs (prefer updated v2 run strip if present)
        String runV2Path = base + "player_run_v2_atlas.json";
        String runPath = AssetManager.resourceExists(runV2Path) ? runV2Path : base + "player_run_atlas.json";
        animations.put(PlayerState.IDLE, SpriteAtlasLoader.load(base + "player_idle_atlas.json"));
        animations.put(PlayerState.RUN, SpriteAtlasLoader.load(runPath));
        animations.put(PlayerState.JUMP, SpriteAtlasLoader.load(base + "player_jump_atlas.json"));
        animations.put(PlayerState.SHOOT, SpriteAtlasLoader.load(base + "player_shoot_atlas.json"));
        animations.put(PlayerState.HURT, SpriteAtlasLoader.load(base + "player_hurt_atlas.json"));
        animations.put(PlayerState.DEATH, SpriteAtlasLoader.load(base + "player_death_atlas.json"));

        // Crouch art is only loaded when the feature is on, and only from the atlas the rules name.
        String crouchPath = base + config.rules().crouchAtlas();
        if (config.rules().crouchEnabled() && AssetManager.resourceExists(crouchPath)) {
            animations.put(PlayerState.CROUCH, SpriteAtlasLoader.load(crouchPath));
        }

        if (!animations.containsKey(currentState)) {
            currentState = PlayerState.IDLE;
        }
        animations.get(currentState).reset();
    }

    public void update(double deltaSeconds, PlayerState state, double velocityX, PlayerConfiguration config) {
        if (currentState == PlayerState.CROUCH && state == PlayerState.IDLE) {
            standingUp = true;
        } else if (state != PlayerState.IDLE) {
            standingUp = false;
        }
        if (standingUp) {
            if (animations.get(PlayerState.CROUCH).stepBackwards(deltaSeconds)) {
                standingUp = false;
                show(PlayerState.IDLE);
            }
            return;
        }
        if (state != currentState) {
            show(state);
        }

        SpriteAnimation animation = animations.get(currentState);
        double speed = 1.0;
        if (currentState == PlayerState.RUN) {
            speed = runSpeedMultiplier(velocityX, config.getMaxMoveSpeed());
        } else if (currentState == PlayerState.HURT) {
            // each character has a different number of hurt frames; all must fit the same reaction time
            speed = animation.getTotalSeconds() / config.rules().hurtSeconds();
        }
        if (currentState != PlayerState.SHOOT) {   // shooting frames follow the shot, see showShot
            animation.update(deltaSeconds, speed);
        }
    }

    /** Sets the shoot animation to where it should be this long after the last shot. */
    void showShot(double secondsSinceShot) {
        if (currentState == PlayerState.SHOOT) {
            animations.get(PlayerState.SHOOT).seek(secondsSinceShot);
        }
    }

    private void show(PlayerState state) {
        currentState = state;
        animations.get(state).reset();
    }

    public boolean isDeathFinished() {
        return currentState == PlayerState.DEATH && animations.get(PlayerState.DEATH).isFinished();
    }

    /** Scales the authored run cycle with actual travel speed to avoid foot motion at low speed. */
    static double runSpeedMultiplier(double velocityX, double maxMoveSpeed) {
        return Math.min(Math.abs(velocityX) / maxMoveSpeed, 1.0);
    }

    public void render(GraphicsContext gc, PlayerMovement movement, PlayerConfiguration config) {
        animations.get(currentState).draw(
                gc,
                movement.getX(),
                movement.getY(),
                config.getSpriteScale(),
                movement.isFacingRight()
        );
    }

    public PlayerState getCurrentState() {
        return currentState;
    }

    public int getCurrentFrameIndex() {
        return animations.get(currentState).getCurrentFrameIndex();
    }

    public int getCurrentFrameCount() {
        return animations.get(currentState).getFrameCount();
    }

    public void updateStateDirect(PlayerState state, double deltaSeconds) {
        if (state != currentState && animations.containsKey(state)) {
            currentState = state;
            animations.get(currentState).reset();
        }
        animations.get(currentState).update(deltaSeconds, 1.0);
    }

    public boolean hasAnimation(PlayerState state) {
        return animations.containsKey(state);
    }
}
