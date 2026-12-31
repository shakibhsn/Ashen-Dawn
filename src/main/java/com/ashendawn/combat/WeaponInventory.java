package com.ashendawn.combat;

import com.ashendawn.player.PlayerCharacter;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/** The weapons one survivor owns. A new game gets a new inventory. */
public final class WeaponInventory {
    private final Set<WeaponType> allowed;
    private final Map<WeaponType, WeaponState> owned = new EnumMap<>(WeaponType.class);
    private WeaponType equipped;

    public WeaponInventory(PlayerCharacter character) {
        // The female survivor has art for the rifle only.
        allowed = character == PlayerCharacter.FEMALE
                ? EnumSet.of(WeaponType.RIFLE)
                : EnumSet.allOf(WeaponType.class);
        equipped = character == PlayerCharacter.FEMALE ? WeaponType.RIFLE : WeaponType.PISTOL;
        give(equipped);
    }

    public WeaponState equipped() {
        return owned.get(equipped);
    }

    public boolean owns(WeaponType type) {
        return owned.containsKey(type);
    }

    public boolean canUse(WeaponType type) {
        return allowed.contains(type);
    }

    /** Adds a weapon from a pickup. A weapon already owned gives one magazine of ammunition instead. */
    public boolean give(WeaponType type) {
        if (!canUse(type)) {
            return false;
        }
        if (owned.containsKey(type)) {
            return addAmmo(type, WeaponDefinition.of(type).magazineSize()) > 0;
        }
        owned.put(type, new WeaponState(WeaponDefinition.of(type)));
        return true;
    }

    public int addAmmo(WeaponType type, int rounds) {
        WeaponState state = owned.get(type);
        return state == null ? 0 : state.addReserve(rounds);
    }

    /** Equips an owned weapon. Returns false if it is not owned or already in hand. */
    boolean equip(WeaponType type) {
        if (type == equipped || !owned.containsKey(type)) {
            return false;
        }
        equipped = type;
        return true;
    }

    /** Equips the next owned weapon. Returns false when there is no other one. */
    boolean switchNext() {
        WeaponType[] all = WeaponType.values();
        for (int step = 1; step < all.length; step++) {
            WeaponType next = all[(equipped.ordinal() + step) % all.length];
            if (owned.containsKey(next)) {
                equipped = next;
                return true;
            }
        }
        return false;
    }
}
