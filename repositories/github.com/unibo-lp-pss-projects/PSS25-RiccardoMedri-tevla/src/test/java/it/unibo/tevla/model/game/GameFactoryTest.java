package it.unibo.tevla.model.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import it.unibo.tevla.model.player.CheckerLocation;
import it.unibo.tevla.model.player.PlayerColor;
import org.junit.jupiter.api.Test;

class GameFactoryTest {

    private static final int WHITE_START_POINT = 1;
    private static final int BLACK_START_POINT = 24;
    private static final int TEVLA_OUTSIDE_COUNT = 13;
    private static final int STANDARD_START_COUNT = 2;
    private static final int TEVLA_START_COUNT = 2;

    @Test
    void newGameShouldReturnNonNullState() {
        assertNotNull(GameFactory.newGame(GameMode.STANDARD, PlayerColor.WHITE));
        assertNotNull(GameFactory.newGame(GameMode.TEVLA, PlayerColor.BLACK));
    }

    @Test
    void newGameShouldSetCorrectStartingPlayer() {
        assertEquals(PlayerColor.WHITE, GameFactory.newGame(GameMode.STANDARD, PlayerColor.WHITE).getCurrentPlayer());
        assertEquals(PlayerColor.BLACK, GameFactory.newGame(GameMode.STANDARD, PlayerColor.BLACK).getCurrentPlayer());
    }

    @Test
    void newGameShouldCreateStateWaitingForRoll() {
        final GameState standardState = GameFactory.newGame(GameMode.STANDARD, PlayerColor.WHITE);
        final GameState tevlaState = GameFactory.newGame(GameMode.TEVLA, PlayerColor.BLACK);

        assertEquals(GamePhase.WAITING_FOR_ROLL, standardState.getPhase());
        assertEquals(GamePhase.WAITING_FOR_ROLL, tevlaState.getPhase());
    }

    @Test
    void standardModeShouldCreateStandardLikeState() {
        final GameState state = GameFactory.newGame(GameMode.STANDARD, PlayerColor.WHITE);

        assertEquals(STANDARD_START_COUNT, state.getWhitePlayer().countCheckersOnPoint(WHITE_START_POINT));
        assertEquals(STANDARD_START_COUNT, state.getBlackPlayer().countCheckersOnPoint(BLACK_START_POINT));
        assertEquals(0, state.getWhitePlayer().countCheckersByKind(CheckerLocation.Kind.OUTSIDE_BOARD));
        assertEquals(0, state.getBlackPlayer().countCheckersByKind(CheckerLocation.Kind.OUTSIDE_BOARD));
    }

    @Test
    void tevlaModeShouldCreateTevlaLikeState() {
        final GameState state = GameFactory.newGame(GameMode.TEVLA, PlayerColor.WHITE);

        assertEquals(TEVLA_START_COUNT, state.getWhitePlayer().countCheckersOnPoint(WHITE_START_POINT));
        assertEquals(TEVLA_START_COUNT, state.getBlackPlayer().countCheckersOnPoint(BLACK_START_POINT));
        assertEquals(TEVLA_OUTSIDE_COUNT, state.getWhitePlayer().countCheckersByKind(CheckerLocation.Kind.OUTSIDE_BOARD));
        assertEquals(TEVLA_OUTSIDE_COUNT, state.getBlackPlayer().countCheckersByKind(CheckerLocation.Kind.OUTSIDE_BOARD));
    }

    @Test
    void newGameShouldRejectNullMode() {
        assertThrows(NullPointerException.class, () -> GameFactory.newGame(null, PlayerColor.WHITE));
    }

    @Test
    void newGameShouldRejectNullStartingPlayer() {
        assertThrows(NullPointerException.class, () -> GameFactory.newGame(GameMode.STANDARD, null));
    }
}
