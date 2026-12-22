package it.unibo.tevla.model.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unibo.tevla.model.dice.Roll;
import it.unibo.tevla.model.move.Move;
import it.unibo.tevla.model.move.MoveDirection;
import it.unibo.tevla.model.player.CheckerLocation;
import it.unibo.tevla.model.player.PlayerColor;
import it.unibo.tevla.model.turn.RecordedTurnSnapshot;
import org.junit.jupiter.api.Test;

class GameSessionTest {

    @Test
    void undoShouldReplayTheTurnWithoutTheLastMove() {
        final GameSession session = GameSession.newGame(GameMode.STANDARD, PlayerColor.WHITE);
        session.startTurn(new Roll(3, 5));
        assertTrue(session.tryMove(new Move(
            PlayerColor.WHITE,
            CheckerLocation.onPoint(1),
            CheckerLocation.onPoint(4),
            3,
            MoveDirection.FORWARD
        )));

        assertTrue(session.canUndo());
        assertTrue(session.undoLastAction());

        assertEquals(2, session.getCurrentState().getMovesRemaining());
        assertEquals(2, session.getCurrentState().getWhitePlayer().countCheckersOnPoint(1));
        assertEquals(0, session.getCurrentState().getWhitePlayer().countCheckersOnPoint(4));
    }

    @Test
    void activeTurnSnapshotShouldRestoreMidTurnStateAndUndoHistory() {
        final GameSession session = GameSession.newGame(GameMode.STANDARD, PlayerColor.WHITE);
        session.startTurn(new Roll(3, 5));
        assertTrue(session.tryMove(new Move(
            PlayerColor.WHITE,
            CheckerLocation.onPoint(1),
            CheckerLocation.onPoint(4),
            3,
            MoveDirection.FORWARD
        )));
        final RecordedTurnSnapshot snapshot = session.getActiveTurnSnapshot().orElseThrow();

        final GameSession restored = GameSession.restoreActiveTurn(GameMode.STANDARD, snapshot);

        assertEquals(GamePhase.PLAYING_REGULAR_MOVES, restored.getCurrentState().getPhase());
        assertEquals(1, restored.getCurrentState().getMovesRemaining());
        assertTrue(restored.canUndo());
        assertTrue(restored.undoLastAction());
        assertEquals(2, restored.getCurrentState().getMovesRemaining());
    }

    @Test
    void legalSourcesShouldBeDelegatedFromActiveTurn() {
        final GameSession session = GameSession.newGame(GameMode.STANDARD, PlayerColor.WHITE);
        session.startTurn(new Roll(3, 5));

        assertTrue(session.getLegalSources().contains(CheckerLocation.onPoint(1)));
    }

    @Test
    void undoShouldRemoveBackwardDoubleDeclaration() {
        final GameSession session = GameSession.newGame(GameMode.TEVLA, PlayerColor.WHITE);
        session.startTurn(new Roll(1, 2));
        assertTrue(session.tryMove(new Move(
            PlayerColor.WHITE,
            CheckerLocation.onPoint(1),
            CheckerLocation.onPoint(2),
            1,
            MoveDirection.FORWARD
        )));
        assertTrue(session.tryMove(new Move(
            PlayerColor.WHITE,
            CheckerLocation.onPoint(2),
            CheckerLocation.onPoint(4),
            2,
            MoveDirection.FORWARD
        )));
        session.declareBackwardDouble(2);

        assertEquals(GamePhase.PLAYING_BACKWARD_DOUBLE, session.getCurrentState().getPhase());
        assertTrue(session.undoLastAction());

        assertEquals(GamePhase.CHOOSING_BACKWARD_DOUBLE, session.getCurrentState().getPhase());
        assertEquals(0, session.getCurrentState().getMovesRemaining());
    }
}
