package it.unibo.tevla.model.move;

import it.unibo.tevla.model.dice.Roll;
import it.unibo.tevla.model.player.CheckerLocation;
import it.unibo.tevla.model.player.PlayerColor;

import java.util.Objects;

/**
 * Valore immutabile che descrive una mossa richiesta o applicata.
 * La legalita' rispetto allo stato di gioco e' responsabilita' del layer delle regole.
 */
public final class Move {

    private static final String INVALID_DIE_VALUE_MESSAGE = "Il valore del dado deve essere compreso tra 1 e 6.";
    private static final String INVALID_SOURCE_BORNE_OFF_MESSAGE = "La posizione di partenza non puo' essere BORNE_OFF.";
    private static final String INVALID_DESTINATION_KIND_MESSAGE =
        "La posizione di arrivo deve essere un punto del tavoliere o BORNE_OFF.";
    private static final String SAME_SOURCE_AND_DESTINATION_MESSAGE =
        "La posizione di partenza e quella di arrivo devono essere diverse.";

    private final PlayerColor playerColor;
    private final CheckerLocation source;
    private final CheckerLocation destination;
    private final int dieValue;
    private final MoveDirection direction;

    /**
     * Crea una mossa strutturalmente valida.
     *
     * @param playerColor colore del giocatore che muove
     * @param source posizione di partenza della pedina
     * @param destination posizione di arrivo della pedina
     * @param dieValue valore del dado usato, da 1 a 6
     * @param direction direzione spaziale della mossa
     * @throws NullPointerException se colore, partenza, arrivo o direzione sono nulli
     * @throws IllegalArgumentException se il valore del dado non e' compreso tra 1 e 6
     * @throws IllegalArgumentException se la partenza o l'arrivo descrivono una struttura impossibile
     */
    public Move(
        final PlayerColor playerColor,
        final CheckerLocation source,
        final CheckerLocation destination,
        final int dieValue,
        final MoveDirection direction
    ) {
        this.playerColor = Objects.requireNonNull(playerColor, "Il colore del giocatore non deve essere nullo.");
        this.source = Objects.requireNonNull(source, "La posizione di partenza non deve essere nulla.");
        this.destination = Objects.requireNonNull(destination, "La posizione di arrivo non deve essere nulla.");
        validateDieValue(dieValue);
        this.direction = Objects.requireNonNull(direction, "La direzione della mossa non deve essere nulla.");
        validateLocations(this.source, this.destination);
        this.dieValue = dieValue;
    }

    public PlayerColor getPlayerColor() {
        return playerColor;
    }

    public CheckerLocation getSource() {
        return source;
    }

    public CheckerLocation getDestination() {
        return destination;
    }

    public int getDieValue() {
        return dieValue;
    }

    public MoveDirection getDirection() {
        return direction;
    }

    @Override
    public boolean equals(final Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Move move)) {
            return false;
        }
        return dieValue == move.dieValue
            && playerColor == move.playerColor
            && Objects.equals(source, move.source)
            && Objects.equals(destination, move.destination)
            && direction == move.direction;
    }

    @Override
    public int hashCode() {
        return Objects.hash(playerColor, source, destination, dieValue, direction);
    }

    @Override
    public String toString() {
        return "Move{playerColor=" + playerColor
            + ", source=" + source
            + ", destination=" + destination
            + ", dieValue=" + dieValue
            + ", direction=" + direction
            + "}";
    }

    private static void validateDieValue(final int dieValue) {
        if (dieValue < Roll.MIN_DIE_VALUE || dieValue > Roll.MAX_DIE_VALUE) {
            throw new IllegalArgumentException(INVALID_DIE_VALUE_MESSAGE);
        }
    }

    private static void validateLocations(final CheckerLocation source, final CheckerLocation destination) {
        if (CheckerLocation.Kind.BORNE_OFF.equals(source.getKind())) {
            throw new IllegalArgumentException(INVALID_SOURCE_BORNE_OFF_MESSAGE);
        }
        if (!(destination.isOnPoint() || CheckerLocation.Kind.BORNE_OFF.equals(destination.getKind()))) {
            throw new IllegalArgumentException(INVALID_DESTINATION_KIND_MESSAGE);
        }
        if (source.equals(destination)) {
            throw new IllegalArgumentException(SAME_SOURCE_AND_DESTINATION_MESSAGE);
        }
    }
}
