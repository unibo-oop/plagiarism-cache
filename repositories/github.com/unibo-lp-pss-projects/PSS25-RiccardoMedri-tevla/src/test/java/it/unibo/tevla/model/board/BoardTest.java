package it.unibo.tevla.model.board;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

class BoardTest {

    private static final int POINT_COUNT = 24;
    private static final int FIRST_POINT_IDENTIFIER = 1;
    private static final int LAST_POINT_IDENTIFIER = 24;

    @Test
    void boardShouldContainExactlyTwentyFourPoints() {
        final Board board = new Board();

        final int points = board.getPoints().size();

        assertEquals(POINT_COUNT, points);
    }

    @Test
    void boardShouldContainIdentifiablePointsFromOneToTwentyFour() {
        final Board board = new Board();

        final List<Point> points = board.getPoints();

        for (int index = 0; index < POINT_COUNT; index++) {
            final int expectedIdentifier = index + 1;
            assertEquals(expectedIdentifier, points.get(index).getIdentifier());
        }
    }

    @Test
    void boardShouldRetrievePointByIdentifier() {
        final Board board = new Board();

        final Point point = board.getPoint(LAST_POINT_IDENTIFIER);

        assertEquals(LAST_POINT_IDENTIFIER, point.getIdentifier());
    }

    @Test
    void boardShouldRejectInvalidPointLookup() {
        final Board board = new Board();
        final int invalidIdentifier = 0;

        final IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> board.getPoint(invalidIdentifier)
        );

        assertEquals("L'identificativo del punto deve essere compreso tra 1 e 24.", exception.getMessage());
    }

    @Test
    void boardShouldProtectPointCollectionFromExternalModification() {
        final Board board = new Board();
        final List<Point> points = board.getPoints();

        assertThrows(UnsupportedOperationException.class, () -> points.add(new Point(FIRST_POINT_IDENTIFIER)));
        assertNotSame(points, board.getPoints());
    }
}
