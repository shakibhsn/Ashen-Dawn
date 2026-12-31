package com.ashendawn.player;

import com.ashendawn.combat.MuzzleFlashRenderer;
import com.ashendawn.combat.Shot;
import com.ashendawn.combat.WeaponArmRenderer;
import com.ashendawn.combat.WeaponController;
import com.ashendawn.combat.WeaponIntent;
import com.ashendawn.combat.WeaponInventory;
import com.ashendawn.combat.WeaponRig;
import com.ashendawn.combat.WeaponType;
import javafx.scene.canvas.GraphicsContext;

import java.util.Optional;

/** One survivor: movement, health and state, with animations that follow the state. */
public class Player {
    private static final double BLINK_SECONDS = 0.1;
    /** The aim is held this long after a shot, so it does not flicker between presses. */
    private static final double AIM_HOLD_SECONDS = 0.35;
    private static final double FLASH_SECONDS = 0.05;
    private static final double LONG_AGO = 1000;

    private final PlayerConfiguration configuration;
    private final PlayerMovement movement;
    private final PlayerAnimationController animationController;
    private final PlayerHealth health;
    private PlayerState state = PlayerState.IDLE;
    private double hurtRemaining;
    private final WeaponController weapons;
    private final WeaponRig rig;
    private double sinceShot = LONG_AGO;

    public Player(PlayerCharacter character, double startX, double startY) {
        this(PlayerConfiguration.forCharacter(character), startX, startY);
    }

    Player(PlayerConfiguration configuration, double startX, double startY) {
        this.configuration = configuration;
        this.movement = new PlayerMovement(startX, startY);
        this.animationController = new PlayerAnimationController(configuration);
        this.health = new PlayerHealth(configuration.rules().maxHealth(),
                configuration.rules().invulnerabilitySeconds());
        this.weapons = new WeaponController(new WeaponInventory(configuration.getCharacter()));
        this.rig = new WeaponRig(configuration);
    }

    public void update(double deltaSeconds, PlayerIntent intent, double groundY, double minX, double maxX) {
        update(deltaSeconds, intent, WeaponIntent.NONE, groundY, minX, maxX);
    }

    /**
     * Advances movement, the weapon and the animation. Weapons work only while standing still.
     *
     * @return the shot fired on this frame, if any
     */
    public Optional<Shot> update(double deltaSeconds, PlayerIntent intent, WeaponIntent weaponIntent,
                                 double groundY, double minX, double maxX) {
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

        boolean canShoot = state == PlayerState.IDLE && move == 0;
        boolean fired = weapons.update(deltaSeconds, weaponIntent, canShoot);
        sinceShot = !canShoot ? LONG_AGO : fired ? 0 : sinceShot + deltaSeconds;
        boolean aiming = fired || sinceShot < AIM_HOLD_SECONDS || weapons.isReloading()
                || weaponIntent.firePressed() || weaponIntent.fireHeld();
        if (canShoot && aiming) {
            state = PlayerState.SHOOT;
        }
        animationController.update(deltaSeconds, state, movement.getVelocityX(), configuration);
        animationController.showShot(sinceShot);

        if (!fired) {
            return Optional.empty();
        }
        return rig.muzzle(equipped(), 0, movement.getX(), movement.getY(), movement.isFacingRight())
                .map(muzzle -> new Shot(weapons.inventory().equipped().definition(), muzzle,
                        movement.getX(), movement.isFacingRight()));
    }

    public WeaponController weapons() {
        return weapons;
    }

    private WeaponType equipped() {
        return weapons.inventory().equipped().definition().type();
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
            if (getShownAnimation() == PlayerState.SHOOT) {
                renderWeapon(gc);
            }
        }
    }

    private void renderWeapon(GraphicsContext gc) {
        int frame = getCurrentFrameIndex();
        double x = movement.getX();
        double y = movement.getY();
        boolean right = movement.isFacingRight();
        // the female rifle is part of her body art, so she has no arm to draw
        rig.arm(equipped()).ifPresent(arm ->
                WeaponArmRenderer.draw(gc, arm, rig.place(equipped(), frame, x, y, right).orElseThrow()));
        if (sinceShot < FLASH_SECONDS) {
            rig.muzzle(equipped(), frame, x, y, right)
                    .ifPresent(muzzle -> MuzzleFlashRenderer.draw(gc, muzzle, right));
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
        weapons.update(deltaSeconds, WeaponIntent.NONE, false);
        sinceShot = LONG_AGO;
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
