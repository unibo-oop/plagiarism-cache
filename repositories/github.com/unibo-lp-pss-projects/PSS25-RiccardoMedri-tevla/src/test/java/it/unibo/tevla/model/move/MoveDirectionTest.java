package it.unibo.tevla.model.move;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import org.junit.jupiter.api.Test;

class MoveDirectionTest {

    @Test
    void moveDirectionShouldExposeForwardAndBackwardValues() {
        final MoveDirection[] directions = MoveDirection.values();

        assertArrayEquals(new MoveDirection[] {MoveDirection.FORWARD, MoveDirection.BACKWARD}, directions);
    }
}