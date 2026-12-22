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
 * Validatore condiviso per il movimento ordinario in avanti, il rientro dalla barra e il bearing off.
 */
public final class CommonMoveValidator implements MoveValidator {

    private static final String ILLEGAL_MOVE_MESSAGE = "La mossa non e' legale nello stato corrente.";

    @Override
    public boolean isMoveLegal(final GameState gameState, final Move move) {
        final GameState checkedGameState = Objects.requireNonNull(gameState, "Lo stato di gioco non deve essere nullo.");
        final Move checkedMove = Objects.requireNonNull(move, "La mossa non deve essere nulla.");
        if (!GamePhase.PLAYING_REGULAR_MOVES.equals(checkedGameState.getPhase())) {
            return false;
        }
        if (!checkedGameState.getCurrentPlayer().equals(checkedMove.getPlayerColor())) {
            return false;
        }
        if (!MoveDirection.FORWARD.equals(checkedMove.getDirection())) {
            return false;
        }

        final Player movingPlayer = checkedGameState.getPlayer(checkedMove.getPlayerColor());
        if (movingPlayer.countCheckersByKind(CheckerLocation.Kind.BAR) > 0) {
            return isLegalBarEntry(checkedGameState, checkedMove, movingPlayer);
        }
        if (CheckerLocation.Kind.BAR.equals(checkedMove.getSource().getKind())) {
            return false;
        }
        if (checkedMove.getDestination().isOnPoint()) {
            return isLegalForwardBoardMove(checkedGameState, checkedMove, movingPlayer);
        }
        if (CheckerLocation.Kind.BORNE_OFF.equals(checkedMove.getDestination().getKind())) {
            return isLegalBearingOffMove(checkedMove, movingPlayer);
        }
        return false;
    }

    @Override
    public GameState applyMove(final GameState gameState, final Move move) {
        final GameState checkedGameState = Objects.requireNonNull(gameState, "Lo stato di gioco non deve essere nullo.");
        final Move checkedMove = Objects.requireNonNull(move, "La mossa non deve essere nulla.");
        if (!isMoveLegal(checkedGameState, checkedMove)) {
            throw new IllegalArgumentException(ILLEGAL_MOVE_MESSAGE);
        }

        final PlayerColor movingColor = checkedMove.getPlayerColor();
        final Player updatedMovingPlayer = moveChecker(
            checkedGameState.getPlayer(movingColor),
            checkedMove.getSource(),
            checkedMove.getDestination()
        );
        final PlayerColor opponentColor = getOpponentColor(movingColor);
        final Player opponentPlayer = checkedGameState.getPlayer(opponentColor);
        final Player updatedOpponentPlayer = applyHitIfNeeded(opponentPlayer, checkedMove.getDestination());

        return buildUpdatedState(checkedGameState, movingColor, updatedMovingPlayer, updatedOpponentPlayer);
    }

    @Override
    public boolean hasAnyLegalMove(final GameState gameState, final int dieValue) {
        final GameState checkedGameState = Objects.requireNonNull(gameState, "Lo stato di gioco non deve essere nullo.");
        validateDieValue(dieValue);
        if (!GamePhase.PLAYING_REGULAR_MOVES.equals(checkedGameState.getPhase())) {
            return false;
        }

        final PlayerColor movingColor = checkedGameState.getCurrentPlayer();
        final Player movingPlayer = checkedGameState.getPlayer(movingColor);
        final Player opponentPlayer = checkedGameState.getPlayer(getOpponentColor(movingColor));
        if (movingPlayer.countCheckersByKind(CheckerLocation.Kind.BAR) > 0) {
            final int entryPoint = MoveSupport.getBarEntryPoint(movingColor, dieValue);
            return !MoveSupport.isBlockedDestination(opponentPlayer, entryPoint);
        }
        for (final CheckerLocation location : movingPlayer.getCheckerLocations()) {
            if (!location.isOnPoint()) {
                continue;
            }
            final int destination = calculateForwardDestination(movingColor, location.getPointIdentifier(), dieValue);
            if (MoveSupport.isBoardPoint(destination) && !MoveSupport.isBlockedDestination(opponentPlayer, destination)) {
                return true;
            }
            if (isLegalBearingOffFromPoint(movingColor, movingPlayer, location.getPointIdentifier(), dieValue)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isLegalBarEntry(
        final GameState gameState,
        final Move move,
        final Player movingPlayer
    ) {
        if (!CheckerLocation.Kind.BAR.equals(move.getSource().getKind()) || !move.getDestination().isOnPoint()) {
            return false;
        }
        if (movingPlayer.countCheckersByKind(CheckerLocation.Kind.BAR) == 0) {
            return false;
        }

        final int expectedDestination = calculateForwardDestination(
            move.getPlayerColor(),
            MoveSupport.getBarEntrySource(move.getPlayerColor()),
            move.getDieValue()
        );
        if (expectedDestination != move.getDestination().getPointIdentifier()) {
            return false;
        }

        final Player opponentPlayer = gameState.getPlayer(getOpponentColor(move.getPlayerColor()));
        return !MoveSupport.isBlockedDestination(opponentPlayer, move.getDestination().getPointIdentifier());
    }

    private static boolean isLegalForwardBoardMove(
        final GameState gameState,
        final Move move,
        final Player movingPlayer
    ) {
        if (!move.getSource().isOnPoint() || !move.getDestination().isOnPoint()) {
            return false;
        }
        if (movingPlayer.countCheckersOnPoint(move.getSource().getPointIdentifier()) == 0) {
            return false;
        }

        final int expectedDestination = calculateForwardDestination(
            move.getPlayerColor(),
            move.getSource().getPointIdentifier(),
            move.getDieValue()
        );
        if (expectedDestination != move.getDestination().getPointIdentifier()) {
            return false;
        }

        final Player opponentPlayer = gameState.getPlayer(getOpponentColor(move.getPlayerColor()));
        return !MoveSupport.isBlockedDestination(opponentPlayer, move.getDestination().getPointIdentifier());
    }

    private static boolean isLegalBearingOffMove(final Move move, final Player movingPlayer) {
        if (!move.getSource().isOnPoint()) {
            return false;
        }
        if (movingPlayer.countCheckersOnPoint(move.getSource().getPointIdentifier()) == 0) {
            return false;
        }
        if (!MoveSupport.allCheckersEligibleForBearingOff(movingPlayer)) {
            return false;
        }
        if (!MoveSupport.isPointInHomeBoard(move.getPlayerColor(), move.getSource().getPointIdentifier())) {
            return false;
        }

        return isLegalBearingOffFromPoint(
            move.getPlayerColor(),
            movingPlayer,
            move.getSource().getPointIdentifier(),
            move.getDieValue()
        );
    }

    private static boolean isLegalBearingOffFromPoint(
        final PlayerColor playerColor,
        final Player movingPlayer,
        final int sourcePoint,
        final int dieValue
    ) {
        if (!MoveSupport.allCheckersEligibleForBearingOff(movingPlayer)) {
            return false;
        }
        if (!MoveSupport.isPointInHomeBoard(playerColor, sourcePoint)) {
            return false;
        }

        final int expectedDestination = calculateForwardDestination(playerColor, sourcePoint, dieValue);
        final int bearingOffTarget = MoveSupport.getBearingOffTarget(playerColor);
        if (expectedDestination == bearingOffTarget) {
            return true;
        }
        if (!isBeyondBearingOffTarget(playerColor, expectedDestination)) {
            return false;
        }
        return !hasCheckerFurtherFromBearingOff(playerColor, movingPlayer, sourcePoint);
    }

    private static boolean isBeyondBearingOffTarget(final PlayerColor playerColor, final int destinationPoint) {
        if (PlayerColor.WHITE.equals(playerColor)) {
            return destinationPoint > MoveSupport.getBearingOffTarget(playerColor);
        }
        return destinationPoint < MoveSupport.getBearingOffTarget(playerColor);
    }

    private static boolean hasCheckerFurtherFromBearingOff(
        final PlayerColor playerColor,
        final Player movingPlayer,
        final int sourcePoint
    ) {
        for (final CheckerLocation location : movingPlayer.getCheckerLocations()) {
            if (!location.isOnPoint()) {
                continue;
            }
            if (PlayerColor.WHITE.equals(playerColor) && location.getPointIdentifier() < sourcePoint) {
                return true;
            }
            if (PlayerColor.BLACK.equals(playerColor) && location.getPointIdentifier() > sourcePoint) {
                return true;
            }
        }
        return false;
    }

    private static int calculateForwardDestination(final PlayerColor playerColor, final int sourcePoint, final int dieValue) {
        return MoveSupport.calculateDestination(playerColor, sourcePoint, dieValue, MoveDirection.FORWARD);
    }

    private static PlayerColor getOpponentColor(final PlayerColor playerColor) {
        return MoveSupport.getOpponentColor(playerColor);
    }

    private static Player moveChecker(
        final Player player,
        final CheckerLocation source,
        final CheckerLocation destination
    ) {
        return MoveSupport.moveChecker(player, source, destination);
    }

    private static Player applyHitIfNeeded(final Player opponentPlayer, final CheckerLocation destination) {
        return MoveSupport.applyHitIfNeeded(opponentPlayer, destination);
    }

    private static GameState buildUpdatedState(
        final GameState gameState,
        final PlayerColor movingColor,
        final Player updatedMovingPlayer,
        final Player updatedOpponentPlayer
    ) {
        return MoveSupport.buildUpdatedState(gameState, movingColor, updatedMovingPlayer, updatedOpponentPlayer);
    }

    private static void validateDieValue(final int dieValue) {
        MoveSupport.validateDieValue(dieValue);
    }
}
