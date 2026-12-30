package com.ashendawn;

import com.ashendawn.player.PlayerCharacter;

import java.util.Optional;

/** The player's choice on the selection screen. At most one character is selected. */
public final class CharacterSelection {
    private PlayerCharacter selected;

    public void select(PlayerCharacter character) {
        selected = character;
    }

    public void clear() {
        selected = null;
    }

    public Optional<PlayerCharacter> selected() {
        return Optional.ofNullable(selected);
    }

    public boolean canStart() {
        return selected != null;
    }
}
