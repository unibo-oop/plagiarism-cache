package it.unibo.tevla.model.turn;

import it.unibo.tevla.model.dice.Roll;
import it.unibo.tevla.model.game.GameState;
import it.unibo.tevla.model.move.Move;
import it.unibo.tevla.model.move.MoveDirection;
import it.unibo.tevla.model.player.CheckerLocation;
import it.unibo.tevla.model.rules.MoveValidator;
import it.unibo.tevla.model.rules.TurnPolicy;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Turno attivo con registro interno delle azioni valide, usato da sessione, undo e persistenza.
 */
public final class RecordedTurn {

    private static final String REPLAY_MOVE_FAILED_MESSAGE =
        "Impossibile ricostruire il turno: una mossa registrata non e' piu' valida.";

    private final GameState turnStartState;
    private final Roll roll;
    private final MoveValidator moveValidator;
    private final TurnPolicy turnPolicy;
    private final List<RecordedTurnAction> actions = new ArrayList<>();
    private TurnManager turnManager;

    public RecordedTurn(
        final GameState turnStartState,
        final Roll roll,
        final MoveValidator moveValidator,
        final TurnPolicy turnPolicy
    ) {
        this.turnStartState = Objects.requireNonNull(turnStartState, "Lo stato iniziale del turno non puo' essere nullo.");
        this.roll = Objects.requireNonNull(roll, "Il lancio non puo' essere nullo.");
        this.moveValidator = Objects.requireNonNull(moveValidator, "Il validatore delle mosse non puo' essere nullo.");
        this.turnPolicy = Objects.requireNonNull(turnPolicy, "La policy del turno non puo' essere nulla.");
        this.turnManager = new TurnManager(turnStartState, roll, this.moveValidator, this.turnPolicy);
    }

    public static RecordedTurn fromSnapshot(
        final RecordedTurnSnapshot snapshot,
        final MoveValidator moveValidator,
        final TurnPolicy turnPolicy
    ) {
        final RecordedTurnSnapshot checkedSnapshot =
            Objects.requireNonNull(snapshot, "Lo snapshot del turno non puo' essere nullo.");
        final RecordedTurn turn = new RecordedTurn(
            checkedSnapshot.getTurnStartState(),
            checkedSnapshot.getRoll(),
            moveValidator,
            turnPolicy
        );
        for (final RecordedTurnAction action : checkedSnapshot.getActions()) {
            turn.applyRecordedAction(action);
            turn.actions.add(action);
        }
        return turn;
    }

    public GameState getCurrentState() {
        return turnManager.getCurrentState();
    }

    public List<Integer> getAvailableDieValues() {
        return turnManager.getAvailableDieValues();
    }

    public MoveDirection getCurrentMoveDirection() {
        return turnManager.getCurrentMoveDirection();
    }

    public Set<CheckerLocation> getLegalDestinations(final CheckerLocation source) {
        return turnManager.getLegalDestinations(source);
    }

    public Set<CheckerLocation> getLegalSources() {
        return turnManager.getLegalSources();
    }

    public Set<Integer> getLegalBackwardDoubleValues() {
        return turnManager.getLegalBackwardDoubleValues();
    }

    public boolean isComplete() {
        return turnManager.isTurnComplete();
    }

    public boolean canUndo() {
        return !actions.isEmpty();
    }

    public boolean tryMove(final Move move) {
        final Move checkedMove = Objects.requireNonNull(move, "La mossa non puo' essere nulla.");
        if (turnManager.tryMove(checkedMove)) {
            actions.add(RecordedTurnAction.move(checkedMove));
            return true;
        }
        return false;
    }

    public void declareBackwardDouble(final int dieValue) {
        turnManager.declareBackwardDouble(dieValue);
        actions.add(RecordedTurnAction.declareBackwardDouble(dieValue));
    }

    public boolean undoLastAction() {
        if (actions.isEmpty()) {
            return false;
        }
        actions.remove(actions.size() - 1);
        rebuild();
        return true;
    }

    public GameState endTurn() {
        return turnManager.endTurn();
    }

    public RecordedTurnSnapshot toSnapshot() {
        return new RecordedTurnSnapshot(turnStartState, roll, actions);
    }

    @Override
    public String toString() {
        return "RecordedTurn{turnStartState=" + turnStartState
            + ", roll=" + roll
            + ", actions=" + actions
            + ", currentState=" + getCurrentState()
            + "}";
    }

    private void rebuild() {
        final TurnManager rebuilt = new TurnManager(turnStartState, roll, moveValidator, turnPolicy);
        for (final RecordedTurnAction action : actions) {
            applyRecordedAction(rebuilt, action);
        }
        turnManager = rebuilt;
    }

    private void applyRecordedAction(final RecordedTurnAction action) {
        applyRecordedAction(turnManager, action);
    }

    private static void applyRecordedAction(final TurnManager manager, final RecordedTurnAction action) {
        Objects.requireNonNull(manager, "Il gestore del turno non puo' essere nullo.");
        final RecordedTurnAction checkedAction =
            Objects.requireNonNull(action, "L'azione registrata non puo' essere nulla.");
        switch (checkedAction.getKind()) {
            case MOVE -> {
                if (!manager.tryMove(checkedAction.getMove())) {
                    throw new IllegalStateException(REPLAY_MOVE_FAILED_MESSAGE);
                }
            }
            case DECLARE_BACKWARD_DOUBLE -> manager.declareBackwardDouble(checkedAction.getDieValue());
        }
    }
}
