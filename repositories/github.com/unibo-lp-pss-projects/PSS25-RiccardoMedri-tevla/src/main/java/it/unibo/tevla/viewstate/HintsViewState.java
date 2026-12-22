package it.unibo.tevla.viewstate;

import java.util.Collection;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

/**
 * Dati di rendering per evidenziare le destinazioni disponibili della sorgente selezionata.
 *
 * <p>La legalita' delle mosse non viene calcolata qui: arriva dal Model tramite il Controller,
 * che converte le destinazioni di dominio in id punto e flag di bear-off.
 */
public final class HintsViewState {

    private static final int FIRST_POINT_IDENTIFIER = 1;
    private static final int LAST_POINT_IDENTIFIER = 24;
    private static final HintsViewState EMPTY = new HintsViewState(Set.of(), false);

    private final Set<Integer> legalDestinationPoints;
    private final boolean bearOffLegal;

    private HintsViewState(final Collection<Integer> legalDestinationPoints, final boolean bearOffLegal) {
        final Set<Integer> checkedDestinations = new TreeSet<>();
        for (final int pointIdentifier : Objects.requireNonNull(
            legalDestinationPoints,
            "Le destinazioni evidenziabili non possono essere nulle."
        )) {
            validatePointIdentifier(pointIdentifier);
            checkedDestinations.add(pointIdentifier);
        }
        this.legalDestinationPoints = Set.copyOf(checkedDestinations);
        this.bearOffLegal = bearOffLegal;
    }

    /**
     * Restituisce hint vuoti, senza punti evidenziabili e senza bear-off.
     *
     * @return stato degli hint vuoto
     */
    public static HintsViewState empty() {
        return EMPTY;
    }

    /**
     * Crea gli hint di rendering a partire da dati gia' convertiti per la View.
     *
     * @param legalDestinationPoints id dei punti da evidenziare
     * @param bearOffLegal {@code true} se il bear-off deve essere abilitato
     * @return hint immutabili per il rendering
     * @throws NullPointerException se la collezione o uno dei punti sono nulli
     * @throws IllegalArgumentException se un identificativo di punto non appartiene al tavoliere
     */
    public static HintsViewState of(
        final Collection<Integer> legalDestinationPoints,
        final boolean bearOffLegal
    ) {
        return new HintsViewState(legalDestinationPoints, bearOffLegal);
    }

    public Set<Integer> getLegalDestinationPoints() {
        return legalDestinationPoints;
    }

    /**
     * Indica se il punto e' una destinazione evidenziabile.
     *
     * @param pointIdentifier identificativo del punto
     * @return {@code true} se il punto e' destinazione legale per la sorgente selezionata
     * @throws IllegalArgumentException se l'identificativo di punto non appartiene al tavoliere
     */
    public boolean isLegalDestination(final int pointIdentifier) {
        validatePointIdentifier(pointIdentifier);
        return legalDestinationPoints.contains(pointIdentifier);
    }

    public boolean isBearOffLegal() {
        return bearOffLegal;
    }

    @Override
    public boolean equals(final Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof HintsViewState hints)) {
            return false;
        }
        return bearOffLegal == hints.bearOffLegal
            && legalDestinationPoints.equals(hints.legalDestinationPoints);
    }

    @Override
    public int hashCode() {
        return Objects.hash(legalDestinationPoints, bearOffLegal);
    }

    @Override
    public String toString() {
        return "HintsViewState{legalDestinationPoints=" + legalDestinationPoints
            + ", bearOffLegal=" + bearOffLegal
            + "}";
    }

    private static void validatePointIdentifier(final int pointIdentifier) {
        if (pointIdentifier < FIRST_POINT_IDENTIFIER || pointIdentifier > LAST_POINT_IDENTIFIER) {
            throw new IllegalArgumentException("L'identificativo del punto deve essere compreso tra 1 e 24.");
        }
    }
}
