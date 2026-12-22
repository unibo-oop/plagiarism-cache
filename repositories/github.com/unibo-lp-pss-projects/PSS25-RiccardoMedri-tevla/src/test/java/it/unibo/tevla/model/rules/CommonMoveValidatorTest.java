package it.unibo.tevla.model.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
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

class CommonMoveValidatorTest {

    @Test
    void validatorShouldAllowOrdinaryForwardMovementForWhite() {
        final MoveValidator validator = new CommonMoveValidator();
        final GameState gameState = createGameState(
            PlayerColor.WHITE,
            playerWithLocations(PlayerColor.WHITE, CheckerLocation.onPoint(8)),
            playerWithLocations(PlayerColor.BLACK)
        );
        final Move move = forwardMove(PlayerColor.WHITE, 8, 11, 3);

        final boolean legal = validator.isMoveLegal(gameState, move);
        final GameState updatedState = validator.applyMove(gameState, move);

        assertTrue(legal);
        assertEquals(0, updatedState.getWhitePlayer().countCheckersOnPoint(8));
        assertEquals(1, updatedState.getWhitePlayer().countCheckersOnPoint(11));
    }

    @Test
    void validatorShouldAllowOrdinaryForwardMovementForBlack() {
        final MoveValidator validator = new CommonMoveValidator();
        final GameState gameState = createGameState(
            PlayerColor.BLACK,
            playerWithLocations(PlayerColor.WHITE),
            playerWithLocations(PlayerColor.BLACK, CheckerLocation.onPoint(20))
        );
        final Move move = forwardMove(PlayerColor.BLACK, 20, 16, 4);

        final boolean legal = validator.isMoveLegal(gameState, move);
        final GameState updatedState = validator.applyMove(gameState, move);

        assertTrue(legal);
        assertEquals(0, updatedState.getBlackPlayer().countCheckersOnPoint(20));
        assertEquals(1, updatedState.getBlackPlayer().countCheckersOnPoint(16));
    }

    @Test
    void validatorShouldAllowMoveToEmptyPoint() {
        final MoveValidator validator = new CommonMoveValidator();
        final GameState gameState = createGameState(
            PlayerColor.WHITE,
            playerWithLocations(PlayerColor.WHITE, CheckerLocation.onPoint(5)),
            playerWithLocations(PlayerColor.BLACK)
        );
        final Move move = forwardMove(PlayerColor.WHITE, 5, 7, 2);

        final GameState updatedState = validator.applyMove(gameState, move);

        assertEquals(1, updatedState.getWhitePlayer().countCheckersOnPoint(7));
        assertEquals(0, updatedState.getBlackPlayer().countCheckersOnPoint(7));
    }

    @Test
    void validatorShouldAllowStackingOnOwnPoint() {
        final MoveValidator validator = new CommonMoveValidator();
        final GameState gameState = createGameState(
            PlayerColor.WHITE,
            playerWithLocations(PlayerColor.WHITE, CheckerLocation.onPoint(6), CheckerLocation.onPoint(9)),
            playerWithLocations(PlayerColor.BLACK)
        );
        final Move move = forwardMove(PlayerColor.WHITE, 6, 9, 3);

        final GameState updatedState = validator.applyMove(gameState, move);

        assertEquals(2, updatedState.getWhitePlayer().countCheckersOnPoint(9));
    }

    @Test
    void validatorShouldRejectDestinationBlockedByTwoOpposingCheckers() {
        final MoveValidator validator = new CommonMoveValidator();
        final GameState gameState = createGameState(
            PlayerColor.WHITE,
            playerWithLocations(PlayerColor.WHITE, CheckerLocation.onPoint(6)),
            playerWithLocations(PlayerColor.BLACK, CheckerLocation.onPoint(9), CheckerLocation.onPoint(9))
        );
        final Move move = forwardMove(PlayerColor.WHITE, 6, 9, 3);

        final boolean legal = validator.isMoveLegal(gameState, move);

        assertFalse(legal);
    }

    @Test
    void validatorShouldHitSingleOpposingBlot() {
        final MoveValidator validator = new CommonMoveValidator();
        final GameState gameState = createGameState(
            PlayerColor.WHITE,
            playerWithLocations(PlayerColor.WHITE, CheckerLocation.onPoint(6)),
            playerWithLocations(PlayerColor.BLACK, CheckerLocation.onPoint(9))
        );
        final Move move = forwardMove(PlayerColor.WHITE, 6, 9, 3);

        final GameState updatedState = validator.applyMove(gameState, move);

        assertEquals(1, updatedState.getWhitePlayer().countCheckersOnPoint(9));
        assertEquals(0, updatedState.getBlackPlayer().countCheckersOnPoint(9));
        assertEquals(1, updatedState.getBlackPlayer().countCheckersByKind(CheckerLocation.Kind.BAR));
    }

    @Test
    void validatorShouldLeaveStateUnchangedAfterIllegalMove() {
        final MoveValidator validator = new CommonMoveValidator();
        final GameState gameState = createGameState(
            PlayerColor.WHITE,
            playerWithLocations(PlayerColor.WHITE, CheckerLocation.onPoint(6)),
            playerWithLocations(PlayerColor.BLACK, CheckerLocation.onPoint(9), CheckerLocation.onPoint(9))
        );
        final Move move = forwardMove(PlayerColor.WHITE, 6, 9, 3);

        final IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> validator.applyMove(gameState, move)
        );

        assertEquals("La mossa non e' legale nello stato corrente.", exception.getMessage());
        assertEquals(1, gameState.getWhitePlayer().countCheckersOnPoint(6));
        assertEquals(0, gameState.getWhitePlayer().countCheckersOnPoint(9));
        assertEquals(2, gameState.getBlackPlayer().countCheckersOnPoint(9));
        assertEquals(0, gameState.getBlackPlayer().countCheckersByKind(CheckerLocation.Kind.BAR));
    }

    @Test
    void validatorShouldReportWhenAtLeastOneLegalMoveExistsForDieValue() {
        final MoveValidator validator = new CommonMoveValidator();
        final GameState gameState = createGameState(
            PlayerColor.WHITE,
            playerWithLocations(PlayerColor.WHITE, CheckerLocation.onPoint(6)),
            playerWithLocations(PlayerColor.BLACK)
        );

        final boolean hasLegalMove = validator.hasAnyLegalMove(gameState, 3);

        assertTrue(hasLegalMove);
    }

    @Test
    void validatorShouldReportNoLegalMoveWhenAllDestinationsAreBlockedForDieValue() {
        final MoveValidator validator = new CommonMoveValidator();
        final GameState gameState = createGameState(
            PlayerColor.WHITE,
            playerWithLocations(PlayerColor.WHITE, CheckerLocation.onPoint(6)),
            playerWithLocations(PlayerColor.BLACK, CheckerLocation.onPoint(9), CheckerLocation.onPoint(9))
        );

        final boolean hasLegalMove = validator.hasAnyLegalMove(gameState, 3);

        assertFalse(hasLegalMove);
    }

    @Test
    void validatorShouldRequireBarReEntryBeforeOrdinaryMove() {
        final MoveValidator validator = new CommonMoveValidator();
        final GameState gameState = createGameState(
            PlayerColor.WHITE,
            playerWithLocations(PlayerColor.WHITE, CheckerLocation.onBar(), CheckerLocation.onPoint(6)),
            playerWithLocations(PlayerColor.BLACK)
        );
        final Move move = forwardMove(PlayerColor.WHITE, 6, 9, 3);

        final boolean legal = validator.isMoveLegal(gameState, move);

        assertFalse(legal);
    }

    @Test
    void validatorShouldAllowWhiteBarEntry() {
        final MoveValidator validator = new CommonMoveValidator();
        final GameState gameState = createGameState(
            PlayerColor.WHITE,
            playerWithLocations(PlayerColor.WHITE, CheckerLocation.onBar()),
            playerWithLocations(PlayerColor.BLACK)
        );
        final Move move = barEntryMove(PlayerColor.WHITE, 3, 3);

        final GameState updatedState = validator.applyMove(gameState, move);

        assertEquals(0, updatedState.getWhitePlayer().countCheckersByKind(CheckerLocation.Kind.BAR));
        assertEquals(1, updatedState.getWhitePlayer().countCheckersOnPoint(3));
    }

    @Test
    void validatorShouldAllowBlackBarEntry() {
        final MoveValidator validator = new CommonMoveValidator();
        final GameState gameState = createGameState(
            PlayerColor.BLACK,
            playerWithLocations(PlayerColor.WHITE),
            playerWithLocations(PlayerColor.BLACK, CheckerLocation.onBar())
        );
        final Move move = barEntryMove(PlayerColor.BLACK, 22, 3);

        final GameState updatedState = validator.applyMove(gameState, move);

        assertEquals(0, updatedState.getBlackPlayer().countCheckersByKind(CheckerLocation.Kind.BAR));
        assertEquals(1, updatedState.getBlackPlayer().countCheckersOnPoint(22));
    }

    @Test
    void validatorShouldHitOnBarEntry() {
        final MoveValidator validator = new CommonMoveValidator();
        final GameState gameState = createGameState(
            PlayerColor.WHITE,
            playerWithLocations(PlayerColor.WHITE, CheckerLocation.onBar()),
            playerWithLocations(PlayerColor.BLACK, CheckerLocation.onPoint(3))
        );
        final Move move = barEntryMove(PlayerColor.WHITE, 3, 3);

        final GameState updatedState = validator.applyMove(gameState, move);

        assertEquals(1, updatedState.getWhitePlayer().countCheckersOnPoint(3));
        assertEquals(0, updatedState.getBlackPlayer().countCheckersOnPoint(3));
        assertEquals(1, updatedState.getBlackPlayer().countCheckersByKind(CheckerLocation.Kind.BAR));
    }

    @Test
    void validatorShouldRejectBlockedBarEntry() {
        final MoveValidator validator = new CommonMoveValidator();
        final GameState gameState = createGameState(
            PlayerColor.WHITE,
            playerWithLocations(PlayerColor.WHITE, CheckerLocation.onBar()),
            playerWithLocations(PlayerColor.BLACK, CheckerLocation.onPoint(3), CheckerLocation.onPoint(3))
        );
        final Move move = barEntryMove(PlayerColor.WHITE, 3, 3);

        final boolean legal = validator.isMoveLegal(gameState, move);

        assertFalse(legal);
    }

    @Test
    void validatorShouldAllowBearingOff() {
        final MoveValidator validator = new CommonMoveValidator();
        final GameState gameState = createGameState(
            PlayerColor.WHITE,
            playerWithPointGroups(PlayerColor.WHITE, 24, 1, 19, 14),
            playerWithLocations(PlayerColor.BLACK)
        );
        final Move move = bearOffMove(PlayerColor.WHITE, 24, 1);

        final GameState updatedState = validator.applyMove(gameState, move);

        assertEquals(1, updatedState.getWhitePlayer().countCheckersByKind(CheckerLocation.Kind.BORNE_OFF));
        assertEquals(0, updatedState.getWhitePlayer().countCheckersOnPoint(24));
    }

    @Test
    void validatorShouldAllowWhiteBearingOffWithHigherDieFromFurthestChecker() {
        final MoveValidator validator = new CommonMoveValidator();
        final GameState gameState = createGameState(
            PlayerColor.WHITE,
            playerWithPointGroups(PlayerColor.WHITE, 23, 2, 24, 13),
            playerWithLocations(PlayerColor.BLACK)
        );
        final Move move = bearOffMove(PlayerColor.WHITE, 23, 3);

        final GameState updatedState = validator.applyMove(gameState, move);

        assertEquals(1, updatedState.getWhitePlayer().countCheckersByKind(CheckerLocation.Kind.BORNE_OFF));
        assertEquals(1, updatedState.getWhitePlayer().countCheckersOnPoint(23));
    }

    @Test
    void validatorShouldRejectWhiteOvershootBearingOffWhenCheckerIsFurtherAway() {
        final MoveValidator validator = new CommonMoveValidator();
        final GameState gameState = createGameState(
            PlayerColor.WHITE,
            playerWithPointGroups(PlayerColor.WHITE, 22, 1, 23, 1, 24, 13),
            playerWithLocations(PlayerColor.BLACK)
        );
        final Move move = bearOffMove(PlayerColor.WHITE, 23, 3);

        final boolean legal = validator.isMoveLegal(gameState, move);

        assertFalse(legal);
    }

    @Test
    void validatorShouldAllowBlackBearingOffWithHigherDieFromFurthestChecker() {
        final MoveValidator validator = new CommonMoveValidator();
        final GameState gameState = createGameState(
            PlayerColor.BLACK,
            playerWithLocations(PlayerColor.WHITE),
            playerWithPointGroups(PlayerColor.BLACK, 2, 2, 1, 13)
        );
        final Move move = bearOffMove(PlayerColor.BLACK, 2, 3);

        final GameState updatedState = validator.applyMove(gameState, move);

        assertEquals(1, updatedState.getBlackPlayer().countCheckersByKind(CheckerLocation.Kind.BORNE_OFF));
        assertEquals(1, updatedState.getBlackPlayer().countCheckersOnPoint(2));
    }

    @Test
    void validatorShouldReportOvershootBearingOffAvailability() {
        final MoveValidator validator = new CommonMoveValidator();
        final GameState gameState = createGameState(
            PlayerColor.WHITE,
            playerWithPointGroups(PlayerColor.WHITE, 23, 2, 24, 13),
            playerWithLocations(PlayerColor.BLACK)
        );

        final boolean hasLegalMove = validator.hasAnyLegalMove(gameState, 3);

        assertTrue(hasLegalMove);
    }

    @Test
    void validatorShouldRejectBearingOffWithCheckerOutsideHomeBoard() {
        final MoveValidator validator = new CommonMoveValidator();
        final GameState gameState = createGameState(
            PlayerColor.WHITE,
            playerWithPointGroups(PlayerColor.WHITE, 24, 1, 18, 1, 19, 13),
            playerWithLocations(PlayerColor.BLACK)
        );
        final Move move = bearOffMove(PlayerColor.WHITE, 24, 1);

        final boolean legal = validator.isMoveLegal(gameState, move);

        assertFalse(legal);
    }

    @Test
    void validatorShouldRejectBearingOffWithCheckerOnBar() {
        final MoveValidator validator = new CommonMoveValidator();
        final GameState gameState = createGameState(
            PlayerColor.WHITE,
            playerWithLocationAndPointGroups(
                PlayerColor.WHITE,
                CheckerLocation.onBar(),
                24, 1,
                19, 13
            ),
            playerWithLocations(PlayerColor.BLACK)
        );
        final Move move = bearOffMove(PlayerColor.WHITE, 24, 1);

        final boolean legal = validator.isMoveLegal(gameState, move);

        assertFalse(legal);
    }

    @Test
    void validatorShouldRejectBearingOffWithOutsideBoardCheckerRemaining() {
        final MoveValidator validator = new CommonMoveValidator();
        final GameState gameState = createGameState(
            PlayerColor.WHITE,
            playerWithLocationAndPointGroups(
                PlayerColor.WHITE,
                CheckerLocation.outsideBoard(),
                24, 1,
                19, 13
            ),
            playerWithLocations(PlayerColor.BLACK)
        );
        final Move move = bearOffMove(PlayerColor.WHITE, 24, 1);

        final boolean legal = validator.isMoveLegal(gameState, move);

        assertFalse(legal);
    }

    private static GameState createGameState(
        final PlayerColor currentPlayer,
        final Player whitePlayer,
        final Player blackPlayer
    ) {
        return new GameState(
            whitePlayer,
            blackPlayer,
            currentPlayer,
            GamePhase.PLAYING_REGULAR_MOVES,
            new Roll(3, 5),
            2,
            null
        );
    }

    private static Move forwardMove(
        final PlayerColor playerColor,
        final int sourcePoint,
        final int destinationPoint,
        final int dieValue
    ) {
        return new Move(
            playerColor,
            CheckerLocation.onPoint(sourcePoint),
            CheckerLocation.onPoint(destinationPoint),
            dieValue,
            MoveDirection.FORWARD
        );
    }

    private static Move bearOffMove(final PlayerColor playerColor, final int sourcePoint, final int dieValue) {
        return new Move(
            playerColor,
            CheckerLocation.onPoint(sourcePoint),
            CheckerLocation.borneOff(),
            dieValue,
            MoveDirection.FORWARD
        );
    }

    private static Move barEntryMove(final PlayerColor playerColor, final int destinationPoint, final int dieValue) {
        return new Move(
            playerColor,
            CheckerLocation.onBar(),
            CheckerLocation.onPoint(destinationPoint),
            dieValue,
            MoveDirection.FORWARD
        );
    }

    private static Player playerWithPoints(final PlayerColor color, final int... occupiedPoints) {
        final java.util.List<CheckerLocation> locations = new java.util.ArrayList<>();
        for (final int point : occupiedPoints) {
            locations.add(CheckerLocation.onPoint(point));
        }
        return playerWithLocations(color, locations.toArray(CheckerLocation[]::new));
    }

    private static Player playerWithPointGroups(final PlayerColor color, final int... pointCountPairs) {
        final java.util.List<CheckerLocation> locations = new java.util.ArrayList<>();
        addPointGroups(locations, pointCountPairs);
        return playerWithLocations(color, locations.toArray(CheckerLocation[]::new));
    }

    private static Player playerWithLocationAndPointGroups(
        final PlayerColor color,
        final CheckerLocation location,
        final int... pointCountPairs
    ) {
        final java.util.List<CheckerLocation> locations = new java.util.ArrayList<>();
        locations.add(location);
        addPointGroups(locations, pointCountPairs);
        return playerWithLocations(color, locations.toArray(CheckerLocation[]::new));
    }

    private static void addPointGroups(
        final java.util.List<CheckerLocation> locations,
        final int... pointCountPairs
    ) {
        if (pointCountPairs.length % 2 != 0) {
            throw new IllegalArgumentException("I punti del test devono essere indicati come coppie punto/conteggio.");
        }
        for (int index = 0; index < pointCountPairs.length; index += 2) {
            final int point = pointCountPairs[index];
            final int count = pointCountPairs[index + 1];
            for (int checker = 0; checker < count; checker++) {
                locations.add(CheckerLocation.onPoint(point));
            }
        }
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
