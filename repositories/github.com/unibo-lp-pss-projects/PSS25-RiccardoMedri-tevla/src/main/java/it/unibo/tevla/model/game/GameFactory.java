package it.unibo.tevla.model.game;

import java.util.Objects;

import it.unibo.tevla.model.player.PlayerColor;
import it.unibo.tevla.model.rules.RuleSet;
import it.unibo.tevla.model.rules.StandardRuleSet;
import it.unibo.tevla.model.rules.TevlaRuleSet;

/**
 * Factory di dominio per creare le componenti iniziali di una partita in base alla modalità selezionata.
 *
 * <p>Centralizza la scelta della variante così che il resto del Model possa usare sempre il {@link RuleSet}
 * coerente con la partita avviata, senza duplicare la logica di selezione tra regole standard e Tévla.
 */
public final class GameFactory {

    private GameFactory() {
    }

    /**
     * Crea la strategia di regole associata alla modalità di gioco scelta.
     *
     * <p>Il {@link RuleSet} prodotto contiene le regole dipendenti dalla variante e viene condiviso dai servizi
     * di partita che devono creare lo stato iniziale, validare le mosse e governare il flusso del turno.
     *
     * @param mode modalità di gioco scelta
     * @return istanza del {@link RuleSet} corrispondente alla modalità
     * @throws NullPointerException se la modalità è nulla
     */
    public static RuleSet createRuleSet(final GameMode mode) {
        Objects.requireNonNull(mode, "La modalità di gioco non deve essere nulla.");
        return switch (mode) {
            case STANDARD -> new StandardRuleSet();
            case TEVLA -> new TevlaRuleSet();
        };
    }

    /**
     * Crea lo stato iniziale di una nuova partita usando le regole della modalità selezionata.
     *
     * @param mode modalità di gioco scelta
     * @param startingPlayer giocatore che inizia la partita
     * @return stato iniziale della partita
     * @throws NullPointerException se modalità o giocatore iniziale sono nulli
     */
    public static GameState newGame(final GameMode mode, final PlayerColor startingPlayer) {
        Objects.requireNonNull(mode, "La modalità di gioco non deve essere nulla.");
        Objects.requireNonNull(startingPlayer, "Il giocatore iniziale non deve essere nullo.");
        return createRuleSet(mode).createInitialState(startingPlayer);
    }
}
