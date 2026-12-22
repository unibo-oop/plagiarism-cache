package it.unibo.tevla.model.game;

import it.unibo.tevla.model.dice.Roll;
import it.unibo.tevla.model.move.Move;
import it.unibo.tevla.model.move.MoveDirection;
import it.unibo.tevla.model.player.CheckerLocation;
import it.unibo.tevla.model.player.PlayerColor;
import it.unibo.tevla.model.rules.RuleSet;
import it.unibo.tevla.model.turn.RecordedTurn;
import it.unibo.tevla.model.turn.RecordedTurnSnapshot;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Sessione di gioco JavaFX-free: possiede stato stabile, turno attivo, undo e replay.
 */
public final class GameSession {

    private static final String ACTIVE_TURN_MISSING_MESSAGE = "Non esiste un turno attivo.";
    private static final String ACTIVE_TURN_PRESENT_MESSAGE = "Esiste gia' un turno attivo.";
    private static final String INVALID_STABLE_PHASE_MESSAGE =
        "Uno stato senza turno attivo deve essere WAITING_FOR_ROLL o GAME_OVER.";

    private final GameMode mode;
    private final RuleSet ruleSet;
    private GameState stableState;
    private RecordedTurn activeTurn;

    private GameSession(final GameMode mode, final GameState stableState, final RecordedTurn activeTurn) {
        this.mode = Objects.requireNonNull(mode, "La modalita' di gioco non puo' essere nulla.");
        this.ruleSet = GameFactory.createRuleSet(mode);
        this.stableState = stableState;
        this.activeTurn = activeTurn;
        if (stableState == null && activeTurn == null) {
            throw new IllegalArgumentException("La sessione deve avere uno stato stabile o un turno attivo.");
        }
        if (stableState != null && activeTurn != null) {
            throw new IllegalArgumentException("La sessione non puo' avere insieme stato stabile e turno attivo.");
        }
    }

    public static GameSession newGame(final GameMode mode, final PlayerColor startingPlayer) {
        final GameMode checkedMode = Objects.requireNonNull(mode, "La modalita' di gioco non puo' essere nulla.");
        final PlayerColor checkedPlayer =
            Objects.requireNonNull(startingPlayer, "Il giocatore iniziale non puo' essere nullo.");
        return new GameSession(checkedMode, GameFactory.newGame(checkedMode, checkedPlayer), null);
    }

    public static GameSession restoreStable(final GameMode mode, final GameState state) {
        final GameState checkedState = Objects.requireNonNull(state, "Lo stato da ripristinare non puo' essere nullo.");
        if (!GamePhase.WAITING_FOR_ROLL.equals(checkedState.getPhase()) && !GamePhase.GAME_OVER.equals(checkedState.getPhase())) {
            throw new IllegalArgumentException(INVALID_STABLE_PHASE_MESSAGE);
        }
        return new GameSession(mode, checkedState, null);
    }

    public static GameSession restoreActiveTurn(final GameMode mode, final RecordedTurnSnapshot turnSnapshot) {
        final GameMode checkedMode = Objects.requireNonNull(mode, "La modalita' di gioco non puo' essere nulla.");
        final RuleSet ruleSet = GameFactory.createRuleSet(checkedMode);
        return new GameSession(checkedMode, null, RecordedTurn.fromSnapshot(turnSnapshot, ruleSet, ruleSet));
    }

    public GameMode getMode() {
        return mode;
    }

    public GameState getCurrentState() {
        if (activeTurn != null) {
            return activeTurn.getCurrentState();
        }
        return stableState;
    }

    public boolean hasActiveTurn() {
        return activeTurn != null;
    }

    public Optional<RecordedTurnSnapshot> getActiveTurnSnapshot() {
        if (activeTurn == null) {
            return Optional.empty();
        }
        return Optional.of(activeTurn.toSnapshot());
    }

    public void startTurn(final Roll roll) {
        if (activeTurn != null) {
            throw new IllegalStateException(ACTIVE_TURN_PRESENT_MESSAGE);
        }
        activeTurn = new RecordedTurn(stableState, roll, ruleSet, ruleSet);
        stableState = null;
    }

    public boolean tryMove(final Move move) {
        requireActiveTurn();
        return activeTurn.tryMove(move);
    }

    public void declareBackwardDouble(final int dieValue) {
        requireActiveTurn();
        activeTurn.declareBackwardDouble(dieValue);
    }

    public boolean canUndo() {
        return activeTurn != null && activeTurn.canUndo();
    }

    public boolean undoLastAction() {
        requireActiveTurn();
        return activeTurn.undoLastAction();
    }

    public boolean canConfirmTurn() {
        return activeTurn != null && activeTurn.isComplete();
    }

    public GameState confirmTurn() {
        requireActiveTurn();
        final GameState confirmedState = activeTurn.endTurn();
        activeTurn = null;
        stableState = confirmedState;
        return confirmedState;
    }

    public boolean isTurnComplete() {
        return activeTurn != null && activeTurn.isComplete();
    }

    public Set<CheckerLocation> getLegalDestinations(final CheckerLocation source) {
        requireActiveTurn();
        return activeTurn.getLegalDestinations(source);
    }

    public Set<CheckerLocation> getLegalSources() {
        requireActiveTurn();
        return activeTurn.getLegalSources();
    }

    public Set<Integer> getLegalBackwardDoubleValues() {
        requireActiveTurn();
        return activeTurn.getLegalBackwardDoubleValues();
    }

    public MoveDirection getCurrentMoveDirection() {
        requireActiveTurn();
        return activeTurn.getCurrentMoveDirection();
    }

    public java.util.List<Integer> getAvailableDieValues() {
        requireActiveTurn();
        return activeTurn.getAvailableDieValues();
    }

    @Override
    public String toString() {
        return "GameSession{mode=" + mode
            + ", currentState=" + getCurrentState()
            + ", activeTurn=" + activeTurn
            + "}";
    }

    private void requireActiveTurn() {
        if (activeTurn == null) {
            throw new IllegalStateException(ACTIVE_TURN_MISSING_MESSAGE);
        }
    }
}
