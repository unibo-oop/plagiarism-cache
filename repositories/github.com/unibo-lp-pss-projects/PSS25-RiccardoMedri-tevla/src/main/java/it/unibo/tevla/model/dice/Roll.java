package it.unibo.tevla.model.dice;

import java.util.Objects;

/**
 * Rappresenta il risultato di un lancio composto da due dadi a sei facce.
 */
public final class Roll {

    public static final int MIN_DIE_VALUE = 1;
    public static final int MAX_DIE_VALUE = 6;

    private static final String INVALID_DIE_VALUE_MESSAGE = "Il valore del dado deve essere compreso tra 1 e 6.";

    private final int firstValue;
    private final int secondValue;

    /**
     * Crea un lancio con esattamente due valori di dado.
     *
     * @param firstValue valore del primo dado, da 1 a 6
     * @param secondValue valore del secondo dado, da 1 a 6
     * @throws IllegalArgumentException se almeno un valore non appartiene all'intervallo valido
     */
    public Roll(final int firstValue, final int secondValue) {
        validateDieValue(firstValue);
        validateDieValue(secondValue);
        this.firstValue = firstValue;
        this.secondValue = secondValue;
    }

    public int getFirstValue() {
        return firstValue;
    }

    public int getSecondValue() {
        return secondValue;
    }

    public boolean isDouble() {
        return firstValue == secondValue;
    }

    @Override
    public boolean equals(final Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Roll roll)) {
            return false;
        }
        return firstValue == roll.firstValue && secondValue == roll.secondValue;
    }

    @Override
    public int hashCode() {
        return Objects.hash(firstValue, secondValue);
    }

    @Override
    public String toString() {
        return "Roll{firstValue=" + firstValue + ", secondValue=" + secondValue + "}";
    }

    private static void validateDieValue(final int value) {
        if (value < MIN_DIE_VALUE || value > MAX_DIE_VALUE) {
            throw new IllegalArgumentException(INVALID_DIE_VALUE_MESSAGE);
        }
    }
}
