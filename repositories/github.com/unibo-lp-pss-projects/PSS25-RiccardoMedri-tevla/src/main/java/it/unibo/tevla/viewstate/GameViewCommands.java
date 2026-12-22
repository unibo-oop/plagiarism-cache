package it.unibo.tevla.viewstate;

import java.util.List;
import java.util.Objects;

/**
 * Stato presentazionale dei comandi disponibili nella View.
 *
 * @param rollEnabled {@code true} se il comando di lancio e' abilitato
 * @param moveInputEnabled {@code true} se i punti possono notificare input di mossa
 * @param barSelectionEnabled {@code true} se la barra puo' essere selezionata
 * @param outsideSelectionEnabled {@code true} se l'area fuori tavolo puo' essere selezionata
 * @param bearingOffEnabled {@code true} se il comando di bearing-off puo' essere richiesto
 * @param backwardDoubleChoiceVisible {@code true} se la scelta del doppio va mostrata
 * @param hasSelectedSource {@code true} se il Controller ha gia' una sorgente selezionata
 * @param undoEnabled {@code true} se c'e' almeno una mossa del turno annullabile
 * @param confirmEnabled {@code true} se il turno puo' essere confermato (nessuna mossa residua)
 * @param bearOffZoneEnabled {@code true} se la zona di rilascio per il bearing-off e' attiva
 * @param legalBackwardDoubleValues valori di doppio all'indietro selezionabili
 */
public record GameViewCommands(
    boolean rollEnabled,
    boolean moveInputEnabled,
    boolean barSelectionEnabled,
    boolean outsideSelectionEnabled,
    boolean bearingOffEnabled,
    boolean backwardDoubleChoiceVisible,
    boolean hasSelectedSource,
    boolean undoEnabled,
    boolean confirmEnabled,
    boolean bearOffZoneEnabled,
    List<Integer> legalBackwardDoubleValues
) {

    public GameViewCommands(
        final boolean rollEnabled,
        final boolean moveInputEnabled,
        final boolean barSelectionEnabled,
        final boolean outsideSelectionEnabled,
        final boolean bearingOffEnabled,
        final boolean backwardDoubleChoiceVisible,
        final boolean hasSelectedSource,
        final boolean undoEnabled,
        final boolean confirmEnabled,
        final boolean bearOffZoneEnabled
    ) {
        this(
            rollEnabled,
            moveInputEnabled,
            barSelectionEnabled,
            outsideSelectionEnabled,
            bearingOffEnabled,
            backwardDoubleChoiceVisible,
            hasSelectedSource,
            undoEnabled,
            confirmEnabled,
            bearOffZoneEnabled,
            List.of()
        );
    }

    /**
     * Crea lo stato dei comandi copiando i valori del doppio all'indietro.
     *
     * @throws NullPointerException se la lista dei doppi selezionabili o uno dei valori sono nulli
     */
    public GameViewCommands {
        legalBackwardDoubleValues = List.copyOf(
            Objects.requireNonNull(
                legalBackwardDoubleValues,
                "I valori del doppio all'indietro non possono essere nulli."
            )
        );
    }
}
