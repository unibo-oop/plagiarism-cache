package it.unibo.tevla.model.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import it.unibo.tevla.model.dice.Roll;
import it.unibo.tevla.model.game.GamePhase;
import it.unibo.tevla.model.game.GameState;
import it.unibo.tevla.model.player.CheckerLocation;
import it.unibo.tevla.model.player.Player;
import it.unibo.tevla.model.player.PlayerColor;
import org.junit.jupiter.api.Test;

class StandardRuleSetInitialStateTest {

    private static final int WHITE_START_POINT = 1;
    private static final int WHITE_MID_POINT = 12;
    private static final int WHITE_OUTER_POINT = 17;
    private static final int WHITE_HOME_POINT = 19;
    private static final int BLACK_START_POINT = 24;
    private static final int BLACK_MID_POINT = 13;
    private static final int BLACK_OUTER_POINT = 8;
    private static final int BLACK_HOME_POINT = 6;

    @Test
    void standardRuleSetShouldCreateStandardStartingDistribution() {
        final RuleSet ruleSet = new StandardRuleSet();

        final GameState initialState = ruleSet.createInitialState(PlayerColor.WHITE);
        final Player whitePlayer = initialState.getWhitePlayer();
        final Player blackPlayer = initialState.getBlackPlayer();

        assertEquals(GamePhase.WAITING_FOR_ROLL, initialState.getPhase());
        assertEquals(2, whitePlayer.countCheckersOnPoint(WHITE_START_POINT));
        assertEquals(5, whitePlayer.countCheckersOnPoint(WHITE_MID_POINT));
        assertEquals(3, whitePlayer.countCheckersOnPoint(WHITE_OUTER_POINT));
        assertEquals(5, whitePlayer.countCheckersOnPoint(WHITE_HOME_POINT));
        assertEquals(2, blackPlayer.countCheckersOnPoint(BLACK_START_POINT));
        assertEquals(5, blackPlayer.countCheckersOnPoint(BLACK_MID_POINT));
        assertEquals(3, blackPlayer.countCheckersOnPoint(BLACK_OUTER_POINT));
        assertEquals(5, blackPlayer.countCheckersOnPoint(BLACK_HOME_POINT));
        assertEquals(Player.CHECKER_COUNT, whitePlayer.getCheckerLocations().size());
        assertEquals(Player.CHECKER_COUNT, blackPlayer.getCheckerLocations().size());
        assertEquals(0, whitePlayer.countCheckersByKind(CheckerLocation.Kind.OUTSIDE_BOARD));
        assertEquals(0, blackPlayer.countCheckersByKind(CheckerLocation.Kind.OUTSIDE_BOARD));
        assertEquals(0, whitePlayer.countCheckersByKind(CheckerLocation.Kind.BAR));
        assertEquals(0, blackPlayer.countCheckersByKind(CheckerLocation.Kind.BAR));
        assertEquals(0, whitePlayer.countCheckersByKind(CheckerLocation.Kind.BORNE_OFF));
        assertEquals(0, blackPlayer.countCheckersByKind(CheckerLocation.Kind.BORNE_OFF));
    }

    @Test
    void standardRuleSetShouldKeepOppositeMovementDirections() {
        final RuleSet ruleSet = new StandardRuleSet();

        final GameState initialState = ruleSet.createInitialState(PlayerColor.BLACK);

        assertEquals(1, initialState.getWhitePlayer().getMovementDirection());
        assertEquals(-1, initialState.getBlackPlayer().getMovementDirection());
        assertEquals(PlayerColor.BLACK, initialState.getCurrentPlayer());
    }

    @Test
    void standardRuleSetShouldNotRequireBackwardDoublePhase() {
        final RuleSet ruleSet = new StandardRuleSet();

        assertFalse(ruleSet.requiresBackwardDoublePhase(new Roll(1, 2)));
    }
}
