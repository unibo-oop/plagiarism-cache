package it.unibo.tevla.model.turn;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unibo.tevla.model.dice.Roll;
import it.unibo.tevla.model.game.GamePhase;
import it.unibo.tevla.model.player.PlayerColor;
import org.junit.jupiter.api.Test;

import java.util.List;

class TurnTest {

    // --- difensività factory ---

    @Test
    void nullActivePlayerShouldThrow() {
        assertThrows(NullPointerException.class, () -> Turn.ordinary(null, new Roll(3, 5)));
    }

    @Test
    void nullRollShouldThrow() {
        assertThrows(NullPointerException.class, () -> Turn.ordinary(PlayerColor.WHITE, null));
    }

    @Test
    void nullActivePlayerWithBackwardDoubleShouldThrow() {
        assertThrows(NullPointerException.class, () -> Turn.withBackwardDoubleOption(null, new Roll(1, 2)));
    }

    @Test
    void nullRollWithBackwardDoubleShouldThrow() {
        assertThrows(NullPointerException.class, () -> Turn.withBackwardDoubleOption(PlayerColor.WHITE, null));
    }

    // --- costruzione ---

    @Test
    void turnShouldExposeActivePlayerAndRoll() {
        final Roll roll = new Roll(3, 5);
        final Turn turn = Turn.ordinary(PlayerColor.WHITE, roll);

        assertEquals(PlayerColor.WHITE, turn.getActivePlayer());
        assertSame(roll, turn.getRoll());
    }

    @Test
    void turnShouldStartInPlayingRegularMovesPhase() {
        final Turn turn = Turn.ordinary(PlayerColor.BLACK, new Roll(2, 6));

        assertEquals(GamePhase.PLAYING_REGULAR_MOVES, turn.getPhase());
        assertFalse(turn.isComplete());
    }

    // --- valori iniziali ---

    @Test
    void regularRollShouldOfferTwoDieValues() {
        final Turn turn = Turn.ordinary(PlayerColor.WHITE, new Roll(3, 5));

        assertEquals(List.of(3, 5), turn.getAvailableDieValues());
    }

    @Test
    void availableDieValuesShouldBeDefensiveSnapshot() {
        final Turn turn = Turn.ordinary(PlayerColor.WHITE, new Roll(3, 5));
        final List<Integer> availableValues = turn.getAvailableDieValues();

        turn.consumeDieValue(3);

        assertEquals(List.of(3, 5), availableValues);
        assertEquals(List.of(5), turn.getAvailableDieValues());
    }

    @Test
    void doubleRollShouldOfferFourMovesOfSameValue() {
        final Turn turn = Turn.ordinary(PlayerColor.WHITE, new Roll(4, 4));

        assertEquals(List.of(4, 4, 4, 4), turn.getAvailableDieValues());
    }

    // --- consumo progressivo ---

    @Test
    void consumingFirstDieValueShouldLeaveOnlySecond() {
        final Turn turn = Turn.ordinary(PlayerColor.WHITE, new Roll(3, 5));

        turn.consumeDieValue(3);

        assertEquals(List.of(5), turn.getAvailableDieValues());
        assertEquals(GamePhase.PLAYING_REGULAR_MOVES, turn.getPhase());
    }

    @Test
    void consumingAllRegularValuesShouldFinishTurn() {
        final Turn turn = Turn.ordinary(PlayerColor.WHITE, new Roll(3, 5));

        turn.consumeDieValue(3);
        turn.consumeDieValue(5);

        assertEquals(GamePhase.TURN_FINISHED, turn.getPhase());
        assertTrue(turn.isComplete());
    }

    @Test
    void consumingDoubleValueProgressivelyShouldTrackCount() {
        final Turn turn = Turn.ordinary(PlayerColor.WHITE, new Roll(4, 4));

        turn.consumeDieValue(4);
        assertEquals(List.of(4, 4, 4), turn.getAvailableDieValues());

        turn.consumeDieValue(4);
        assertEquals(List.of(4, 4), turn.getAvailableDieValues());

        turn.consumeDieValue(4);
        assertEquals(List.of(4), turn.getAvailableDieValues());
        assertFalse(turn.isComplete());

        turn.consumeDieValue(4);
        assertTrue(turn.getAvailableDieValues().isEmpty());
        assertEquals(GamePhase.TURN_FINISHED, turn.getPhase());
        assertTrue(turn.isComplete());
    }

    // --- rifiuto dado non disponibile ---

    @Test
    void consumingUnavailableDieValueShouldThrow() {
        final Turn turn = Turn.ordinary(PlayerColor.WHITE, new Roll(3, 5));

        assertThrows(IllegalArgumentException.class, () -> turn.consumeDieValue(2));
    }

    @Test
    void consumingAlreadyUsedValueShouldThrowIfNotDouble() {
        final Turn turn = Turn.ordinary(PlayerColor.WHITE, new Roll(3, 5));
        turn.consumeDieValue(3);

        assertThrows(IllegalArgumentException.class, () -> turn.consumeDieValue(3));
    }

    // --- transizioni di fase: doppio all'indietro ---

    @Test
    void consumingAllRegularValuesOnBackwardDoubleRollShouldTransitionToChoosingPhase() {
        final Turn turn = Turn.withBackwardDoubleOption(PlayerColor.WHITE, new Roll(1, 2));

        turn.consumeDieValue(1);
        turn.consumeDieValue(2);

        assertEquals(GamePhase.CHOOSING_BACKWARD_DOUBLE, turn.getPhase());
        assertFalse(turn.isComplete());
    }

    @Test
    void acceptingBackwardDoubleShouldLoadFourMovesAndTransitionToPlayingPhase() {
        final Turn turn = Turn.withBackwardDoubleOption(PlayerColor.WHITE, new Roll(1, 2));
        turn.consumeDieValue(1);
        turn.consumeDieValue(2);

        turn.acceptBackwardDouble(3);

        assertEquals(GamePhase.PLAYING_BACKWARD_DOUBLE, turn.getPhase());
        assertEquals(List.of(3, 3, 3, 3), turn.getAvailableDieValues());
        assertFalse(turn.isComplete());
    }

    @Test
    void skippingBackwardDoubleChoiceShouldFinishTurn() {
        final Turn turn = Turn.withBackwardDoubleOption(PlayerColor.WHITE, new Roll(1, 2));
        turn.consumeDieValue(1);
        turn.consumeDieValue(2);

        turn.skipBackwardDouble();

        assertEquals(GamePhase.TURN_FINISHED, turn.getPhase());
        assertTrue(turn.isComplete());
    }

    @Test
    void consumingAllBackwardDoubleValuesShouldFinishTurn() {
        final Turn turn = Turn.withBackwardDoubleOption(PlayerColor.WHITE, new Roll(1, 2));
        turn.consumeDieValue(1);
        turn.consumeDieValue(2);
        turn.acceptBackwardDouble(3);

        turn.consumeDieValue(3);
        turn.consumeDieValue(3);
        turn.consumeDieValue(3);
        turn.consumeDieValue(3);

        assertEquals(GamePhase.TURN_FINISHED, turn.getPhase());
        assertTrue(turn.isComplete());
    }

    // --- rifiuto consumo in fase errata ---

    @Test
    void consumingDieValueDuringChoosingPhaseShouldThrow() {
        final Turn turn = Turn.withBackwardDoubleOption(PlayerColor.WHITE, new Roll(1, 2));
        turn.consumeDieValue(1);
        turn.consumeDieValue(2);

        assertThrows(IllegalStateException.class, () -> turn.consumeDieValue(1));
    }

    @Test
    void acceptingBackwardDoubleOutsideChoosingPhaseShouldThrow() {
        final Turn turn = Turn.ordinary(PlayerColor.WHITE, new Roll(3, 5));

        assertThrows(IllegalStateException.class, () -> turn.acceptBackwardDouble(4));
    }

    @Test
    void skippingBackwardDoubleOutsideChoosingPhaseShouldThrow() {
        final Turn turn = Turn.ordinary(PlayerColor.WHITE, new Roll(3, 5));

        assertThrows(IllegalStateException.class, () -> turn.skipBackwardDouble());
    }

    // --- turno doppio senza scelta all'indietro ---

    @Test
    void regularDoubleRollWithoutBackwardOptionShouldFinishDirectly() {
        final Turn turn = Turn.ordinary(PlayerColor.WHITE, new Roll(3, 3));
        turn.consumeDieValue(3);
        turn.consumeDieValue(3);
        turn.consumeDieValue(3);
        turn.consumeDieValue(3);

        assertEquals(GamePhase.TURN_FINISHED, turn.getPhase());
    }
}
