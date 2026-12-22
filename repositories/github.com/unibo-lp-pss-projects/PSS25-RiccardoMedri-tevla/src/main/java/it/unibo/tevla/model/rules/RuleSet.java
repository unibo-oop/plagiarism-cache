package it.unibo.tevla.model.rules;

/**
 * Strategia aggregata delle regole dipendenti dalla variante di gioco.
 *
 * <p>Il RuleSet combina i contratti piccoli usati dal resto del Model:
 * creazione dello stato iniziale, legalita' delle mosse e policy del turno.
 */
public interface RuleSet extends InitialStateProvider, MoveValidator, TurnPolicy {
}
