package it.unibo.tevla.view;

import it.unibo.tevla.viewstate.GameOverViewState;
import it.unibo.tevla.viewstate.GameViewState;

/**
 * Interfaccia che il Controller usa per aggiornare la View.
 * Non espone dettagli JavaFX ne' tipi del Model.
 */
public interface GameView {

    /**
     * Richiede alla View di ridisegnare il tavoliere a partire dallo stato
     * visualizzabile prodotto dal Controller.
     *
     * @param state stato visualizzabile della partita
     */
    void showGameState(GameViewState state);

    /**
     * Richiede alla View di notificare un messaggio all'utente.
     *
     * @param message testo da mostrare
     */
    void showMessage(String message);

    /**
     * Richiede alla View di mostrare la schermata di fine partita.
     *
     * @param state stato visualizzabile della fine partita
     */
    void showGameOver(GameOverViewState state);
}
