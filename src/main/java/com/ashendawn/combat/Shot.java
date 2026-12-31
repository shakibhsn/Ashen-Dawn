package com.ashendawn.combat;

/**
 * One trigger pull: the weapon used, the muzzle it left from and the shooter's own x position.
 * Collision is checked from {@code originX}, so an enemy closer than the barrel is long is still hit.
 */
public record Shot(WeaponDefinition weapon, WeaponRig.Point muzzle, double originX, boolean facingRight) { }
