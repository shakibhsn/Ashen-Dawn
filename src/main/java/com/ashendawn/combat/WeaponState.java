package com.ashendawn.combat;

/** Ammunition of one owned weapon. Rounds only move from reserve to magazine, or leave when fired. */
public final class WeaponState {
    private final WeaponDefinition definition;
    private int magazine;
    private int reserve;

    WeaponState(WeaponDefinition definition) {
        this.definition = definition;
        this.magazine = definition.magazineSize();
        this.reserve = definition.maxReserve() / 2;
    }

    public WeaponDefinition definition() {
        return definition;
    }

    public int magazine() {
        return magazine;
    }

    public int reserve() {
        return reserve;
    }

    boolean canReload() {
        return magazine < definition.magazineSize() && reserve > 0;
    }

    void spendRound() {
        if (magazine > 0) {
            magazine--;
        }
    }

    void finishReload() {
        int moved = Math.min(definition.magazineSize() - magazine, reserve);
        magazine += moved;
        reserve -= moved;
    }

    /** Returns how many rounds were taken, so a pickup can stay in the world when the reserve is full. */
    int addReserve(int rounds) {
        int taken = Math.max(0, Math.min(rounds, definition.maxReserve() - reserve));
        reserve += taken;
        return taken;
    }
}
