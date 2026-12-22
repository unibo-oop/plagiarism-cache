package it.unibo.tevla.model.board;

import java.util.Objects;

/**
 * Identifica uno dei 24 punti del tavoliere di backgammon.
 */
public final class Point {

    public static final int FIRST_IDENTIFIER = 1;
    public static final int LAST_IDENTIFIER = 24;

    private static final String INVALID_IDENTIFIER_MESSAGE = "L'identificativo del punto deve essere compreso tra 1 e 24.";

    private final int identifier;

    /**
     * Crea un punto del tavoliere.
     *
     * @param identifier numero del punto, da 1 a 24
     * @throws IllegalArgumentException se l'identificativo non appartiene al tavoliere
     */
    public Point(final int identifier) {
        validateIdentifier(identifier);
        this.identifier = identifier;
    }

    /**
     * Valida l'identificativo di un punto del tavoliere.
     *
     * @param identifier numero del punto da validare
     * @throws IllegalArgumentException se l'identificativo non appartiene al tavoliere
     */
    public static void validateIdentifier(final int identifier) {
        if (identifier < FIRST_IDENTIFIER || identifier > LAST_IDENTIFIER) {
            throw new IllegalArgumentException(INVALID_IDENTIFIER_MESSAGE);
        }
    }

    public int getIdentifier() {
        return identifier;
    }

    @Override
    public boolean equals(final Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Point point)) {
            return false;
        }
        return identifier == point.identifier;
    }

    @Override
    public int hashCode() {
        return Objects.hash(identifier);
    }

    @Override
    public String toString() {
        return "Point{identifier=" + identifier + "}";
    }
}
