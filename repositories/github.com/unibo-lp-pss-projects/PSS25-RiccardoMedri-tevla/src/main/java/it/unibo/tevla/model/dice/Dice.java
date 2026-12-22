package it.unibo.tevla.model.dice;

import java.util.Objects;
import java.util.random.RandomGenerator;

/**
 * Genera lanci validi di due dadi a sei facce.
 */
public final class Dice {

    private static final String NULL_RANDOM_GENERATOR_MESSAGE = "Il generatore casuale non deve essere nullo.";

    private final RandomGenerator randomGenerator;

    public Dice() {
        this(RandomGenerator.getDefault());
    }

    /**
     * Crea dadi usando il generatore casuale indicato.
     *
     * @param randomGenerator generatore casuale da usare per i lanci
     * @throws NullPointerException se il generatore casuale e' nullo
     */
    public Dice(final RandomGenerator randomGenerator) {
        this.randomGenerator = Objects.requireNonNull(randomGenerator, NULL_RANDOM_GENERATOR_MESSAGE);
    }

    public Roll roll() {
        final int firstValue = nextDieValue();
        final int secondValue = nextDieValue();
        return new Roll(firstValue, secondValue);
    }

    @Override
    public String toString() {
        return "Dice{randomGenerator=" + randomGenerator.getClass().getSimpleName() + "}";
    }

    private int nextDieValue() {
        return randomGenerator.nextInt(Roll.MIN_DIE_VALUE, Roll.MAX_DIE_VALUE + 1);
    }
}
