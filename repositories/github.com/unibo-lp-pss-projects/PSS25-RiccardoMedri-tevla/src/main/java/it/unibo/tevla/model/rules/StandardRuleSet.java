package it.unibo.tevla.model.rules;

import it.unibo.tevla.model.dice.Roll;
import it.unibo.tevla.model.game.GamePhase;
import it.unibo.tevla.model.game.GameState;
import it.unibo.tevla.model.move.Move;
import it.unibo.tevla.model.player.CheckerLocation;
import it.unibo.tevla.model.player.Player;
import it.unibo.tevla.model.player.PlayerColor;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Regole del backgammon standard.
 */
public final class StandardRuleSet implements RuleSet {

    private static final int TWO_CHECKERS = 2;
    private static final int THREE_CHECKERS = 3;
    private static final int FIVE_CHECKERS = 5;
    private static final int WHITE_SINGLE_CHECKER_POINT = 1;
    private static final int WHITE_FIVE_CHECKERS_POINT_ONE = 12;
    private static final int WHITE_THREE_CHECKERS_POINT = 17;
    private static final int WHITE_FIVE_CHECKERS_POINT_TWO = 19;
    private static final int BLACK_SINGLE_CHECKER_POINT = 24;
    private static final int BLACK_FIVE_CHECKERS_POINT_ONE = 13;
    private static final int BLACK_THREE_CHECKERS_POINT = 8;
    private static final int BLACK_FIVE_CHECKERS_POINT_TWO = 6;

    private final MoveValidator moveValidator;

    public StandardRuleSet() {
        this(new CommonMoveValidator());
    }

    StandardRuleSet(final MoveValidator moveValidator) {
        this.moveValidator = Objects.requireNonNull(moveValidator, "Il validatore delle mosse non deve essere nullo.");
    }

    @Override
    public GameState createInitialState(final PlayerColor startingPlayer) {
        Objects.requireNonNull(startingPlayer, "Il giocatore iniziale non puo' essere nullo.");
        return new GameState(
            createWhitePlayer(),
            createBlackPlayer(),
            startingPlayer,
            GamePhase.WAITING_FOR_ROLL,
            null,
            0,
            null
        );
    }

    @Override
    public boolean requiresBackwardDoublePhase(final Roll roll) {
        Objects.requireNonNull(roll, "Il lancio non deve essere nullo.");
        return false;
    }

    @Override
    public boolean isMoveLegal(final GameState gameState, final Move move) {
        return moveValidator.isMoveLegal(gameState, move);
    }

    @Override
    public GameState applyMove(final GameState gameState, final Move move) {
        return moveValidator.applyMove(gameState, move);
    }

    @Override
    public boolean hasAnyLegalMove(final GameState gameState, final int dieValue) {
        return moveValidator.hasAnyLegalMove(gameState, dieValue);
    }

    private static Player createWhitePlayer() {
        final List<CheckerLocation> locations = new ArrayList<>();
        addCheckersOnPoint(locations, WHITE_SINGLE_CHECKER_POINT, TWO_CHECKERS);
        addCheckersOnPoint(locations, WHITE_FIVE_CHECKERS_POINT_ONE, FIVE_CHECKERS);
        addCheckersOnPoint(locations, WHITE_THREE_CHECKERS_POINT, THREE_CHECKERS);
        addCheckersOnPoint(locations, WHITE_FIVE_CHECKERS_POINT_TWO, FIVE_CHECKERS);
        return new Player(PlayerColor.WHITE, locations);
    }

    private static Player createBlackPlayer() {
        final List<CheckerLocation> locations = new ArrayList<>();
        addCheckersOnPoint(locations, BLACK_SINGLE_CHECKER_POINT, TWO_CHECKERS);
        addCheckersOnPoint(locations, BLACK_FIVE_CHECKERS_POINT_ONE, FIVE_CHECKERS);
        addCheckersOnPoint(locations, BLACK_THREE_CHECKERS_POINT, THREE_CHECKERS);
        addCheckersOnPoint(locations, BLACK_FIVE_CHECKERS_POINT_TWO, FIVE_CHECKERS);
        return new Player(PlayerColor.BLACK, locations);
    }

    private static void addCheckersOnPoint(final List<CheckerLocation> locations, final int pointIdentifier, final int count) {
        for (int index = 0; index < count; index++) {
            locations.add(CheckerLocation.onPoint(pointIdentifier));
        }
    }
}
