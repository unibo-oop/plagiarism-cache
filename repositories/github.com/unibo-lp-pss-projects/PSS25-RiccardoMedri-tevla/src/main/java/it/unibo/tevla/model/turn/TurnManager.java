package it.unibo.tevla.model.turn;

import it.unibo.tevla.model.dice.Roll;
import it.unibo.tevla.model.game.GamePhase;
import it.unibo.tevla.model.game.GameState;
import it.unibo.tevla.model.move.Move;
import it.unibo.tevla.model.move.MoveDirection;
import it.unibo.tevla.model.player.CheckerLocation;
import it.unibo.tevla.model.player.Player;
import it.unibo.tevla.model.player.PlayerColor;
import it.unibo.tevla.model.rules.MoveValidator;
import it.unibo.tevla.model.rules.RuleSet;
import it.unibo.tevla.model.rules.TurnPolicy;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Orchestra un turno ordinario collegando Turn, validatore di mosse, policy di turno e GameState.
 *
 * <p>TurnManager coordina senza duplicare logica di regole o stato delle pedine:
 * <ul>
 *   <li>Ogni mossa viene validata e applicata tramite il {@link MoveValidator}.
 *   <li>Il consumo dei dadi e' delegato a {@link Turn}.
 *   <li>Le posizioni delle pedine restano nella snapshot autoritativa
 *       {@link GameState}; {@code Turn} conserva solo dati locali al turno.
 *   <li>La creazione del Turn avviene qui, interrogando la {@link TurnPolicy}.
 * </ul>
 */
public final class TurnManager {

    private static final int FIRST_BACKWARD_DOUBLE_VALUE = 1;
    private static final int LAST_BACKWARD_DOUBLE_VALUE = 6;
    private static final int BACKWARD_DOUBLE_MOVE_COUNT = 4;
    private static final String TURN_NOT_COMPLETE =
        "Il turno non e' ancora terminato: esistono ancora mosse legali.";
    private static final String INVALID_INITIAL_PHASE =
        "Il turno puo' iniziare solo da uno stato in fase WAITING_FOR_ROLL.";
    private static final String UNPLAYABLE_BACKWARD_DOUBLE =
        "Il doppio all'indietro scelto non ha mosse legali.";

    private final MoveValidator moveValidator;
    private final TurnPolicy turnPolicy;
    private final TurnMoveResolver moveResolver;
    private final Roll roll;
    private final Turn turn;
    private GameState currentState;

    public TurnManager(
        final GameState initialState,
        final Roll roll,
        final RuleSet ruleSet
    ) {
        this(initialState, roll, ruleSet, ruleSet);
    }

    /**
     * Avvia il turno per il giocatore attivo indicato da {@code initialState}.
     *
     * @param initialState stato al momento dell'avvio del turno, in fase WAITING_FOR_ROLL
     * @param roll risultato del lancio dei dadi per questo turno
     * @param moveValidator validatore usato per controllare e applicare le mosse
     * @param turnPolicy policy usata per scegliere il flusso del turno
     * @throws NullPointerException se stato iniziale, lancio, validatore o policy sono nulli
     * @throws IllegalStateException se lo stato iniziale non e' in WAITING_FOR_ROLL
     */
    public TurnManager(
        final GameState initialState,
        final Roll roll,
        final MoveValidator moveValidator,
        final TurnPolicy turnPolicy
    ) {
        final GameState checkedInitialState =
            Objects.requireNonNull(initialState, "Lo stato iniziale non puo' essere nullo.");
        this.roll = Objects.requireNonNull(roll, "Il lancio non puo' essere nullo.");
        this.moveValidator = Objects.requireNonNull(moveValidator, "Il validatore delle mosse non puo' essere nullo.");
        this.turnPolicy = Objects.requireNonNull(turnPolicy, "La policy del turno non puo' essere nulla.");
        this.moveResolver = new TurnMoveResolver(this.moveValidator);
        if (!GamePhase.WAITING_FOR_ROLL.equals(checkedInitialState.getPhase())) {
            throw new IllegalStateException(INVALID_INITIAL_PHASE);
        }
        final PlayerColor activePlayer = checkedInitialState.getCurrentPlayer();
        this.turn = this.turnPolicy.requiresBackwardDoublePhase(roll)
            ? Turn.withBackwardDoubleOption(activePlayer, roll)
            : Turn.ordinary(activePlayer, roll);
        this.currentState = syncStateWithTurn(checkedInitialState);
    }

    /**
     * Restituisce lo stato corrente del tavoliere dopo le mosse applicate finora.
     *
     * @return stato corrente del turno
     */
    public GameState getCurrentState() {
        return currentState;
    }

    /**
     * Restituisce i valori di dado ancora disponibili in questo turno.
     * Permette all'orchestratore, ad esempio il Controller, di costruire mosse con
     * un dado effettivamente giocabile senza replicare la logica del turno.
     *
     * @return snapshot non modificabile dei valori di dado residui
     */
    public List<Integer> getAvailableDieValues() {
        return turn.getAvailableDieValues();
    }

    /**
     * Restituisce la direzione di movimento richiesta dalla fase corrente del turno.
     *
     * @return {@code BACKWARD} durante il doppio all'indietro, altrimenti {@code FORWARD}
     */
    public MoveDirection getCurrentMoveDirection() {
        return currentMoveDirection();
    }

    /**
     * Calcola le destinazioni legali per una sorgente nel turno corrente.
     * L'orchestratore enumera le mosse candidate usando i dadi residui e delega
     * sempre la legalita' finale al {@link MoveValidator}.
     *
     * @param source sorgente selezionata
     * @return destinazioni legali raggiungibili dalla sorgente
     * @throws NullPointerException se la sorgente e' nulla
     */
    public Set<CheckerLocation> getLegalDestinations(final CheckerLocation source) {
        final CheckerLocation checkedSource = Objects.requireNonNull(source, "La sorgente non puo' essere nulla.");
        if (!isMovePhase(turn.getPhase())) {
            return Set.of();
        }
        final Set<CheckerLocation> destinations = new LinkedHashSet<>();
        final MoveDirection direction = currentMoveDirection();
        for (final Move move : moveResolver.legalOpeningMoves(currentState, turn.getAvailableDieValues(), direction)) {
            if (checkedSource.equals(move.getSource())) {
                destinations.add(move.getDestination());
            }
        }
        return Set.copyOf(destinations);
    }

    /**
     * Calcola le sorgenti che hanno almeno una mossa legale nel turno corrente.
     *
     * @return sorgenti selezionabili nel contesto corrente di fase e dadi
     */
    public Set<CheckerLocation> getLegalSources() {
        if (!isMovePhase(turn.getPhase())) {
            return Set.of();
        }
        final Set<CheckerLocation> sources = new LinkedHashSet<>();
        final MoveDirection direction = currentMoveDirection();
        for (final Move move : moveResolver.legalOpeningMoves(currentState, turn.getAvailableDieValues(), direction)) {
            sources.add(move.getSource());
        }
        return Set.copyOf(sources);
    }

    /**
     * Indica se il turno ordinario e' terminato.
     * Il turno e' completo quando tutti i dadi sono stati consumati oppure
     * nessun dado residuo ha mosse legali.
     *
     * @return {@code true} se il turno e' completo
     */
    public boolean isTurnComplete() {
        if (turn.isComplete()) {
            return true;
        }
        if (turn.getPhase() == GamePhase.CHOOSING_BACKWARD_DOUBLE) {
            return false;
        }
        return moveResolver.maximumPlayableMoveCount(
            currentState,
            turn.getAvailableDieValues(),
            currentMoveDirection()
        ) == 0;
    }

    /**
     * Tenta di applicare la mossa indicata.
     * Se legale, applica l'effetto sul tavoliere e consuma il dado corrispondente.
     * Se non legale, lo stato e i dadi rimangono invariati.
     *
     * @param move mossa da tentare
     * @return {@code true} se applicata, {@code false} se rifiutata
     * @throws NullPointerException se la mossa e' nulla
     */
    public boolean tryMove(final Move move) {
        Objects.requireNonNull(move, "La mossa non puo' essere nulla.");
        if (isTurnComplete()) {
            return false;
        }
        final Set<Move> legalMoves = moveResolver.legalOpeningMoves(
            currentState,
            turn.getAvailableDieValues(),
            currentMoveDirection()
        );
        if (!legalMoves.contains(move)) {
            return false;
        }
        final GameState afterMove = moveValidator.applyMove(currentState, move);
        turn.consumeDieValue(move.getDieValue());
        currentState = syncStateWithTurn(afterMove);
        finishBackwardChoiceIfNoDoubleIsPlayable();
        return true;
    }

    /**
     * Termina il turno ordinario.
     * Controlla la vittoria e aggiorna il giocatore attivo se la partita continua.
     *
     * @return nuovo GameState in GAME_OVER oppure WAITING_FOR_ROLL
     * @throws IllegalStateException se il turno non e' ancora terminato
     */
    public GameState endTurn() {
        if (!isTurnComplete()) {
            throw new IllegalStateException(TURN_NOT_COMPLETE);
        }
        final PlayerColor current = currentState.getCurrentPlayer();
        if (hasWon(currentState.getPlayer(current))) {
            return currentState.withCurrentPlayerWinner();
        }
        final PlayerColor next = current == PlayerColor.WHITE ? PlayerColor.BLACK : PlayerColor.WHITE;
        return currentState.withWaitingForRoll(next);
    }

    /**
     * Dichiara il doppio all'indietro se il valore scelto ha almeno una mossa legale.
     *
     * @param dieValue valore del dado da usare per il calcolo delle mosse a ritroso
     * @throws IllegalStateException se chiamato fuori dalla fase CHOOSING_BACKWARD_DOUBLE
     * @throws IllegalArgumentException se il valore scelto non ha mosse all'indietro legali
     */
    public void declareBackwardDouble(final int dieValue) {
        if (turn.getPhase() != GamePhase.CHOOSING_BACKWARD_DOUBLE) {
            throw new IllegalStateException(
                "Il doppio all'indietro e' dichiarabile solo nella fase CHOOSING_BACKWARD_DOUBLE.");
        }
        if (!getLegalBackwardDoubleValues().contains(dieValue)) {
            throw new IllegalArgumentException(UNPLAYABLE_BACKWARD_DOUBLE);
        }

        turn.acceptBackwardDouble(dieValue);
        currentState = syncStateWithTurn(currentState);
    }

    public Set<Integer> getLegalBackwardDoubleValues() {
        if (turn.getPhase() != GamePhase.CHOOSING_BACKWARD_DOUBLE) {
            return Set.of();
        }
        final Set<Integer> legalValues = new LinkedHashSet<>();
        final GameState backwardState = stateForBackwardDoubleValidation(currentState);
        for (int value = FIRST_BACKWARD_DOUBLE_VALUE; value <= LAST_BACKWARD_DOUBLE_VALUE; value++) {
            if (moveValidator.hasAnyLegalMove(backwardState, value)) {
                legalValues.add(value);
            }
        }
        return Collections.unmodifiableSet(legalValues);
    }

    private GameState syncStateWithTurn(final GameState boardState) {
        return boardState.withTurnProgress(turn.getPhase(), roll, turn.getAvailableDieValues().size());
    }

    private GameState stateForBackwardDoubleValidation(final GameState state) {
        return state.getPhase() == GamePhase.PLAYING_BACKWARD_DOUBLE
            ? state
            : state.withTurnProgress(GamePhase.PLAYING_BACKWARD_DOUBLE, roll, BACKWARD_DOUBLE_MOVE_COUNT);
    }

    private static boolean hasWon(final Player player) {
        return player.countCheckersByKind(CheckerLocation.Kind.BORNE_OFF) == Player.CHECKER_COUNT;
    }

    private MoveDirection currentMoveDirection() {
        if (GamePhase.PLAYING_BACKWARD_DOUBLE.equals(turn.getPhase())) {
            return MoveDirection.BACKWARD;
        }
        return MoveDirection.FORWARD;
    }

    private static boolean isMovePhase(final GamePhase phase) {
        return GamePhase.PLAYING_REGULAR_MOVES.equals(phase)
            || GamePhase.PLAYING_BACKWARD_DOUBLE.equals(phase);
    }

    private void finishBackwardChoiceIfNoDoubleIsPlayable() {
        if (turn.getPhase() == GamePhase.CHOOSING_BACKWARD_DOUBLE && getLegalBackwardDoubleValues().isEmpty()) {
            turn.skipBackwardDouble();
            currentState = syncStateWithTurn(currentState);
        }
    }
}
