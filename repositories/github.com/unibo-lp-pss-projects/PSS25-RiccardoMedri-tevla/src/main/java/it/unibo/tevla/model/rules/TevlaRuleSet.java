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
 * Regole della variante Tévla.
 */
public final class TevlaRuleSet implements RuleSet {

    private static final int STARTING_CHECKERS_ON_BOARD = 2;
    private static final int WHITE_STARTING_POINT = 1;
    private static final int BLACK_STARTING_POINT = 24;
    private static final int ACEY_DEUCEY_FIRST_VALUE = 1;
    private static final int ACEY_DEUCEY_SECOND_VALUE = 2;

    private final MoveValidator moveValidator;

    public TevlaRuleSet() {
        this(new TevlaMoveValidator());
    }

    TevlaRuleSet(final MoveValidator moveValidator) {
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
        final int firstValue = roll.getFirstValue();
        final int secondValue = roll.getSecondValue();
        return firstValue + secondValue == ACEY_DEUCEY_FIRST_VALUE + ACEY_DEUCEY_SECOND_VALUE
            && firstValue != secondValue;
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
        addCheckersOnPoint(locations, WHITE_STARTING_POINT, STARTING_CHECKERS_ON_BOARD);
        addOutsideBoardCheckers(locations);
        return new Player(PlayerColor.WHITE, locations);
    }

    private static Player createBlackPlayer() {
        final List<CheckerLocation> locations = new ArrayList<>();
        addCheckersOnPoint(locations, BLACK_STARTING_POINT, STARTING_CHECKERS_ON_BOARD);
        addOutsideBoardCheckers(locations);
        return new Player(PlayerColor.BLACK, locations);
    }

    private static void addCheckersOnPoint(final List<CheckerLocation> locations, final int pointIdentifier, final int count) {
        for (int index = 0; index < count; index++) {
            locations.add(CheckerLocation.onPoint(pointIdentifier));
        }
    }

    private static void addOutsideBoardCheckers(final List<CheckerLocation> locations) {
        for (int index = STARTING_CHECKERS_ON_BOARD; index < Player.CHECKER_COUNT; index++) {
            locations.add(CheckerLocation.outsideBoard());
        }
    }
}
