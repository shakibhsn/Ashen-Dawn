package com.ashendawn.combat;

/** What the player wants to do with the weapon this frame. {@code firePressed} is true only on the first frame. */
public record WeaponIntent(boolean firePressed, boolean fireHeld, boolean reload, boolean switchWeapon) {
    public static final WeaponIntent NONE = new WeaponIntent(false, false, false, false);
}
