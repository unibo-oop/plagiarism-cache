package it.unibo.tevla.model.player;

import it.unibo.tevla.model.board.Point;

import java.util.Objects;

/**
 * Descrive dove si trova una pedina posseduta da un giocatore.
 */
public final class CheckerLocation {

    private static final int NO_POINT_IDENTIFIER = 0;
    private static final String MISSING_POINT_MESSAGE = "Solo le pedine su un punto hanno un identificativo di punto.";

    private final Kind kind;
    private final int pointIdentifier;

    private CheckerLocation(final Kind kind, final int pointIdentifier) {
        this.kind = Objects.requireNonNull(kind, "Il tipo di posizione della pedina non deve essere nullo.");
        this.pointIdentifier = pointIdentifier;
    }

    /**
     * Crea una posizione su un punto del tavoliere.
     *
     * @param pointIdentifier identificativo del punto, da 1 a 24
     * @return posizione su punto
     * @throws IllegalArgumentException se l'identificativo non appartiene al tavoliere
     */
    public static CheckerLocation onPoint(final int pointIdentifier) {
        Point.validateIdentifier(pointIdentifier);
        return new CheckerLocation(Kind.POINT, pointIdentifier);
    }

    /**
     * Crea una posizione fuori dal tavoliere.
     *
     * @return posizione fuori dal tavoliere
     */
    public static CheckerLocation outsideBoard() {
        return new CheckerLocation(Kind.OUTSIDE_BOARD, NO_POINT_IDENTIFIER);
    }

    /**
     * Crea una posizione sulla barra.
     *
     * @return posizione sulla barra
     */
    public static CheckerLocation onBar() {
        return new CheckerLocation(Kind.BAR, NO_POINT_IDENTIFIER);
    }

    /**
     * Crea una posizione per pedina gia' uscita.
     *
     * @return posizione di bearing-off
     */
    public static CheckerLocation borneOff() {
        return new CheckerLocation(Kind.BORNE_OFF, NO_POINT_IDENTIFIER);
    }

    public Kind getKind() {
        return kind;
    }

    public boolean isOnPoint() {
        return Kind.POINT.equals(kind);
    }

    /**
     * Restituisce l'identificativo del punto del tavoliere per le pedine su un punto.
     *
     * @return numero del punto, da 1 a 24
     * @throws IllegalStateException se questa posizione non e' un punto del tavoliere
     */
    public int getPointIdentifier() {
        if (!isOnPoint()) {
            throw new IllegalStateException(MISSING_POINT_MESSAGE);
        }
        return pointIdentifier;
    }

    @Override
    public boolean equals(final Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof CheckerLocation location)) {
            return false;
        }
        return pointIdentifier == location.pointIdentifier && kind == location.kind;
    }

    @Override
    public int hashCode() {
        return Objects.hash(kind, pointIdentifier);
    }

    @Override
    public String toString() {
        if (isOnPoint()) {
            return "CheckerLocation{kind=" + kind + ", pointIdentifier=" + pointIdentifier + "}";
        }
        return "CheckerLocation{kind=" + kind + "}";
    }

    public enum Kind {
        POINT,
        OUTSIDE_BOARD,
        BAR,
        BORNE_OFF
    }
}
