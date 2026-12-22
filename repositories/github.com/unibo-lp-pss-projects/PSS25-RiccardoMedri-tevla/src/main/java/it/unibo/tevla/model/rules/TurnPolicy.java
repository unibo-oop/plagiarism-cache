package it.unibo.tevla.model.rules;

import it.unibo.tevla.model.dice.Roll;

/**
 * Contratto per le decisioni di turno dipendenti dalla variante.
 */
public interface TurnPolicy {

    /**
     * Indica se il lancio richiede la fase speciale del doppio all'indietro.
     *
     * @param roll lancio da valutare
     * @return {@code true} se la variante richiede la fase speciale
     * @throws NullPointerException se il lancio e' nullo
     */
    boolean requiresBackwardDoublePhase(Roll roll);
}
