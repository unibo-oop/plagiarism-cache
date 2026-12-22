package it.unibo.tevla.model.rules;

import it.unibo.tevla.model.game.GameState;
import it.unibo.tevla.model.player.PlayerColor;

/**
 * Contratto per creare lo stato iniziale di una variante di gioco.
 */
public interface InitialStateProvider {

    /**
     * Crea lo stato iniziale della variante.
     *
     * @param startingPlayer giocatore che inizia la partita
     * @return stato iniziale
     * @throws NullPointerException se il giocatore iniziale e' nullo
     */
    GameState createInitialState(PlayerColor startingPlayer);
}
