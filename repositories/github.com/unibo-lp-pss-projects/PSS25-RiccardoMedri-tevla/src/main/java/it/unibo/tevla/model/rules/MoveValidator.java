package it.unibo.tevla.model.rules;

import it.unibo.tevla.model.game.GameState;
import it.unibo.tevla.model.move.Move;

/**
 * Contratto minimo del motore di regole per valutare e applicare mosse.
 */
public interface MoveValidator {

    /**
     * Verifica se una mossa richiesta e' legale nello stato corrente.
     *
     * @param gameState stato da valutare
     * @param move mossa richiesta
     * @return {@code true} se la mossa e' legale nello stato corrente
     * @throws NullPointerException se stato o mossa sono nulli
     */
    boolean isMoveLegal(GameState gameState, Move move);

    /**
     * Applica una mossa legale allo stato corrente.
     *
     * @param gameState stato da cui partire
     * @param move mossa da applicare
     * @return il nuovo stato risultante dall'applicazione della mossa
     * @throws NullPointerException se stato o mossa sono nulli
     * @throws IllegalArgumentException se la mossa non e' legale nello stato corrente
     */
    GameState applyMove(GameState gameState, Move move);

    /**
     * Indica se esiste almeno una mossa giocabile per un valore di dado nello stato corrente.
     *
     * @param gameState stato da valutare
     * @param dieValue valore del dado da verificare, da 1 a 6
     * @return {@code true} se esiste almeno una mossa legale per quel valore
     * @throws NullPointerException se lo stato e' nullo
     * @throws IllegalArgumentException se il valore del dado non e' compreso tra 1 e 6
     */
    boolean hasAnyLegalMove(GameState gameState, int dieValue);
}
