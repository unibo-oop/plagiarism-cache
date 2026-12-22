package it.unibo.tevla.model.dice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RollTest {

    private static final int MIN_DIE_VALUE = 1;
    private static final int MAX_DIE_VALUE = 6;

    @Test
    void rollShouldExposeExactlyTwoDieValues() {
        final Roll roll = new Roll(MIN_DIE_VALUE, MAX_DIE_VALUE);

        final int firstValue = roll.getFirstValue();
        final int secondValue = roll.getSecondValue();

        assertEquals(MIN_DIE_VALUE, firstValue);
        assertEquals(MAX_DIE_VALUE, secondValue);
    }

    @Test
    void rollShouldRejectFirstValueBelowDieRange() {
        final int invalidValue = 0;

        final IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new Roll(invalidValue, MIN_DIE_VALUE)
        );

        assertEquals("Il valore del dado deve essere compreso tra 1 e 6.", exception.getMessage());
    }

    @Test
    void rollShouldRejectFirstValueAboveDieRange() {
        final int invalidValue = 7;

        final IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new Roll(invalidValue, MIN_DIE_VALUE)
        );

        assertEquals("Il valore del dado deve essere compreso tra 1 e 6.", exception.getMessage());
    }

    @Test
    void rollShouldRejectSecondValueBelowDieRange() {
        final int invalidValue = 0;

        final IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new Roll(MIN_DIE_VALUE, invalidValue)
        );

        assertEquals("Il valore del dado deve essere compreso tra 1 e 6.", exception.getMessage());
    }

    @Test
    void rollShouldRejectSecondValueAboveDieRange() {
        final int invalidValue = 7;

        final IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new Roll(MIN_DIE_VALUE, invalidValue)
        );

        assertEquals("Il valore del dado deve essere compreso tra 1 e 6.", exception.getMessage());
    }

    @Test
    void rollShouldIdentifyDoubleValues() {
        final Roll roll = new Roll(MAX_DIE_VALUE, MAX_DIE_VALUE);

        final boolean isDouble = roll.isDouble();

        assertTrue(isDouble);
    }

    @Test
    void rollShouldIdentifyNonDoubleValues() {
        final Roll roll = new Roll(MIN_DIE_VALUE, MAX_DIE_VALUE);

        final boolean isDouble = roll.isDouble();

        assertFalse(isDouble);
    }
}
