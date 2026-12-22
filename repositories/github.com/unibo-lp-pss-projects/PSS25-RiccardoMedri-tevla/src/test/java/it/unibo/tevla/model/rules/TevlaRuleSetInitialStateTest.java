package it.unibo.tevla.model.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unibo.tevla.model.dice.Roll;
import it.unibo.tevla.model.game.GameState;
import it.unibo.tevla.model.player.CheckerLocation;
import it.unibo.tevla.model.player.Player;
import it.unibo.tevla.model.player.PlayerColor;
import org.junit.jupiter.api.Test;

class TevlaRuleSetInitialStateTest {

    private static final int WHITE_STARTING_POINT = 1;
    private static final int BLACK_STARTING_POINT = 24;
    private static final int OUTSIDE_CHECKERS = 13;

    @Test
    void tevlaRuleSetShouldCreateTevlaStartingDistribution() {
        final RuleSet ruleSet = new TevlaRuleSet();

        final GameState initialState = ruleSet.createInitialState(PlayerColor.WHITE);
        final Player whitePlayer = initialState.getWhitePlayer();
        final Player blackPlayer = initialState.getBlackPlayer();

        assertEquals(2, whitePlayer.countCheckersOnPoint(WHITE_STARTING_POINT));
        assertEquals(2, blackPlayer.countCheckersOnPoint(BLACK_STARTING_POINT));
        assertEquals(OUTSIDE_CHECKERS, whitePlayer.countCheckersByKind(CheckerLocation.Kind.OUTSIDE_BOARD));
        assertEquals(OUTSIDE_CHECKERS, blackPlayer.countCheckersByKind(CheckerLocation.Kind.OUTSIDE_BOARD));
        assertEquals(0, whitePlayer.countCheckersByKind(CheckerLocation.Kind.BAR));
        assertEquals(0, blackPlayer.countCheckersByKind(CheckerLocation.Kind.BAR));
        assertEquals(0, whitePlayer.countCheckersByKind(CheckerLocation.Kind.BORNE_OFF));
        assertEquals(0, blackPlayer.countCheckersByKind(CheckerLocation.Kind.BORNE_OFF));
    }

    @Test
    void tevlaRuleSetShouldKeepOppositeMovementDirections() {
        final RuleSet ruleSet = new TevlaRuleSet();

        final GameState initialState = ruleSet.createInitialState(PlayerColor.BLACK);

        assertEquals(1, initialState.getWhitePlayer().getMovementDirection());
        assertEquals(-1, initialState.getBlackPlayer().getMovementDirection());
        assertEquals(PlayerColor.BLACK, initialState.getCurrentPlayer());
    }

    @Test
    void tevlaRuleSetShouldRequireBackwardDoublePhaseForAceyDeucey() {
        final RuleSet ruleSet = new TevlaRuleSet();

        assertTrue(ruleSet.requiresBackwardDoublePhase(new Roll(1, 2)));
        assertTrue(ruleSet.requiresBackwardDoublePhase(new Roll(2, 1)));
        assertFalse(ruleSet.requiresBackwardDoublePhase(new Roll(1, 1)));
        assertFalse(ruleSet.requiresBackwardDoublePhase(new Roll(3, 4)));
    }
}
