package it.unibo.tevla.view;

/**
 * Interfaccia di callback che la View usa per notificare eventi utente al Controller.
 * Non espone dettagli JavaFX ne' tipi del Model.
 */
public interface ViewObserver {

    /**
     * Notifica che l'utente ha richiesto una nuova partita standard.
     */
    void onStandardGameRequested();

    /**
     * Notifica che l'utente ha richiesto una nuova partita Tevla.
     */
    void onTevlaGameRequested();

    /**
     * Notifica che l'utente ha richiesto il lancio dei dadi.
     */
    void onDiceRolled();

    /**
     * Notifica che l'utente ha selezionato una pedina indicando il punto di partenza.
     *
     * @param sourcePoint punto di partenza scelto (1-24)
     */
    void onCheckerSelected(int sourcePoint);

    /**
     * Notifica che l'utente ha scelto il punto di destinazione per la pedina selezionata.
     *
     * @param destinationPoint punto di arrivo scelto (1-24)
     */
    void onDestinationSelected(int destinationPoint);

    /**
     * Notifica che l'utente ha selezionato una pedina da fuori tavolo.
     */
    void onExternalCheckerSelected();

    /**
     * Notifica che l'utente ha dichiarato il doppio all'indietro.
     *
     * @param dieValue valore del dado scelto per calcolare le mosse a ritroso
     */
    void onDeclareBackwardDouble(int dieValue);

    /**
     * Notifica che l'utente ha selezionato una pedina dalla barra.
     */
    void onBarCheckerSelected();

    /**
     * Notifica che l'utente vuole far uscire la pedina selezionata dal tavoliere.
     */
    void onBearingOffRequested();

    /**
     * Notifica che l'utente vuole salvare la partita corrente su file.
     */
    void onSaveRequested();

    /**
     * Notifica che l'utente vuole annullare l'ultima mossa.
     */
    void onUndoRequested();

    /**
     * Notifica che l'utente conferma la giocata corrente e vuole concludere il turno.
     */
    void onTurnConfirmed();

    /**
     * Notifica che l'utente vuole riprendere la partita salvata su file.
     */
    void onContinueRequested();

    /**
     * Indica se esiste una partita salvata da poter riprendere.
     *
     * @return {@code true} se è presente un salvataggio ripristinabile
     */
    boolean hasSavedGame();
}
