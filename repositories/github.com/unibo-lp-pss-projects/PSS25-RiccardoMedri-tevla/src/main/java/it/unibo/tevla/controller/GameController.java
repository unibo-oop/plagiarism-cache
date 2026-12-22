package it.unibo.tevla.controller;

import it.unibo.tevla.viewstate.GameViewState;

/**
 * Contratto pubblico del Controller MVC.
 */
public interface GameController {

    /**
     * Restituisce lo stato visualizzabile corrente della partita, o {@code null}
     * se non e' ancora stata avviata alcuna partita.
     *
     * @return stato visualizzabile corrente, o {@code null}
     */
    GameViewState getCurrentViewState();
}
