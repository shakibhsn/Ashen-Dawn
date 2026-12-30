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

        // Optional crouch animation (present in Female pack)
        String crouchPath = base + "player_crouch_atlas.json";
        if (AssetManager.resourceExists(crouchPath)) {
            animations.put(PlayerState.CROUCH, SpriteAtlasLoader.load(crouchPath));
        }

        if (!animations.containsKey(currentState)) {
            currentState = PlayerState.IDLE;
        }
        animations.get(currentState).reset();
    }

    public void update(double deltaSeconds, PlayerMovement movement, PlayerConfiguration config) {
        PlayerState nextState;
        if (!movement.isOnGround()) {
            nextState = PlayerState.JUMP;
        } else if (movement.isMoving()) {
            nextState = PlayerState.RUN;
        } else {
            nextState = PlayerState.IDLE;
        }

        if (nextState != currentState) {
            currentState = nextState;
            animations.get(currentState).reset();
        }

        double speedMultiplier = currentState == PlayerState.RUN
                ? runSpeedMultiplier(movement.getVelocityX(), config.getMaxMoveSpeed())
                : 1.0;
        animations.get(currentState).update(deltaSeconds, speedMultiplier);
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
