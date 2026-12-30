package com.ashendawn.player;

import javafx.scene.canvas.GraphicsContext;

/** One survivor: movement, health and state, with animations that follow the state. */
public class Player {
    private static final double BLINK_SECONDS = 0.1;

    private final PlayerConfiguration configuration;
    private final PlayerMovement movement;
    private final PlayerAnimationController animationController;
    private final PlayerHealth health;
    private PlayerState state = PlayerState.IDLE;
    private double hurtRemaining;

    public Player(PlayerCharacter character, double startX, double startY) {
        this(PlayerConfiguration.forCharacter(character), startX, startY);
    }

    Player(PlayerConfiguration configuration, double startX, double startY) {
        this.configuration = configuration;
        this.movement = new PlayerMovement(startX, startY);
        this.animationController = new PlayerAnimationController(configuration);
        this.health = new PlayerHealth(configuration.rules().maxHealth(),
                configuration.rules().invulnerabilitySeconds());
    }

    public void update(double deltaSeconds, PlayerIntent intent, double groundY, double minX, double maxX) {
        health.update(deltaSeconds);
        boolean dead = health.isDead();
        boolean locked = dead || hurtRemaining > 0;
        boolean crouching = !locked && intent.crouch() && canCrouch() && movement.isOnGround();
        int move = locked || crouching ? 0 : intent.move();
        boolean jump = !locked && !crouching && intent.jump();

        if (crouching) {
            movement.stop();
        }
        movement.update(deltaSeconds, move, jump, configuration, groundY, minX, maxX);
        if (dead && movement.isOnGround()) {
            double clearance = configuration.rules().deathClearance();
            movement.keepWithin(minX + clearance, maxX - clearance);
        }
        // the reaction is counted on the ground, so a hit in mid-air is still seen after landing
        if (hurtRemaining > 0 && movement.isOnGround()) {
            hurtRemaining -= deltaSeconds;
            if (hurtRemaining < 1e-9) {
                hurtRemaining = 0;
            }
        }
        state = PlayerStateMachine.resolve(dead, hurtRemaining > 0, movement.isOnGround(),
                crouching, movement.isMoving());
        animationController.update(deltaSeconds, state, movement.getVelocityX(), configuration);
    }

    /** Applies damage from something at {@code sourceX}. Returns false if it had no effect. */
    public boolean takeDamage(int amount, double sourceX) {
        if (!health.damage(amount)) {
            return false;
        }
        hurtRemaining = health.isDead() ? 0 : configuration.rules().hurtSeconds();
        double away = movement.getX() >= sourceX ? 1 : -1;
        movement.knockBack(away * configuration.rules().knockbackSpeed());
        state = PlayerStateMachine.resolve(health.isDead(), hurtRemaining > 0, movement.isOnGround(), false, false);
        return true;
    }

    public boolean canCrouch() {
        return configuration.rules().crouchEnabled() && animationController.hasAnimation(PlayerState.CROUCH);
    }

    public Hitbox hitbox() {
        PlayerRules rules = configuration.rules();
        double height = state == PlayerState.CROUCH ? rules.crouchHeight() : rules.standingHeight();
        return new Hitbox(movement.getX() - rules.standingWidth() / 2, movement.getY() - height,
                rules.standingWidth(), height);
    }

    /** True once the death animation has played to its last frame. */
    public boolean isDeathAnimationFinished() {
        return health.isDead() && animationController.isDeathFinished();
    }

    /** False on the "off" half of the blink, which starts once the hurt reaction has been seen. */
    public boolean isVisible() {
        return hurtRemaining > 0 || !health.isInvulnerable() || (int) (health.invulnerableRemaining() / BLINK_SECONDS) % 2 == 0;
    }

    public void render(GraphicsContext gc) {
        if (isVisible()) {
            animationController.render(gc, movement, configuration);
        }
    }

    public PlayerHealth health() {
        return health;
    }

    public PlayerConfiguration getConfiguration() {
        return configuration;
    }

    public PlayerState getCurrentState() {
        return state;
    }

    /** The animation on screen, which can lag the state while standing up from a crouch. */
    public PlayerState getShownAnimation() {
        return animationController.getCurrentState();
    }

    public int getCurrentFrameIndex() {
        return animationController.getCurrentFrameIndex();
    }

    public int getCurrentFrameCount() {
        return animationController.getCurrentFrameCount();
    }

    public void updateStationaryRunDiagnostic(double deltaSeconds) {
        animationController.updateStateDirect(PlayerState.RUN, deltaSeconds);
    }

    public boolean isFacingRight() {
        return movement.isFacingRight();
    }

    public double getX() {
        return movement.getX();
    }

    public double getY() {
        return movement.getY();
    }
}
