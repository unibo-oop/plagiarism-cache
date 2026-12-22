package it.unibo.tevla.model.board;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class PointTest {

    private static final int FIRST_POINT_IDENTIFIER = 1;
    private static final int LAST_POINT_IDENTIFIER = 24;

    @Test
    void pointShouldExposeItsIdentifier() {
        final Point point = new Point(FIRST_POINT_IDENTIFIER);

        final int identifier = point.getIdentifier();

        assertEquals(FIRST_POINT_IDENTIFIER, identifier);
    }

    @Test
    void pointShouldAcceptLastBoardIdentifier() {
        final Point point = new Point(LAST_POINT_IDENTIFIER);

        final int identifier = point.getIdentifier();

        assertEquals(LAST_POINT_IDENTIFIER, identifier);
    }

    @Test
    void pointShouldRejectIdentifierBeforeBoardStart() {
        final int invalidIdentifier = 0;

        final IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new Point(invalidIdentifier)
        );

        assertEquals("L'identificativo del punto deve essere compreso tra 1 e 24.", exception.getMessage());
    }

    @Test
    void pointShouldRejectIdentifierAfterBoardEnd() {
        final int invalidIdentifier = 25;

        final IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new Point(invalidIdentifier)
        );

        assertEquals("L'identificativo del punto deve essere compreso tra 1 e 24.", exception.getMessage());
    }

    @Test
    void pointsWithSameIdentifierShouldBeEqual() {
        final Point firstPoint = new Point(FIRST_POINT_IDENTIFIER);
        final Point samePoint = new Point(FIRST_POINT_IDENTIFIER);

        final boolean equal = firstPoint.equals(samePoint);

        assertEquals(true, equal);
    }
}
