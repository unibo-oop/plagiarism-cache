package it.unibo.tevla.model.rules;

import it.unibo.tevla.model.game.GamePhase;
import it.unibo.tevla.model.game.GameState;
import it.unibo.tevla.model.move.Move;
import it.unibo.tevla.model.move.MoveDirection;
import it.unibo.tevla.model.player.CheckerLocation;
import it.unibo.tevla.model.player.Player;
import it.unibo.tevla.model.player.PlayerColor;

import java.util.Objects;

/**
 * Validatore della variante Tévla che estende il comportamento comune con entrata esterna e mosse all'indietro.
 */
public final class TevlaMoveValidator implements MoveValidator {

    private static final String ILLEGAL_MOVE_MESSAGE = "La mossa non e' legale nello stato corrente.";

    private final MoveValidator commonMoveValidator;

    public TevlaMoveValidator() {
        this(new CommonMoveValidator());
    }

    TevlaMoveValidator(final MoveValidator commonMoveValidator) {
        this.commonMoveValidator = Objects.requireNonNull(commonMoveValidator, "Il validatore comune non deve essere nullo.");
    }

    @Override
    public boolean isMoveLegal(final GameState gameState, final Move move) {
        final GameState checkedGameState = Objects.requireNonNull(gameState, "Lo stato di gioco non deve essere nullo.");
        final Move checkedMove = Objects.requireNonNull(move, "La mossa non deve essere nulla.");
        if (!checkedGameState.getCurrentPlayer().equals(checkedMove.getPlayerColor())) {
            return false;
        }
        if (MoveDirection.BACKWARD.equals(checkedMove.getDirection())) {
            return isLegalBackwardMove(checkedGameState, checkedMove);
        }
        if (!GamePhase.PLAYING_REGULAR_MOVES.equals(checkedGameState.getPhase())) {
            return false;
        }
        if (commonMoveValidator.isMoveLegal(checkedGameState, checkedMove)) {
            return true;
        }
        return isLegalOutsideEntry(checkedGameState, checkedMove);
    }

    @Override
    public GameState applyMove(final GameState gameState, final Move move) {
        final GameState checkedGameState = Objects.requireNonNull(gameState, "Lo stato di gioco non deve essere nullo.");
        final Move checkedMove = Objects.requireNonNull(move, "La mossa non deve essere nulla.");
        if (!isMoveLegal(checkedGameState, checkedMove)) {
            throw new IllegalArgumentException(ILLEGAL_MOVE_MESSAGE);
        }
        if (commonMoveValidator.isMoveLegal(checkedGameState, checkedMove)) {
            return commonMoveValidator.applyMove(checkedGameState, checkedMove);
        }

        final PlayerColor movingColor = checkedMove.getPlayerColor();
        final CheckerLocation destination = resolveAppliedDestination(checkedMove);
        final Player updatedMovingPlayer = MoveSupport.moveChecker(
            checkedGameState.getPlayer(movingColor),
            checkedMove.getSource(),
            destination
        );
        final PlayerColor opponentColor = MoveSupport.getOpponentColor(movingColor);
        final Player updatedOpponentPlayer = MoveSupport.applyHitIfNeeded(
            checkedGameState.getPlayer(opponentColor),
            destination
        );
        return MoveSupport.buildUpdatedState(checkedGameState, movingColor, updatedMovingPlayer, updatedOpponentPlayer);
    }

    @Override
    public boolean hasAnyLegalMove(final GameState gameState, final int dieValue) {
        final GameState checkedGameState = Objects.requireNonNull(gameState, "Lo stato di gioco non deve essere nullo.");
        MoveSupport.validateDieValue(dieValue);
        if (GamePhase.PLAYING_REGULAR_MOVES.equals(checkedGameState.getPhase())) {
            if (commonMoveValidator.hasAnyLegalMove(checkedGameState, dieValue)) {
                return true;
            }
            return hasAnyLegalOutsideEntry(checkedGameState, dieValue);
        }
        if (GamePhase.PLAYING_BACKWARD_DOUBLE.equals(checkedGameState.getPhase())) {
            return hasAnyLegalBackwardMove(checkedGameState, dieValue);
        }
        return false;
    }

    private boolean isLegalOutsideEntry(final GameState gameState, final Move move) {
        if (!CheckerLocation.Kind.OUTSIDE_BOARD.equals(move.getSource().getKind()) || !move.getDestination().isOnPoint()) {
            return false;
        }
        final Player movingPlayer = gameState.getPlayer(move.getPlayerColor());
        if (movingPlayer.countCheckersByKind(CheckerLocation.Kind.BAR) > 0) {
            return false;
        }
        if (movingPlayer.countCheckersByKind(CheckerLocation.Kind.OUTSIDE_BOARD) == 0) {
            return false;
        }

        final int expectedEntryPoint = MoveSupport.getBarEntryPoint(move.getPlayerColor(), move.getDieValue());
        if (expectedEntryPoint != move.getDestination().getPointIdentifier()) {
            return false;
        }
        if (movingPlayer.countCheckersOnPoint(expectedEntryPoint) > 0) {
            return false;
        }

        final Player opponentPlayer = gameState.getPlayer(MoveSupport.getOpponentColor(move.getPlayerColor()));
        return !MoveSupport.isBlockedDestination(opponentPlayer, expectedEntryPoint);
    }

    private boolean isLegalBackwardMove(final GameState gameState, final Move move) {
        if (!GamePhase.PLAYING_BACKWARD_DOUBLE.equals(gameState.getPhase())) {
            return false;
        }
        if (!move.getSource().isOnPoint() || !move.getDestination().isOnPoint()) {
            return false;
        }

        final Player movingPlayer = gameState.getPlayer(move.getPlayerColor());
        if (movingPlayer.countCheckersByKind(CheckerLocation.Kind.BAR) > 0) {
            return false;
        }
        if (movingPlayer.countCheckersOnPoint(move.getSource().getPointIdentifier()) == 0) {
            return false;
        }

        final int rawDestination = MoveSupport.calculateDestination(
            move.getPlayerColor(),
            move.getSource().getPointIdentifier(),
            move.getDieValue(),
            MoveDirection.BACKWARD
        );
        final int clampedDestination = MoveSupport.clampBackwardDestination(move.getPlayerColor(), rawDestination);
        if (clampedDestination != move.getDestination().getPointIdentifier()) {
            return false;
        }

        final Player opponentPlayer = gameState.getPlayer(MoveSupport.getOpponentColor(move.getPlayerColor()));
        return !MoveSupport.isBlockedDestination(opponentPlayer, clampedDestination);
    }

    private boolean hasAnyLegalOutsideEntry(final GameState gameState, final int dieValue) {
        final PlayerColor movingColor = gameState.getCurrentPlayer();
        final Player movingPlayer = gameState.getPlayer(movingColor);
        if (movingPlayer.countCheckersByKind(CheckerLocation.Kind.BAR) > 0) {
            return false;
        }
        if (movingPlayer.countCheckersByKind(CheckerLocation.Kind.OUTSIDE_BOARD) == 0) {
            return false;
        }

        final int destinationPoint = MoveSupport.getBarEntryPoint(movingColor, dieValue);
        if (movingPlayer.countCheckersOnPoint(destinationPoint) > 0) {
            return false;
        }
        final Player opponentPlayer = gameState.getPlayer(MoveSupport.getOpponentColor(movingColor));
        return !MoveSupport.isBlockedDestination(opponentPlayer, destinationPoint);
    }

    private boolean hasAnyLegalBackwardMove(final GameState gameState, final int dieValue) {
        final PlayerColor movingColor = gameState.getCurrentPlayer();
        final Player movingPlayer = gameState.getPlayer(movingColor);
        if (movingPlayer.countCheckersByKind(CheckerLocation.Kind.BAR) > 0) {
            return false;
        }
        final Player opponentPlayer = gameState.getPlayer(MoveSupport.getOpponentColor(movingColor));
        for (final CheckerLocation location : movingPlayer.getCheckerLocations()) {
            if (!location.isOnPoint()) {
                continue;
            }
            final int rawDestination = MoveSupport.calculateDestination(
                movingColor,
                location.getPointIdentifier(),
                dieValue,
                MoveDirection.BACKWARD
            );
            final int clampedDestination = MoveSupport.clampBackwardDestination(movingColor, rawDestination);
            if (clampedDestination != location.getPointIdentifier()
                && !MoveSupport.isBlockedDestination(opponentPlayer, clampedDestination)) {
                return true;
            }
        }
        return false;
    }

    private CheckerLocation resolveAppliedDestination(final Move move) {
        if (!MoveDirection.BACKWARD.equals(move.getDirection())) {
            return move.getDestination();
        }
        final int rawDestination = MoveSupport.calculateDestination(
            move.getPlayerColor(),
            move.getSource().getPointIdentifier(),
            move.getDieValue(),
            MoveDirection.BACKWARD
        );
        final int clampedDestination = MoveSupport.clampBackwardDestination(move.getPlayerColor(), rawDestination);
        return CheckerLocation.onPoint(clampedDestination);
    }
}
