package it.unibo.tevla.model.turn;

import it.unibo.tevla.model.dice.Roll;
import it.unibo.tevla.model.game.GameState;

import java.util.List;
import java.util.Objects;

/**
 * Snapshot immutabile di un turno attivo, sufficiente per ricostruirlo tramite replay.
 */
public final class RecordedTurnSnapshot {

    private final GameState turnStartState;
    private final Roll roll;
    private final List<RecordedTurnAction> actions;

    public RecordedTurnSnapshot(
        final GameState turnStartState,
        final Roll roll,
        final List<RecordedTurnAction> actions
    ) {
        this.turnStartState = Objects.requireNonNull(turnStartState, "Lo stato iniziale del turno non puo' essere nullo.");
        this.roll = Objects.requireNonNull(roll, "Il lancio non puo' essere nullo.");
        this.actions = List.copyOf(Objects.requireNonNull(actions, "Le azioni del turno non possono essere nulle."));
    }

    public GameState getTurnStartState() {
        return turnStartState;
    }

    public Roll getRoll() {
        return roll;
    }

    public List<RecordedTurnAction> getActions() {
        return List.copyOf(actions);
    }

    @Override
    public String toString() {
        return "RecordedTurnSnapshot{turnStartState=" + turnStartState
            + ", roll=" + roll
            + ", actions=" + actions
            + "}";
    }
}
