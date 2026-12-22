package it.unibo.tevla.model.player;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class PlayerTest {

    private static final int CHECKER_COUNT = 15;
    private static final int WHITE_DIRECTION = 1;
    private static final int BLACK_DIRECTION = -1;
    private static final int ENTRY_POINT = 1;

    @Test
    void playerShouldExposeColorAndMovementDirection() {
        final Player player = Player.withAllCheckersOutside(PlayerColor.WHITE);

        final PlayerColor color = player.getColor();
        final int movementDirection = player.getMovementDirection();

        assertEquals(PlayerColor.WHITE, color);
        assertEquals(WHITE_DIRECTION, movementDirection);
    }

    @Test
    void whiteAndBlackDirectionsShouldBeOpposite() {
        final int whiteDirection = PlayerColor.WHITE.getMovementDirection();
        final int blackDirection = PlayerColor.BLACK.getMovementDirection();

        final int directionSum = whiteDirection + blackDirection;

        assertEquals(WHITE_DIRECTION, whiteDirection);
        assertEquals(BLACK_DIRECTION, blackDirection);
        assertEquals(0, directionSum);
    }

    @Test
    void playerShouldOwnExactlyFifteenCheckers() {
        final Player player = Player.withAllCheckersOutside(PlayerColor.BLACK);

        final int checkerCount = player.getCheckerLocations().size();

        assertEquals(CHECKER_COUNT, checkerCount);
    }

    @Test
    void playerShouldRejectInvalidCheckerCount() {
        final List<CheckerLocation> locations = new ArrayList<>();
        for (int count = 0; count < CHECKER_COUNT - 1; count++) {
            locations.add(CheckerLocation.outsideBoard());
        }

        final IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new Player(PlayerColor.WHITE, locations)
        );

        assertEquals("Un giocatore deve possedere esattamente 15 pedine.", exception.getMessage());
    }

    @Test
    void checkerLocationShouldRepresentPointPosition() {
        final CheckerLocation location = CheckerLocation.onPoint(ENTRY_POINT);

        final boolean onPoint = location.isOnPoint();
        final int pointIdentifier = location.getPointIdentifier();

        assertEquals(true, onPoint);
        assertEquals(ENTRY_POINT, pointIdentifier);
    }

    @Test
    void checkerLocationShouldRepresentOutsideBoardPosition() {
        final CheckerLocation location = CheckerLocation.outsideBoard();

        final CheckerLocation.Kind kind = location.getKind();

        assertEquals(CheckerLocation.Kind.OUTSIDE_BOARD, kind);
    }

    @Test
    void checkerLocationShouldRepresentBarPosition() {
        final CheckerLocation location = CheckerLocation.onBar();

        final CheckerLocation.Kind kind = location.getKind();

        assertEquals(CheckerLocation.Kind.BAR, kind);
    }

    @Test
    void checkerLocationShouldRepresentBorneOffPosition() {
        final CheckerLocation location = CheckerLocation.borneOff();

        final CheckerLocation.Kind kind = location.getKind();

        assertEquals(CheckerLocation.Kind.BORNE_OFF, kind);
    }

    @Test
    void checkerLocationShouldRejectPointLookupWhenNotOnPoint() {
        final CheckerLocation location = CheckerLocation.outsideBoard();

        final IllegalStateException exception = assertThrows(IllegalStateException.class, location::getPointIdentifier);

        assertEquals("Solo le pedine su un punto hanno un identificativo di punto.", exception.getMessage());
    }

    @Test
    void playerShouldCountLocationsInInitialTevlaLikeRepresentation() {
        final List<CheckerLocation> locations = new ArrayList<>();
        locations.add(CheckerLocation.onPoint(ENTRY_POINT));
        locations.add(CheckerLocation.onPoint(ENTRY_POINT));
        for (int count = 0; count < CHECKER_COUNT - 2; count++) {
            locations.add(CheckerLocation.outsideBoard());
        }
        final Player player = new Player(PlayerColor.WHITE, locations);

        final int checkersOnPoint = player.countCheckersOnPoint(ENTRY_POINT);
        final int checkersOutside = player.countCheckersByKind(CheckerLocation.Kind.OUTSIDE_BOARD);
        final int checkersOnBar = player.countCheckersByKind(CheckerLocation.Kind.BAR);
        final int checkersBorneOff = player.countCheckersByKind(CheckerLocation.Kind.BORNE_OFF);

        assertEquals(2, checkersOnPoint);
        assertEquals(13, checkersOutside);
        assertEquals(0, checkersOnBar);
        assertEquals(0, checkersBorneOff);
    }

    @Test
    void playerWithCheckerMovedShouldReturnNewPlayerMovingExactlyOneChecker() {
        final List<CheckerLocation> locations = new ArrayList<>();
        locations.add(CheckerLocation.onPoint(ENTRY_POINT));
        locations.add(CheckerLocation.onPoint(ENTRY_POINT));
        for (int count = 0; count < CHECKER_COUNT - 2; count++) {
            locations.add(CheckerLocation.outsideBoard());
        }
        final Player player = new Player(PlayerColor.WHITE, locations);

        final Player updatedPlayer = player.withCheckerMoved(
            CheckerLocation.onPoint(ENTRY_POINT),
            CheckerLocation.onPoint(3)
        );

        assertNotSame(player, updatedPlayer);
        assertEquals(PlayerColor.WHITE, updatedPlayer.getColor());
        assertEquals(CHECKER_COUNT, updatedPlayer.getCheckerLocations().size());
        assertEquals(2, player.countCheckersOnPoint(ENTRY_POINT));
        assertEquals(1, updatedPlayer.countCheckersOnPoint(ENTRY_POINT));
        assertEquals(1, updatedPlayer.countCheckersOnPoint(3));
        assertEquals(13, updatedPlayer.countCheckersByKind(CheckerLocation.Kind.OUTSIDE_BOARD));
    }

    @Test
    void playerWithCheckerMovedShouldThrowWhenSourceIsMissing() {
        final Player player = Player.withAllCheckersOutside(PlayerColor.WHITE);

        final IllegalStateException exception = assertThrows(
            IllegalStateException.class,
            () -> player.withCheckerMoved(CheckerLocation.onPoint(ENTRY_POINT), CheckerLocation.onPoint(3))
        );

        assertEquals("La pedina da spostare non e' presente nella posizione indicata.", exception.getMessage());
    }
}
