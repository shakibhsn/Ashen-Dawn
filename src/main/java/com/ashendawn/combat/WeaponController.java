package com.ashendawn.combat;

/** Fire, cooldown, reload and switching rules. It has no drawing or keyboard code. */
public final class WeaponController {
    static final double SWITCH_SECONDS = 0.2;
    private static final double EPSILON = 1e-9;

    private final WeaponInventory inventory;
    private double cooldown;
    private double reloadLeft;
    private boolean firedWhileHeld;

    public WeaponController(WeaponInventory inventory) {
        this.inventory = inventory;
    }

    public WeaponInventory inventory() {
        return inventory;
    }

    public boolean isReloading() {
        return reloadLeft > 0;
    }

    /** How far the current reload has got, from 0 to 1. Zero when not reloading. */
    public double reloadProgress() {
        return isReloading() ? 1 - reloadLeft / inventory.equipped().definition().reloadSeconds() : 0;
    }

    /**
     * A weapon lying in the world was touched. A new weapon is unlocked and put in the survivor's hands;
     * one already owned only gains ammunition.
     *
     * @return false if it gave nothing, so it should stay where it is
     */
    public boolean collect(WeaponType type) {
        boolean unlocks = !inventory.owns(type);
        if (!inventory.give(type)) {
            return false;
        }
        if (unlocks && inventory.equip(type)) {
            reloadLeft = 0;          // a reload belongs to the weapon that was put away
            firedWhileHeld = false;
            cooldown = Math.max(cooldown, SWITCH_SECONDS);
        }
        return true;
    }

    /**
     * Advances one frame. {@code canAct} is false while the survivor cannot use a weapon
     * (hurt, dead, airborne, crouched or moving), which also cancels a reload.
     *
     * @return true when a shot leaves the weapon on this frame
     */
    public boolean update(double seconds, WeaponIntent intent, boolean canAct) {
        cooldown -= seconds;
        if (!canAct) {
            reloadLeft = 0;
            return idle();
        }
        if (intent.switchWeapon() && inventory.switchNext()) {
            reloadLeft = 0;
            cooldown = Math.max(cooldown, SWITCH_SECONDS);
            return idle();
        }
        WeaponState weapon = inventory.equipped();
        if (reloadLeft > 0) {
            reloadLeft -= seconds;
            if (reloadLeft <= EPSILON) {
                reloadLeft = 0;
                weapon.finishReload();
            }
            return idle();
        }
        boolean wants = intent.firePressed() || (intent.fireHeld() && weapon.definition().automatic());
        if (intent.reload() || (intent.firePressed() && weapon.magazine() == 0)) {
            if (weapon.canReload()) {
                reloadLeft = weapon.definition().reloadSeconds();
            }
            return idle();
        }
        if (!wants || weapon.magazine() == 0) {
            return idle();
        }
        if (cooldown > EPSILON) {
            return false;
        }
        // Held automatic fire keeps the leftover time, so the fire rate does not depend on the frame rate.
        double carried = firedWhileHeld ? Math.max(cooldown, -seconds) : 0;
        cooldown = weapon.definition().fireInterval() + carried;
        firedWhileHeld = true;
        weapon.spendRound();
        return true;
    }

    private boolean idle() {
        cooldown = Math.max(cooldown, 0);
        firedWhileHeld = false;
        return false;
    }
}
