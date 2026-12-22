package it.unibo.tevla.model.rules;

import it.unibo.tevla.model.board.Point;
import it.unibo.tevla.model.dice.Roll;
import it.unibo.tevla.model.game.GameState;
import it.unibo.tevla.model.move.MoveGeometry;
import it.unibo.tevla.model.move.MoveDirection;
import it.unibo.tevla.model.player.CheckerLocation;
import it.unibo.tevla.model.player.Player;
import it.unibo.tevla.model.player.PlayerColor;

final class MoveSupport {

    private static final int BLOCKING_CHECKER_COUNT = 2;
    private static final int BLOT_CHECKER_COUNT = 1;
    private static final int WHITE_HOME_START = 19;
    private static final int BLACK_HOME_END = 6;
    private static final int WHITE_BEARING_OFF_TARGET = Point.LAST_IDENTIFIER + 1;
    private static final int BLACK_BEARING_OFF_TARGET = Point.FIRST_IDENTIFIER - 1;

    private MoveSupport() {
    }

    static int calculateDestination(
        final PlayerColor playerColor,
        final int sourcePoint,
        final int dieValue,
        final MoveDirection direction
    ) {
        return MoveGeometry.calculateDestination(playerColor, sourcePoint, dieValue, direction);
    }

    static int clampBackwardDestination(final PlayerColor playerColor, final int destinationPoint) {
        return MoveGeometry.clampBackwardDestination(playerColor, destinationPoint);
    }

    static boolean isBlockedDestination(final Player opponentPlayer, final int destinationPoint) {
        return opponentPlayer.countCheckersOnPoint(destinationPoint) >= BLOCKING_CHECKER_COUNT;
    }

    static boolean isBoardPoint(final int pointIdentifier) {
        return MoveGeometry.isBoardPoint(pointIdentifier);
    }

    static int getBarEntryPoint(final PlayerColor playerColor, final int dieValue) {
        return MoveGeometry.entryPoint(playerColor, dieValue);
    }

    static int getBarEntrySource(final PlayerColor playerColor) {
        return MoveGeometry.barEntrySource(playerColor);
    }

    static boolean allCheckersEligibleForBearingOff(final Player player) {
        for (final CheckerLocation location : player.getCheckerLocations()) {
            if (CheckerLocation.Kind.BAR.equals(location.getKind())) {
                return false;
            }
            if (CheckerLocation.Kind.OUTSIDE_BOARD.equals(location.getKind())) {
                return false;
            }
            if (location.isOnPoint() && !isPointInHomeBoard(player.getColor(), location.getPointIdentifier())) {
                return false;
            }
        }
        return true;
    }

    static boolean isPointInHomeBoard(final PlayerColor playerColor, final int pointIdentifier) {
        if (PlayerColor.WHITE.equals(playerColor)) {
            return pointIdentifier >= WHITE_HOME_START && pointIdentifier <= Point.LAST_IDENTIFIER;
        }
        return pointIdentifier >= Point.FIRST_IDENTIFIER && pointIdentifier <= BLACK_HOME_END;
    }

    static int getBearingOffTarget(final PlayerColor playerColor) {
        if (PlayerColor.WHITE.equals(playerColor)) {
            return WHITE_BEARING_OFF_TARGET;
        }
        return BLACK_BEARING_OFF_TARGET;
    }

    static PlayerColor getOpponentColor(final PlayerColor playerColor) {
        if (PlayerColor.WHITE.equals(playerColor)) {
            return PlayerColor.BLACK;
        }
        return PlayerColor.WHITE;
    }

    static Player moveChecker(
        final Player player,
        final CheckerLocation source,
        final CheckerLocation destination
    ) {
        return player.withCheckerMoved(source, destination);
    }

    static Player applyHitIfNeeded(final Player opponentPlayer, final CheckerLocation destination) {
        if (!destination.isOnPoint()) {
            return opponentPlayer;
        }
        if (opponentPlayer.countCheckersOnPoint(destination.getPointIdentifier()) != BLOT_CHECKER_COUNT) {
            return opponentPlayer;
        }
        return opponentPlayer.withCheckerMoved(destination, CheckerLocation.onBar());
    }

    static GameState buildUpdatedState(
        final GameState gameState,
        final PlayerColor movingColor,
        final Player updatedMovingPlayer,
        final Player updatedOpponentPlayer
    ) {
        if (PlayerColor.WHITE.equals(movingColor)) {
            return gameState.withPlayers(updatedMovingPlayer, updatedOpponentPlayer);
        }
        return gameState.withPlayers(updatedOpponentPlayer, updatedMovingPlayer);
    }

    static void validateDieValue(final int dieValue) {
        if (dieValue < Roll.MIN_DIE_VALUE || dieValue > Roll.MAX_DIE_VALUE) {
            throw new IllegalArgumentException("Il valore del dado deve essere compreso tra 1 e 6.");
        }
    }
}
