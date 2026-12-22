package it.unibo.tevla.model.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unibo.tevla.model.dice.Roll;
import it.unibo.tevla.model.game.GamePhase;
import it.unibo.tevla.model.game.GameState;
import it.unibo.tevla.model.move.Move;
import it.unibo.tevla.model.move.MoveDirection;
import it.unibo.tevla.model.player.CheckerLocation;
import it.unibo.tevla.model.player.Player;
import it.unibo.tevla.model.player.PlayerColor;
import org.junit.jupiter.api.Test;

class TevlaRuleSetMoveValidationTest {

    @Test
    void tevlaRuleSetShouldAllowEntryIntoEmptyPoint() {
        final RuleSet ruleSet = new TevlaRuleSet();
        final GameState gameState = createGameState(
            PlayerColor.WHITE,
            GamePhase.PLAYING_REGULAR_MOVES,
            playerWithLocations(PlayerColor.WHITE, CheckerLocation.outsideBoard()),
            playerWithLocations(PlayerColor.BLACK)
        );
        final Move move = new Move(
            PlayerColor.WHITE,
            CheckerLocation.outsideBoard(),
            CheckerLocation.onPoint(3),
            3,
            MoveDirection.FORWARD
        );

        final GameState updatedState = ruleSet.applyMove(gameState, move);

        assertEquals(1, updatedState.getWhitePlayer().countCheckersOnPoint(3));
        assertEquals(14, updatedState.getWhitePlayer().countCheckersByKind(CheckerLocation.Kind.OUTSIDE_BOARD));
    }

    @Test
    void tevlaRuleSetShouldAllowBlackEntryIntoMappedPoint() {
        final RuleSet ruleSet = new TevlaRuleSet();
        final GameState gameState = createGameState(
            PlayerColor.BLACK,
            GamePhase.PLAYING_REGULAR_MOVES,
            playerWithLocations(PlayerColor.WHITE),
            playerWithLocations(PlayerColor.BLACK, CheckerLocation.outsideBoard())
        );
        final Move move = new Move(
            PlayerColor.BLACK,
            CheckerLocation.outsideBoard(),
            CheckerLocation.onPoint(21),
            4,
            MoveDirection.FORWARD
        );

        final GameState updatedState = ruleSet.applyMove(gameState, move);

        assertEquals(1, updatedState.getBlackPlayer().countCheckersOnPoint(21));
        assertEquals(14, updatedState.getBlackPlayer().countCheckersByKind(CheckerLocation.Kind.OUTSIDE_BOARD));
    }

    @Test
    void tevlaRuleSetShouldAllowEntryHittingOpponentBlot() {
        final RuleSet ruleSet = new TevlaRuleSet();
        final GameState gameState = createGameState(
            PlayerColor.WHITE,
            GamePhase.PLAYING_REGULAR_MOVES,
            playerWithLocations(PlayerColor.WHITE, CheckerLocation.outsideBoard()),
            playerWithLocations(PlayerColor.BLACK, CheckerLocation.onPoint(3))
        );
        final Move move = new Move(
            PlayerColor.WHITE,
            CheckerLocation.outsideBoard(),
            CheckerLocation.onPoint(3),
            3,
            MoveDirection.FORWARD
        );

        final GameState updatedState = ruleSet.applyMove(gameState, move);

        assertEquals(1, updatedState.getWhitePlayer().countCheckersOnPoint(3));
        assertEquals(0, updatedState.getBlackPlayer().countCheckersOnPoint(3));
        assertEquals(1, updatedState.getBlackPlayer().countCheckersByKind(CheckerLocation.Kind.BAR));
    }

    @Test
    void tevlaRuleSetShouldRejectEntryOntoBlockedOpponentPoint() {
        final RuleSet ruleSet = new TevlaRuleSet();
        final GameState gameState = createGameState(
            PlayerColor.WHITE,
            GamePhase.PLAYING_REGULAR_MOVES,
            playerWithLocations(PlayerColor.WHITE, CheckerLocation.outsideBoard()),
            playerWithLocations(PlayerColor.BLACK, CheckerLocation.onPoint(3), CheckerLocation.onPoint(3))
        );
        final Move move = new Move(
            PlayerColor.WHITE,
            CheckerLocation.outsideBoard(),
            CheckerLocation.onPoint(3),
            3,
            MoveDirection.FORWARD
        );

        final boolean legal = ruleSet.isMoveLegal(gameState, move);

        assertFalse(legal);
    }

    @Test
    void tevlaRuleSetShouldRejectEntryOntoOwnOccupiedPoint() {
        final RuleSet ruleSet = new TevlaRuleSet();
        final GameState gameState = createGameState(
            PlayerColor.WHITE,
            GamePhase.PLAYING_REGULAR_MOVES,
            playerWithLocations(PlayerColor.WHITE, CheckerLocation.outsideBoard(), CheckerLocation.onPoint(3)),
            playerWithLocations(PlayerColor.BLACK)
        );
        final Move move = new Move(
            PlayerColor.WHITE,
            CheckerLocation.outsideBoard(),
            CheckerLocation.onPoint(3),
            3,
            MoveDirection.FORWARD
        );

        final boolean legal = ruleSet.isMoveLegal(gameState, move);

        assertFalse(legal);
    }

    @Test
    void tevlaRuleSetShouldAllowNormalStackingAfterEntry() {
        final RuleSet ruleSet = new TevlaRuleSet();
        final GameState initialState = createGameState(
            PlayerColor.WHITE,
            GamePhase.PLAYING_REGULAR_MOVES,
            playerWithLocations(PlayerColor.WHITE, CheckerLocation.outsideBoard(), CheckerLocation.onPoint(1)),
            playerWithLocations(PlayerColor.BLACK)
        );
        final Move entryMove = new Move(
            PlayerColor.WHITE,
            CheckerLocation.outsideBoard(),
            CheckerLocation.onPoint(3),
            3,
            MoveDirection.FORWARD
        );
        final GameState stateAfterEntry = ruleSet.applyMove(initialState, entryMove);
        final Move stackingMove = new Move(
            PlayerColor.WHITE,
            CheckerLocation.onPoint(1),
            CheckerLocation.onPoint(3),
            2,
            MoveDirection.FORWARD
        );

        final GameState updatedState = ruleSet.applyMove(stateAfterEntry, stackingMove);

        assertEquals(2, updatedState.getWhitePlayer().countCheckersOnPoint(3));
    }

    @Test
    void tevlaRuleSetShouldAcceptBackwardMovementOnlyInBackwardPhase() {
        final RuleSet ruleSet = new TevlaRuleSet();
        final GameState regularState = createGameState(
            PlayerColor.WHITE,
            GamePhase.PLAYING_REGULAR_MOVES,
            playerWithLocations(PlayerColor.WHITE, CheckerLocation.onPoint(8)),
            playerWithLocations(PlayerColor.BLACK)
        );
        final GameState backwardState = createGameState(
            PlayerColor.WHITE,
            GamePhase.PLAYING_BACKWARD_DOUBLE,
            playerWithLocations(PlayerColor.WHITE, CheckerLocation.onPoint(8)),
            playerWithLocations(PlayerColor.BLACK)
        );
        final Move move = new Move(
            PlayerColor.WHITE,
            CheckerLocation.onPoint(8),
            CheckerLocation.onPoint(6),
            2,
            MoveDirection.BACKWARD
        );

        final boolean legalInRegularPhase = ruleSet.isMoveLegal(regularState, move);
        final boolean legalInBackwardPhase = ruleSet.isMoveLegal(backwardState, move);

        assertFalse(legalInRegularPhase);
        assertTrue(legalInBackwardPhase);
    }

    @Test
    void tevlaRuleSetShouldAllowBackwardHit() {
        final RuleSet ruleSet = new TevlaRuleSet();
        final GameState gameState = createGameState(
            PlayerColor.WHITE,
            GamePhase.PLAYING_BACKWARD_DOUBLE,
            playerWithLocations(PlayerColor.WHITE, CheckerLocation.onPoint(8)),
            playerWithLocations(PlayerColor.BLACK, CheckerLocation.onPoint(6))
        );
        final Move move = new Move(
            PlayerColor.WHITE,
            CheckerLocation.onPoint(8),
            CheckerLocation.onPoint(6),
            2,
            MoveDirection.BACKWARD
        );

        final GameState updatedState = ruleSet.applyMove(gameState, move);

        assertEquals(1, updatedState.getWhitePlayer().countCheckersOnPoint(6));
        assertEquals(0, updatedState.getBlackPlayer().countCheckersOnPoint(6));
        assertEquals(1, updatedState.getBlackPlayer().countCheckersByKind(CheckerLocation.Kind.BAR));
    }

    @Test
    void tevlaRuleSetShouldRejectBlockedBackwardMovement() {
        final RuleSet ruleSet = new TevlaRuleSet();
        final GameState gameState = createGameState(
            PlayerColor.WHITE,
            GamePhase.PLAYING_BACKWARD_DOUBLE,
            playerWithLocations(PlayerColor.WHITE, CheckerLocation.onPoint(8)),
            playerWithLocations(PlayerColor.BLACK, CheckerLocation.onPoint(6), CheckerLocation.onPoint(6))
        );
        final Move move = new Move(
            PlayerColor.WHITE,
            CheckerLocation.onPoint(8),
            CheckerLocation.onPoint(6),
            2,
            MoveDirection.BACKWARD
        );

        final boolean legal = ruleSet.isMoveLegal(gameState, move);

        assertFalse(legal);
    }

    @Test
    void tevlaRuleSetShouldClampBackwardMovementToStartingPoint() {
        final RuleSet ruleSet = new TevlaRuleSet();
        final GameState gameState = createGameState(
            PlayerColor.WHITE,
            GamePhase.PLAYING_BACKWARD_DOUBLE,
            playerWithLocations(PlayerColor.WHITE, CheckerLocation.onPoint(3)),
            playerWithLocations(PlayerColor.BLACK)
        );
        final Move move = new Move(
            PlayerColor.WHITE,
            CheckerLocation.onPoint(3),
            CheckerLocation.onPoint(1),
            4,
            MoveDirection.BACKWARD
        );

        final GameState updatedState = ruleSet.applyMove(gameState, move);

        assertEquals(1, updatedState.getWhitePlayer().countCheckersOnPoint(1));
        assertEquals(0, updatedState.getWhitePlayer().countCheckersOnPoint(3));
    }

    @Test
    void tevlaRuleSetShouldNeverBearOffOnBackwardMovement() {
        final RuleSet ruleSet = new TevlaRuleSet();
        final GameState gameState = createGameState(
            PlayerColor.WHITE,
            GamePhase.PLAYING_BACKWARD_DOUBLE,
            playerWithLocations(PlayerColor.WHITE, CheckerLocation.onPoint(3)),
            playerWithLocations(PlayerColor.BLACK)
        );
        final Move move = new Move(
            PlayerColor.WHITE,
            CheckerLocation.onPoint(3),
            CheckerLocation.borneOff(),
            4,
            MoveDirection.BACKWARD
        );

        final boolean legal = ruleSet.isMoveLegal(gameState, move);

        assertFalse(legal);
    }

    @Test
    void tevlaRuleSetShouldReportBackwardLegalMoveAvailability() {
        final RuleSet ruleSet = new TevlaRuleSet();
        final GameState gameState = createGameState(
            PlayerColor.WHITE,
            GamePhase.PLAYING_BACKWARD_DOUBLE,
            playerWithLocations(PlayerColor.WHITE, CheckerLocation.onPoint(8)),
            playerWithLocations(PlayerColor.BLACK)
        );

        final boolean hasLegalMove = ruleSet.hasAnyLegalMove(gameState, 2);

        assertTrue(hasLegalMove);
    }

    @Test
    void tevlaRuleSetShouldReportNoBackwardLegalMoveWhenAllCheckersAreAtStartingPoint() {
        final RuleSet ruleSet = new TevlaRuleSet();
        final GameState gameState = createGameState(
            PlayerColor.WHITE,
            GamePhase.PLAYING_BACKWARD_DOUBLE,
            playerWithLocations(PlayerColor.WHITE, CheckerLocation.onPoint(1)),
            playerWithLocations(PlayerColor.BLACK)
        );

        final boolean hasLegalMove = ruleSet.hasAnyLegalMove(gameState, 2);

        assertFalse(hasLegalMove);
    }

    @Test
    void tevlaRuleSetShouldRequireBarReEntryBeforeBackwardMovement() {
        final RuleSet ruleSet = new TevlaRuleSet();
        final GameState gameState = createGameState(
            PlayerColor.WHITE,
            GamePhase.PLAYING_BACKWARD_DOUBLE,
            playerWithLocations(PlayerColor.WHITE, CheckerLocation.onBar(), CheckerLocation.onPoint(8)),
            playerWithLocations(PlayerColor.BLACK)
        );
        final Move move = new Move(
            PlayerColor.WHITE,
            CheckerLocation.onPoint(8),
            CheckerLocation.onPoint(6),
            2,
            MoveDirection.BACKWARD
        );

        final boolean legal = ruleSet.isMoveLegal(gameState, move);
        final boolean hasLegalMove = ruleSet.hasAnyLegalMove(gameState, 2);

        assertFalse(legal);
        assertFalse(hasLegalMove);
    }

    private static GameState createGameState(
        final PlayerColor currentPlayer,
        final GamePhase phase,
        final Player whitePlayer,
        final Player blackPlayer
    ) {
        final Roll currentRoll = GamePhase.PLAYING_BACKWARD_DOUBLE.equals(phase) ? new Roll(1, 2) : new Roll(3, 5);
        final int movesRemaining = GamePhase.PLAYING_BACKWARD_DOUBLE.equals(phase) ? 4 : 2;
        return new GameState(
            whitePlayer,
            blackPlayer,
            currentPlayer,
            phase,
            currentRoll,
            movesRemaining,
            null
        );
    }

    private static Player playerWithLocations(final PlayerColor color, final CheckerLocation... occupiedLocations) {
        final java.util.List<CheckerLocation> locations = new java.util.ArrayList<>();
        for (final CheckerLocation location : occupiedLocations) {
            locations.add(location);
        }
        while (locations.size() < Player.CHECKER_COUNT) {
            locations.add(CheckerLocation.outsideBoard());
        }
        return new Player(color, locations);
    }
}
