package it.unibo.tevla.model.move;

import it.unibo.tevla.model.board.Point;
import it.unibo.tevla.model.dice.Roll;
import it.unibo.tevla.model.player.PlayerColor;

import java.util.Objects;

/**
 * Operazioni geometriche condivise per tradurre dadi e direzioni in punti del tavoliere.
 */
public final class MoveGeometry {

    private static final int WHITE_BAR_ENTRY_SOURCE = 0;
    private static final int BLACK_BAR_ENTRY_SOURCE = Point.LAST_IDENTIFIER + 1;

    private MoveGeometry() {
    }

    /**
     * Calcola il punto di destinazione grezzo di una mossa.
     *
     * @param playerColor colore del giocatore che muove
     * @param sourcePoint punto di partenza numerico
     * @param dieValue valore del dado usato
     * @param direction direzione della mossa
     * @return punto di destinazione grezzo, anche fuori dal tavoliere
     * @throws NullPointerException se colore o direzione sono nulli
     * @throws IllegalArgumentException se il dado non e' compreso tra 1 e 6
     */
    public static int calculateDestination(
        final PlayerColor playerColor,
        final int sourcePoint,
        final int dieValue,
        final MoveDirection direction
    ) {
        final PlayerColor checkedColor = Objects.requireNonNull(playerColor, "Il colore non puo' essere nullo.");
        final MoveDirection checkedDirection = Objects.requireNonNull(direction, "La direzione non puo' essere nulla.");
        validateDieValue(dieValue);
        final int directionMultiplier = MoveDirection.FORWARD.equals(checkedDirection) ? 1 : -1;
        return sourcePoint + checkedColor.getMovementDirection() * dieValue * directionMultiplier;
    }

    /**
     * Limita una destinazione all'indietro al punto iniziale del giocatore.
     *
     * @param playerColor colore del giocatore che muove
     * @param destinationPoint destinazione grezza
     * @return destinazione corretta secondo la regola Tevla delle mosse all'indietro
     * @throws NullPointerException se il colore e' nullo
     */
    public static int clampBackwardDestination(final PlayerColor playerColor, final int destinationPoint) {
        final PlayerColor checkedColor = Objects.requireNonNull(playerColor, "Il colore non puo' essere nullo.");
        if (PlayerColor.WHITE.equals(checkedColor) && destinationPoint < Point.FIRST_IDENTIFIER) {
            return Point.FIRST_IDENTIFIER;
        }
        if (PlayerColor.BLACK.equals(checkedColor) && destinationPoint > Point.LAST_IDENTIFIER) {
            return Point.LAST_IDENTIFIER;
        }
        return destinationPoint;
    }

    /**
     * Indica se l'identificativo appartiene ai 24 punti del tavoliere.
     *
     * @param pointIdentifier identificativo del punto
     * @return {@code true} se il punto e' compreso tra 1 e 24
     */
    public static boolean isBoardPoint(final int pointIdentifier) {
        return pointIdentifier >= Point.FIRST_IDENTIFIER && pointIdentifier <= Point.LAST_IDENTIFIER;
    }

    /**
     * Restituisce il punto di ingresso associato al dado per il giocatore.
     *
     * @param playerColor colore del giocatore
     * @param dieValue valore del dado
     * @return punto di ingresso sul tavoliere
     * @throws NullPointerException se il colore e' nullo
     * @throws IllegalArgumentException se il dado non e' compreso tra 1 e 6
     */
    public static int entryPoint(final PlayerColor playerColor, final int dieValue) {
        final PlayerColor checkedColor = Objects.requireNonNull(playerColor, "Il colore non puo' essere nullo.");
        validateDieValue(dieValue);
        if (PlayerColor.WHITE.equals(checkedColor)) {
            return dieValue;
        }
        return Point.LAST_IDENTIFIER - dieValue + 1;
    }

    /**
     * Restituisce il punto virtuale da cui calcolare il rientro dalla barra.
     *
     * @param playerColor colore del giocatore
     * @return punto virtuale esterno al tavoliere
     * @throws NullPointerException se il colore e' nullo
     */
    public static int barEntrySource(final PlayerColor playerColor) {
        final PlayerColor checkedColor = Objects.requireNonNull(playerColor, "Il colore non puo' essere nullo.");
        if (PlayerColor.WHITE.equals(checkedColor)) {
            return WHITE_BAR_ENTRY_SOURCE;
        }
        return BLACK_BAR_ENTRY_SOURCE;
    }

    private static void validateDieValue(final int dieValue) {
        if (dieValue < Roll.MIN_DIE_VALUE || dieValue > Roll.MAX_DIE_VALUE) {
            throw new IllegalArgumentException("Il valore del dado deve essere compreso tra 1 e 6.");
        }
    }
}
