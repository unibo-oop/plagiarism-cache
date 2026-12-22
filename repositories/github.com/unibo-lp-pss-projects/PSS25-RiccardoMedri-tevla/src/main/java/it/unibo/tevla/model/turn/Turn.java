package it.unibo.tevla.model.turn;

import it.unibo.tevla.model.dice.Roll;
import it.unibo.tevla.model.game.GamePhase;
import it.unibo.tevla.model.player.PlayerColor;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Stato mutabile e locale di un turno: tiene traccia del giocatore attivo, del
 * lancio, dei valori di dado ancora disponibili e della fase di gioco corrente.
 * Non possiede ne' duplica le posizioni delle pedine, che restano nello stato
 * di partita.
 *
 * <p>Turn espone direttamente la {@link GamePhase} di dominio, l'unico enum di
 * fase del sistema: non esiste una seconda modellazione dello stato interna al
 * turno. L'integratore ({@code TurnManager}) propaga senza traduzioni la fase
 * restituita da {@link #getPhase()} nel {@code GameState}, così la fase resta
 * un'unica fonte di verità condivisa dal motore delle regole.
 *
 * <p>Turn copre solo le fasi che evolvono <em>durante</em> un turno
 * ({@code PLAYING_REGULAR_MOVES}, {@code CHOOSING_BACKWARD_DOUBLE},
 * {@code PLAYING_BACKWARD_DOUBLE}, {@code TURN_FINISHED}); le fasi di livello
 * partita ({@code WAITING_FOR_ROLL}, {@code GAME_OVER}) sono gestite altrove.
 *
 * <p>La fase non è memorizzata: è derivata dai flag interni di orchestrazione
 * tramite {@link #getPhase()}.
 *
 * <p>La scelta tra le due factory ({@link #ordinary} e
 * {@link #withBackwardDoubleOption}) spetta all'orchestrazione del turno
 * ({@code TurnManager}), che interroga il RuleSet tramite
 * {@code requiresBackwardDoublePhase(Roll)}: così la regola della variante resta
 * nel suo boundary senza che il Turn la replichi.
 */
public final class Turn {

    private static final int DOUBLE_MOVE_COUNT = 4;

    private static final String CONSUME_WRONG_PHASE_MESSAGE =
        "Il consumo di un dado e' consentito solo nelle fasi PLAYING_REGULAR_MOVES e PLAYING_BACKWARD_DOUBLE.";
    private static final String VALUE_NOT_AVAILABLE_MESSAGE =
        "Il valore di dado richiesto non e' disponibile: ";
    private static final String BACKWARD_DOUBLE_WRONG_PHASE_MESSAGE =
        "L'accettazione del doppio all'indietro e' consentita solo nella fase CHOOSING_BACKWARD_DOUBLE.";
    private static final String SKIP_WRONG_PHASE_MESSAGE =
        "Il rifiuto del doppio all'indietro e' consentito solo nella fase CHOOSING_BACKWARD_DOUBLE.";
    private static final String INVALID_DIE_VALUE_MESSAGE =
        "Il valore del dado deve essere compreso tra 1 e 6.";

    private final PlayerColor activePlayer;
    private final Roll roll;
    private final boolean offersBackwardDoubleChoice;
    private final List<Integer> availableDieValues;

    /*
     * Flag interni di orchestrazione del flusso del turno.
     * Tutti false = fase implicita PLAYING_REGULAR_MOVES.
     * getPhase() deriva la GamePhase da questi flag senza memorizzarla.
     */
    private boolean choosingBackwardDouble;
    private boolean playingBackwardDouble;
    private boolean turnFinished;

    private Turn(final PlayerColor activePlayer, final Roll roll, final boolean offersBackwardDoubleChoice) {
        this.activePlayer = Objects.requireNonNull(activePlayer, "Il giocatore attivo non puo' essere nullo.");
        this.roll = Objects.requireNonNull(roll, "Il lancio non puo' essere nullo.");
        this.offersBackwardDoubleChoice = offersBackwardDoubleChoice;
        this.availableDieValues = buildInitialValues(roll);
    }

    /**
     * Crea un turno ordinario: esaurite le mosse, il turno termina direttamente.
     *
     * @param activePlayer giocatore di turno
     * @param roll risultato del lancio dei dadi
     * @return un nuovo turno ordinario
     */
    public static Turn ordinary(final PlayerColor activePlayer, final Roll roll) {
        return new Turn(activePlayer, roll, false);
    }

    /**
     * Crea un turno che, esaurite le mosse ordinarie, transita nella fase
     * {@link GamePhase#CHOOSING_BACKWARD_DOUBLE} per offrire la scelta del
     * doppio all'indietro.
     *
     * <p>La <em>decisione</em> se un turno debba offrire questa scelta dipende dal
     * RuleSet della variante: l'orchestrazione ({@code TurnManager}) chiama questa
     * factory solo quando {@code requiresBackwardDoublePhase(Roll)} è vero, così la
     * regola (es. il lancio 1-2 in Tévla) resta confinata nel boundary delle regole.
     *
     * @param activePlayer giocatore di turno
     * @param roll risultato del lancio dei dadi
     * @return un nuovo turno con scelta del doppio all'indietro
     */
    public static Turn withBackwardDoubleOption(final PlayerColor activePlayer, final Roll roll) {
        return new Turn(activePlayer, roll, true);
    }

    public PlayerColor getActivePlayer() {
        return activePlayer;
    }

    public Roll getRoll() {
        return roll;
    }

    /**
     * Restituisce i valori di dado ancora disponibili per questo turno.
     * L'ordine riflette l'ordine di consumo atteso.
     *
     * @return snapshot non modificabile dei valori disponibili
     */
    public List<Integer> getAvailableDieValues() {
        return List.copyOf(availableDieValues);
    }

    /**
     * Deriva la fase di gioco corrente dai flag interni di orchestrazione.
     * L'integratore propaga questo valore nel {@code GameState} dopo ogni azione
     * sul turno, senza traduzioni: è la stessa {@link GamePhase} di dominio.
     */
    public GamePhase getPhase() {
        if (turnFinished) {
            return GamePhase.TURN_FINISHED;
        }
        if (choosingBackwardDouble) {
            return GamePhase.CHOOSING_BACKWARD_DOUBLE;
        }
        if (playingBackwardDouble) {
            return GamePhase.PLAYING_BACKWARD_DOUBLE;
        }
        return GamePhase.PLAYING_REGULAR_MOVES;
    }

    public boolean isComplete() {
        return turnFinished;
    }

    /**
     * Consuma un valore di dado disponibile.
     *
     * @param value valore da consumare
     * @throws IllegalStateException se la fase corrente non consente il consumo
     * @throws IllegalArgumentException se il valore non e' tra quelli disponibili
     */
    public void consumeDieValue(final int value) {
        if (choosingBackwardDouble || turnFinished) {
            throw new IllegalStateException(CONSUME_WRONG_PHASE_MESSAGE);
        }
        final int index = availableDieValues.indexOf(value);
        if (index < 0) {
            throw new IllegalArgumentException(VALUE_NOT_AVAILABLE_MESSAGE + value);
        }
        availableDieValues.remove(index);
        if (availableDieValues.isEmpty()) {
            if (offersBackwardDoubleChoice && !playingBackwardDouble) {
                choosingBackwardDouble = true;
            } else {
                turnFinished = true;
            }
        }
    }

    /**
     * Accetta il doppio all'indietro con il valore scelto dal giocatore.
     * Carica quattro utilizzi del valore scelto e transita in PLAYING_BACKWARD_DOUBLE.
     *
     * @param value valore del dado da usare per il doppio all'indietro (1-6)
     * @throws IllegalStateException se la fase corrente non e' CHOOSING_BACKWARD_DOUBLE
     * @throws IllegalArgumentException se il valore non e' nell'intervallo valido dei dadi
     */
    public void acceptBackwardDouble(final int value) {
        if (!choosingBackwardDouble) {
            throw new IllegalStateException(BACKWARD_DOUBLE_WRONG_PHASE_MESSAGE);
        }
        if (value < Roll.MIN_DIE_VALUE || value > Roll.MAX_DIE_VALUE) {
            throw new IllegalArgumentException(INVALID_DIE_VALUE_MESSAGE);
        }
        availableDieValues.clear();
        for (int i = 0; i < DOUBLE_MOVE_COUNT; i++) {
            availableDieValues.add(value);
        }
        choosingBackwardDouble = false;
        playingBackwardDouble = true;
    }

    /**
     * Rifiuta il doppio all'indietro, terminando il turno immediatamente.
     *
     * @throws IllegalStateException se la fase corrente non e' CHOOSING_BACKWARD_DOUBLE
     */
    public void skipBackwardDouble() {
        if (!choosingBackwardDouble) {
            throw new IllegalStateException(SKIP_WRONG_PHASE_MESSAGE);
        }
        choosingBackwardDouble = false;
        turnFinished = true;
    }

    @Override
    public String toString() {
        return "Turn{activePlayer=" + activePlayer
            + ", roll=" + roll
            + ", availableDieValues=" + availableDieValues
            + ", phase=" + getPhase()
            + "}";
    }

    private static List<Integer> buildInitialValues(final Roll roll) {
        final List<Integer> values = new ArrayList<>();
        if (roll.isDouble()) {
            for (int i = 0; i < DOUBLE_MOVE_COUNT; i++) {
                values.add(roll.getFirstValue());
            }
        } else {
            values.add(roll.getFirstValue());
            values.add(roll.getSecondValue());
        }
        return values;
    }
}
