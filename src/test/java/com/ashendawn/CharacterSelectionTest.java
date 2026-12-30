package com.ashendawn;

import com.ashendawn.player.PlayerCharacter;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CharacterSelectionTest {
    @Test
    void nothingIsSelectedAtFirstSoTheGameCannotStart() {
        CharacterSelection selection = new CharacterSelection();
        assertEquals(Optional.empty(), selection.selected());
        assertFalse(selection.canStart());
    }

    @Test
    void choosingAgainReplacesTheChoice() {
        CharacterSelection selection = new CharacterSelection();
        selection.select(PlayerCharacter.MALE);
        selection.select(PlayerCharacter.FEMALE);
        assertEquals(Optional.of(PlayerCharacter.FEMALE), selection.selected());
        assertTrue(selection.canStart());
    }
}
