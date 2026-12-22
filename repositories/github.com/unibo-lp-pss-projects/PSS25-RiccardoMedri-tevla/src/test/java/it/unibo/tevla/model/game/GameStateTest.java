package it.unibo.tevla.model.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unibo.tevla.model.dice.Roll;
import it.unibo.tevla.model.player.CheckerLocation;
import it.unibo.tevla.model.player.Player;
import it.unibo.tevla.model.player.PlayerColor;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

class GameStateTest {

    @Test
    void gameStateShouldExposeProvidedMatchData() {
        final Player whitePlayer = Player.withAllCheckersOutside(PlayerColor.WHITE);
        final Player blackPlayer = Player.withAllCheckersOutside(PlayerColor.BLACK);
        final Roll currentRoll = new Roll(3, 5);
        final GameState gameState = new GameState(
            whitePlayer,
            blackPlayer,
            PlayerColor.WHITE,
            GamePhase.PLAYING_REGULAR_MOVES,
            currentRoll,
            2,
            null
        );

        assertSame(whitePlayer, gameState.getWhitePlayer());
        assertSame(blackPlayer, gameState.getBlackPlayer());
        assertSame(whitePlayer, gameState.getPlayer(PlayerColor.WHITE));
        assertSame(blackPlayer, gameState.getPlayer(PlayerColor.BLACK));
        assertEquals(PlayerColor.WHITE, gameState.getCurrentPlayer());
        assertEquals(GamePhase.PLAYING_REGULAR_MOVES, gameState.getPhase());
        assertSame(currentRoll, gameState.getCurrentRoll());
        assertEquals(2, gameState.getMovesRemaining());
        assertNull(gameState.getWinner());
    }

    @Test
    void gameStateShouldAllowMissingRollWhileWaitingForRoll() {
        final Player whitePlayer = Player.withAllCheckersOutside(PlayerColor.WHITE);
        final Player blackPlayer = Player.withAllCheckersOutside(PlayerColor.BLACK);
        final GameState gameState = new GameState(
            whitePlayer,
            blackPlayer,
            PlayerColor.BLACK,
            GamePhase.WAITING_FOR_ROLL,
            null,
            0,
            null
        );

        assertNull(gameState.getCurrentRoll());
    }

    @Test
    void waitingForRollShouldRejectTurnData() {
        final Player whitePlayer = Player.withAllCheckersOutside(PlayerColor.WHITE);
        final Player blackPlayer = Player.withAllCheckersOutside(PlayerColor.BLACK);

        assertThrows(
            IllegalArgumentException.class,
            () -> new GameState(
                whitePlayer,
                blackPlayer,
                PlayerColor.WHITE,
                GamePhase.WAITING_FOR_ROLL,
                new Roll(3, 5),
                0,
                null
            )
        );
        assertThrows(
            IllegalArgumentException.class,
            () -> new GameState(
                whitePlayer,
                blackPlayer,
                PlayerColor.WHITE,
                GamePhase.WAITING_FOR_ROLL,
                null,
                1,
                null
            )
        );
    }

    @Test
    void gameStateShouldRejectNegativeRemainingMoves() {
        final Player whitePlayer = Player.withAllCheckersOutside(PlayerColor.WHITE);
        final Player blackPlayer = Player.withAllCheckersOutside(PlayerColor.BLACK);

        final IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new GameState(
                whitePlayer,
                blackPlayer,
                PlayerColor.WHITE,
                GamePhase.WAITING_FOR_ROLL,
                null,
                -1,
                null
            )
        );

        assertEquals("Le mosse rimanenti non possono essere negative: -1", exception.getMessage());
    }

    @Test
    void gameStateShouldRejectTooManyRemainingMoves() {
        final Player whitePlayer = Player.withAllCheckersOutside(PlayerColor.WHITE);
        final Player blackPlayer = Player.withAllCheckersOutside(PlayerColor.BLACK);

        final IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new GameState(
                whitePlayer,
                blackPlayer,
                PlayerColor.WHITE,
                GamePhase.PLAYING_REGULAR_MOVES,
                new Roll(6, 6),
                5,
                null
            )
        );

        assertEquals("Le mosse rimanenti non possono essere maggiori di 4: 5", exception.getMessage());
    }

    @Test
    void movingPhasesShouldRequireRollAndRemainingMoves() {
        final Player whitePlayer = Player.withAllCheckersOutside(PlayerColor.WHITE);
        final Player blackPlayer = Player.withAllCheckersOutside(PlayerColor.BLACK);

        assertThrows(
            IllegalArgumentException.class,
            () -> new GameState(
                whitePlayer,
                blackPlayer,
                PlayerColor.WHITE,
                GamePhase.PLAYING_REGULAR_MOVES,
                null,
                2,
                null
            )
        );
        assertThrows(
            IllegalArgumentException.class,
            () -> new GameState(
                whitePlayer,
                blackPlayer,
                PlayerColor.WHITE,
                GamePhase.PLAYING_BACKWARD_DOUBLE,
                new Roll(1, 2),
                0,
                null
            )
        );
    }

    @Test
    void choiceAndTerminalPhasesShouldNotExposeRemainingMoves() {
        final Player whitePlayer = Player.withAllCheckersOutside(PlayerColor.WHITE);
        final Player blackPlayer = Player.withAllCheckersOutside(PlayerColor.BLACK);

        assertThrows(
            IllegalArgumentException.class,
            () -> new GameState(
                whitePlayer,
                blackPlayer,
                PlayerColor.WHITE,
                GamePhase.CHOOSING_BACKWARD_DOUBLE,
                new Roll(1, 2),
                1,
                null
            )
        );
        assertThrows(
            IllegalArgumentException.class,
            () -> new GameState(
                whitePlayer,
                blackPlayer,
                PlayerColor.WHITE,
                GamePhase.GAME_OVER,
                new Roll(3, 5),
                0,
                PlayerColor.WHITE
            )
        );
    }

    @Test
    void gameStateShouldRejectPlayerWithUnexpectedColor() {
        final Player wrongWhitePlayer = Player.withAllCheckersOutside(PlayerColor.BLACK);
        final Player blackPlayer = Player.withAllCheckersOutside(PlayerColor.BLACK);

        final IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new GameState(
                wrongWhitePlayer,
                blackPlayer,
                PlayerColor.WHITE,
                GamePhase.WAITING_FOR_ROLL,
                null,
                0,
                null
            )
        );

        assertEquals("Il giocatore deve avere il colore WHITE.", exception.getMessage());
    }

    @Test
    void gameStateShouldRejectGameOverWithoutWinner() {
        final Player whitePlayer = Player.withAllCheckersOutside(PlayerColor.WHITE);
        final Player blackPlayer = Player.withAllCheckersOutside(PlayerColor.BLACK);

        final IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new GameState(
                whitePlayer,
                blackPlayer,
                PlayerColor.WHITE,
                GamePhase.GAME_OVER,
                null,
                0,
                null
            )
        );

        assertEquals("Il vincitore deve essere specificato quando la partita e' terminata.", exception.getMessage());
    }

    @Test
    void gameStateShouldRejectWinnerWhenGameIsNotOver() {
        final Player whitePlayer = Player.withAllCheckersOutside(PlayerColor.WHITE);
        final Player blackPlayer = Player.withAllCheckersOutside(PlayerColor.BLACK);

        final IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new GameState(
                whitePlayer,
                blackPlayer,
                PlayerColor.WHITE,
                GamePhase.TURN_FINISHED,
                null,
                0,
                PlayerColor.WHITE
            )
        );

        assertEquals("Il vincitore non puo' essere presente se la partita non e' terminata.", exception.getMessage());
    }

    @Test
    void gameStateShouldReportFinishedGame() {
        final Player whitePlayer = Player.withAllCheckersOutside(PlayerColor.WHITE);
        final Player blackPlayer = Player.withAllCheckersOutside(PlayerColor.BLACK);
        final GameState gameState = new GameState(
            whitePlayer,
            blackPlayer,
            PlayerColor.WHITE,
            GamePhase.GAME_OVER,
            null,
            0,
            PlayerColor.WHITE
        );

        assertTrue(gameState.isGameOver());
        assertEquals(PlayerColor.WHITE, gameState.getWinner());
    }

    @Test
    void gameStateWithPlayersShouldReturnNewSnapshotPreservingTurnData() {
        final Player whitePlayer = Player.withAllCheckersOutside(PlayerColor.WHITE);
        final Player blackPlayer = Player.withAllCheckersOutside(PlayerColor.BLACK);
        final Player updatedWhitePlayer = playerWithAllCheckersAt(PlayerColor.WHITE, CheckerLocation.onPoint(1));
        final Roll roll = new Roll(3, 5);
        final GameState gameState = new GameState(
            whitePlayer,
            blackPlayer,
            PlayerColor.WHITE,
            GamePhase.PLAYING_REGULAR_MOVES,
            roll,
            2,
            null
        );

        final GameState updatedState = gameState.withPlayers(updatedWhitePlayer, blackPlayer);

        assertNotSame(gameState, updatedState);
        assertSame(whitePlayer, gameState.getWhitePlayer());
        assertSame(updatedWhitePlayer, updatedState.getWhitePlayer());
        assertSame(blackPlayer, updatedState.getBlackPlayer());
        assertEquals(PlayerColor.WHITE, updatedState.getCurrentPlayer());
        assertEquals(GamePhase.PLAYING_REGULAR_MOVES, updatedState.getPhase());
        assertSame(roll, updatedState.getCurrentRoll());
        assertEquals(2, updatedState.getMovesRemaining());
        assertNull(updatedState.getWinner());
    }

    @Test
    void gameStateWithPlayersShouldRejectUnexpectedPlayerColor() {
        final Player whitePlayer = Player.withAllCheckersOutside(PlayerColor.WHITE);
        final Player blackPlayer = Player.withAllCheckersOutside(PlayerColor.BLACK);
        final Player wrongWhitePlayer = Player.withAllCheckersOutside(PlayerColor.BLACK);
        final GameState gameState = new GameState(
            whitePlayer,
            blackPlayer,
            PlayerColor.WHITE,
            GamePhase.WAITING_FOR_ROLL,
            null,
            0,
            null
        );

        final IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> gameState.withPlayers(wrongWhitePlayer, blackPlayer)
        );

        assertEquals("Il giocatore deve avere il colore WHITE.", exception.getMessage());
    }

    @Test
    void gameStateWithTurnProgressShouldPreservePlayersAndCurrentPlayer() {
        final Player whitePlayer = Player.withAllCheckersOutside(PlayerColor.WHITE);
        final Player blackPlayer = Player.withAllCheckersOutside(PlayerColor.BLACK);
        final Roll roll = new Roll(4, 6);
        final GameState gameState = new GameState(
            whitePlayer,
            blackPlayer,
            PlayerColor.BLACK,
            GamePhase.WAITING_FOR_ROLL,
            null,
            0,
            null
        );

        final GameState updatedState = gameState.withTurnProgress(GamePhase.PLAYING_REGULAR_MOVES, roll, 2);

        assertNotSame(gameState, updatedState);
        assertSame(whitePlayer, updatedState.getWhitePlayer());
        assertSame(blackPlayer, updatedState.getBlackPlayer());
        assertEquals(PlayerColor.BLACK, updatedState.getCurrentPlayer());
        assertEquals(GamePhase.PLAYING_REGULAR_MOVES, updatedState.getPhase());
        assertSame(roll, updatedState.getCurrentRoll());
        assertEquals(2, updatedState.getMovesRemaining());
        assertNull(updatedState.getWinner());
    }

    @Test
    void gameStateWithTurnProgressShouldRejectGameOverPhase() {
        final GameState gameState = new GameState(
            Player.withAllCheckersOutside(PlayerColor.WHITE),
            Player.withAllCheckersOutside(PlayerColor.BLACK),
            PlayerColor.WHITE,
            GamePhase.TURN_FINISHED,
            null,
            0,
            null
        );

        final IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> gameState.withTurnProgress(GamePhase.GAME_OVER, null, 0)
        );

        assertEquals("La progressione del turno non puo' impostare la fase GAME_OVER.", exception.getMessage());
    }

    @Test
    void gameStateWithWaitingForRollShouldSetNextPlayerAndClearTurnData() {
        final Roll roll = new Roll(3, 5);
        final GameState gameState = new GameState(
            Player.withAllCheckersOutside(PlayerColor.WHITE),
            Player.withAllCheckersOutside(PlayerColor.BLACK),
            PlayerColor.WHITE,
            GamePhase.TURN_FINISHED,
            roll,
            0,
            null
        );

        final GameState updatedState = gameState.withWaitingForRoll(PlayerColor.BLACK);

        assertEquals(PlayerColor.BLACK, updatedState.getCurrentPlayer());
        assertEquals(GamePhase.WAITING_FOR_ROLL, updatedState.getPhase());
        assertNull(updatedState.getCurrentRoll());
        assertEquals(0, updatedState.getMovesRemaining());
        assertNull(updatedState.getWinner());
    }

    @Test
    void gameStateWithCurrentPlayerWinnerShouldSetTerminalStateAtomically() {
        final GameState gameState = new GameState(
            Player.withAllCheckersOutside(PlayerColor.WHITE),
            Player.withAllCheckersOutside(PlayerColor.BLACK),
            PlayerColor.WHITE,
            GamePhase.TURN_FINISHED,
            null,
            0,
            null
        );

        final GameState updatedState = gameState.withCurrentPlayerWinner();

        assertTrue(updatedState.isGameOver());
        assertEquals(PlayerColor.WHITE, updatedState.getCurrentPlayer());
        assertEquals(PlayerColor.WHITE, updatedState.getWinner());
        assertNull(updatedState.getCurrentRoll());
        assertEquals(0, updatedState.getMovesRemaining());
    }

    private static Player playerWithAllCheckersAt(final PlayerColor color, final CheckerLocation location) {
        final List<CheckerLocation> locations = new ArrayList<>();
        for (int count = 0; count < Player.CHECKER_COUNT; count++) {
            locations.add(location);
        }
        return new Player(color, locations);
    }
}
