package it.unibo.tevla.model.dice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Random;

import org.junit.jupiter.api.Test;

class DiceTest {

    private static final int MIN_DIE_VALUE = 1;
    private static final int MAX_DIE_VALUE = 6;
    private static final int SAMPLE_SIZE = 100;
    private static final long SEED = 123L;

    @Test
    void diceShouldProduceRollsWithValidValues() {
        final Dice dice = new Dice(new Random(SEED));

        for (int count = 0; count < SAMPLE_SIZE; count++) {
            final Roll roll = dice.roll();

            assertValidDieValue(roll.getFirstValue());
            assertValidDieValue(roll.getSecondValue());
        }
    }

    @Test
    void diceWithSameSeedShouldProduceSameFirstRoll() {
        final Dice firstDice = new Dice(new Random(SEED));
        final Dice secondDice = new Dice(new Random(SEED));

        final Roll firstRoll = firstDice.roll();
        final Roll secondRoll = secondDice.roll();

        assertEquals(firstRoll, secondRoll);
    }

    @Test
    void diceShouldRejectMissingRandomGenerator() {
        final NullPointerException exception = assertThrows(NullPointerException.class, () -> new Dice(null));

        assertEquals("Il generatore casuale non deve essere nullo.", exception.getMessage());
    }

    @Test
    void diceDefaultConstructorShouldCreateUsableDice() {
        final Dice dice = new Dice();

        final Roll roll = dice.roll();

        assertNotNull(roll);
    }

    private static void assertValidDieValue(final int value) {
        final boolean inRange = value >= MIN_DIE_VALUE && value <= MAX_DIE_VALUE;

        assertEquals(true, inRange);
    }
}
