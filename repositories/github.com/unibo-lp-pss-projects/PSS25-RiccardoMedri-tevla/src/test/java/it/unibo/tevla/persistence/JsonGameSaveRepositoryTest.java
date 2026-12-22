package it.unibo.tevla.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unibo.tevla.model.dice.Roll;
import it.unibo.tevla.model.game.GameMode;
import it.unibo.tevla.model.game.GamePhase;
import it.unibo.tevla.model.game.GameSession;
import it.unibo.tevla.model.move.Move;
import it.unibo.tevla.model.move.MoveDirection;
import it.unibo.tevla.model.player.CheckerLocation;
import it.unibo.tevla.model.player.PlayerColor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

class JsonGameSaveRepositoryTest {

    @TempDir
    private Path tempDir;

    @Test
    void stableSessionShouldRoundTrip() {
        final JsonGameSaveRepository repository = repository();
        final GameSession session = GameSession.newGame(GameMode.STANDARD, PlayerColor.WHITE);

        assertFalse(repository.savedGameExists());
        assertTrue(repository.save(session));
        assertTrue(repository.savedGameExists());
        final Optional<GameSession> loaded = repository.load();

        assertTrue(loaded.isPresent());
        assertEquals(GameMode.STANDARD, loaded.get().getMode());
        assertEquals(PlayerColor.WHITE, loaded.get().getCurrentState().getCurrentPlayer());
        assertEquals(GamePhase.WAITING_FOR_ROLL, loaded.get().getCurrentState().getPhase());
    }

    @Test
    void activeTurnShouldRoundTripWithUndoAvailable() {
        final JsonGameSaveRepository repository = repository();
        final GameSession session = GameSession.newGame(GameMode.STANDARD, PlayerColor.WHITE);
        session.startTurn(new Roll(3, 5));
        assertTrue(session.tryMove(new Move(
            PlayerColor.WHITE,
            CheckerLocation.onPoint(1),
            CheckerLocation.onPoint(4),
            3,
            MoveDirection.FORWARD
        )));

        assertTrue(repository.save(session));
        final GameSession loaded = repository.load().orElseThrow();

        assertEquals(GamePhase.PLAYING_REGULAR_MOVES, loaded.getCurrentState().getPhase());
        assertEquals(1, loaded.getCurrentState().getMovesRemaining());
        assertTrue(loaded.canUndo());
        assertTrue(loaded.undoLastAction());
        assertEquals(2, loaded.getCurrentState().getMovesRemaining());
    }

    @Test
    void finishedTurnBeforeConfirmationShouldRoundTrip() {
        final JsonGameSaveRepository repository = repository();
        final GameSession session = GameSession.newGame(GameMode.STANDARD, PlayerColor.WHITE);
        session.startTurn(new Roll(3, 5));
        assertTrue(session.tryMove(new Move(
            PlayerColor.WHITE,
            CheckerLocation.onPoint(1),
            CheckerLocation.onPoint(4),
            3,
            MoveDirection.FORWARD
        )));
        assertTrue(session.tryMove(new Move(
            PlayerColor.WHITE,
            CheckerLocation.onPoint(12),
            CheckerLocation.onPoint(17),
            5,
            MoveDirection.FORWARD
        )));

        assertTrue(repository.save(session));
        final GameSession loaded = repository.load().orElseThrow();

        assertEquals(GamePhase.TURN_FINISHED, loaded.getCurrentState().getPhase());
        assertTrue(loaded.canConfirmTurn());
        assertTrue(loaded.canUndo());
    }

    @Test
    void tevlaBackwardDoublePhaseShouldRoundTrip() {
        final JsonGameSaveRepository repository = repository();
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

        assertTrue(repository.save(session));
        final GameSession loaded = repository.load().orElseThrow();

        assertEquals(GamePhase.PLAYING_BACKWARD_DOUBLE, loaded.getCurrentState().getPhase());
        assertEquals(4, loaded.getCurrentState().getMovesRemaining());
    }

    @Test
    void corruptedFileShouldNotLoad() throws IOException {
        final JsonGameSaveRepository repository = repository();
        Files.writeString(tempDir.resolve("savegame.json"), "{non-json");

        assertTrue(repository.load().isEmpty());
    }

    private JsonGameSaveRepository repository() {
        return new JsonGameSaveRepository(tempDir.resolve("savegame.json"));
    }
}
