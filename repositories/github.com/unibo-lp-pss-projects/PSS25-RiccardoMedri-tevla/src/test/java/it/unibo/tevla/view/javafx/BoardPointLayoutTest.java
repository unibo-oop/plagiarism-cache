package it.unibo.tevla.view.javafx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

class BoardPointLayoutTest {

    @Test
    void topRowShouldShowPointOneOnTopRight() {
        final List<Integer> topRow = BoardPointLayout.topRowPoints();

        assertEquals(List.of(12, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1), topRow);
        assertEquals(1, topRow.get(topRow.size() - 1));
    }

    @Test
    void bottomRowShouldShowPointTwentyFourOnBottomRight() {
        final List<Integer> bottomRow = BoardPointLayout.bottomRowPoints();

        assertEquals(List.of(13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24), bottomRow);
        assertEquals(24, bottomRow.get(bottomRow.size() - 1));
    }

    @Test
    void visualLayoutShouldContainEveryPointExactlyOnce() {
        final Set<Integer> visiblePoints = new HashSet<>();

        visiblePoints.addAll(BoardPointLayout.topRowPoints());
        visiblePoints.addAll(BoardPointLayout.bottomRowPoints());

        assertEquals(24, visiblePoints.size());
        for (int pointIdentifier = 1; pointIdentifier <= 24; pointIdentifier++) {
            assertTrue(visiblePoints.contains(pointIdentifier));
        }
    }

    @Test
    void oddPointsShouldUseLightColourAndEvenPointsShouldUseDarkColour() {
        assertTrue(BoardPointLayout.isLightPoint(1));
        assertFalse(BoardPointLayout.isLightPoint(2));
        assertTrue(BoardPointLayout.isLightPoint(3));
        assertFalse(BoardPointLayout.isLightPoint(24));
    }

    @Test
    void pointColourShouldRejectInvalidPointIdentifiers() {
        assertThrows(IllegalArgumentException.class, () -> BoardPointLayout.isLightPoint(0));
        assertThrows(IllegalArgumentException.class, () -> BoardPointLayout.isLightPoint(25));
    }
}
