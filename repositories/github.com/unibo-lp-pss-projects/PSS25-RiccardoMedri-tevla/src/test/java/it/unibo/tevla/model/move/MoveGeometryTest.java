package it.unibo.tevla.model.move;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unibo.tevla.model.player.PlayerColor;
import org.junit.jupiter.api.Test;

class MoveGeometryTest {

    @Test
    void destinationShouldRespectPlayerColorAndMoveDirection() {
        assertEquals(11, MoveGeometry.calculateDestination(PlayerColor.WHITE, 8, 3, MoveDirection.FORWARD));
        assertEquals(16, MoveGeometry.calculateDestination(PlayerColor.BLACK, 20, 4, MoveDirection.FORWARD));
        assertEquals(5, MoveGeometry.calculateDestination(PlayerColor.WHITE, 8, 3, MoveDirection.BACKWARD));
        assertEquals(24, MoveGeometry.calculateDestination(PlayerColor.BLACK, 20, 4, MoveDirection.BACKWARD));
    }

    @Test
    void entryPointShouldMapDiceToPlayerEntryQuadrant() {
        assertEquals(3, MoveGeometry.entryPoint(PlayerColor.WHITE, 3));
        assertEquals(22, MoveGeometry.entryPoint(PlayerColor.BLACK, 3));
    }

    @Test
    void backwardClampShouldStopAtPlayerStartingPoint() {
        assertEquals(1, MoveGeometry.clampBackwardDestination(PlayerColor.WHITE, -2));
        assertEquals(24, MoveGeometry.clampBackwardDestination(PlayerColor.BLACK, 28));
    }

    @Test
    void boardPointShouldAcceptOnlyBoardIdentifiers() {
        assertFalse(MoveGeometry.isBoardPoint(0));
        assertTrue(MoveGeometry.isBoardPoint(1));
        assertTrue(MoveGeometry.isBoardPoint(24));
        assertFalse(MoveGeometry.isBoardPoint(25));
    }
}
