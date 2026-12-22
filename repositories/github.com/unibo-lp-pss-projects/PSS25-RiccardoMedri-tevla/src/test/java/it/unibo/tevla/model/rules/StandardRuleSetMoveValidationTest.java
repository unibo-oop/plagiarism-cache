package it.unibo.tevla.model.rules;

import static org.junit.jupiter.api.Assertions.assertFalse;

import it.unibo.tevla.model.dice.Roll;
import it.unibo.tevla.model.game.GamePhase;
import it.unibo.tevla.model.game.GameState;
import it.unibo.tevla.model.move.Move;
import it.unibo.tevla.model.move.MoveDirection;
import it.unibo.tevla.model.player.CheckerLocation;
import it.unibo.tevla.model.player.Player;
import it.unibo.tevla.model.player.PlayerColor;
import org.junit.jupiter.api.Test;

class StandardRuleSetMoveValidationTest {

    @Test
    void standardRuleSetShouldRejectOutsideEntryMove() {
        final RuleSet ruleSet = new StandardRuleSet();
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

        final boolean legal = ruleSet.isMoveLegal(gameState, move);

        assertFalse(legal);
    }

    @Test
    void standardRuleSetShouldRejectBackwardMovement() {
        final RuleSet ruleSet = new StandardRuleSet();
        final GameState gameState = createGameState(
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

        final boolean legal = ruleSet.isMoveLegal(gameState, move);

        assertFalse(legal);
    }

    private static GameState createGameState(
        final PlayerColor currentPlayer,
        final GamePhase phase,
        final Player whitePlayer,
        final Player blackPlayer
    ) {
        final int movesRemaining = GamePhase.PLAYING_BACKWARD_DOUBLE.equals(phase) ? 4 : 2;
        return new GameState(
            whitePlayer,
            blackPlayer,
            currentPlayer,
            phase,
            new Roll(3, 5),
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
