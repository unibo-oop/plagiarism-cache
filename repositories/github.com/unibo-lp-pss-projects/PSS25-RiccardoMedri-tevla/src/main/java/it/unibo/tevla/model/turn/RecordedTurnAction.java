package it.unibo.tevla.model.turn;

import it.unibo.tevla.model.dice.Roll;
import it.unibo.tevla.model.move.Move;

import java.util.Objects;

/**
 * Azione di turno rigiocabile usata per undo e ripristino della sessione.
 */
public final class RecordedTurnAction {

    private static final int NO_DIE_VALUE = 0;
    private static final String INVALID_DIE_VALUE_MESSAGE = "Il valore del dado deve essere compreso tra 1 e 6.";

    private final Kind kind;
    private final Move move;
    private final int dieValue;

    private RecordedTurnAction(final Kind kind, final Move move, final int dieValue) {
        this.kind = Objects.requireNonNull(kind, "Il tipo di azione non puo' essere nullo.");
        this.move = move;
        this.dieValue = dieValue;
    }

    /**
     * Registra una mossa applicata.
     *
     * @param move mossa applicata
     * @return azione rigiocabile
     */
    public static RecordedTurnAction move(final Move move) {
        return new RecordedTurnAction(Kind.MOVE, Objects.requireNonNull(move, "La mossa non puo' essere nulla."), NO_DIE_VALUE);
    }

    /**
     * Registra una dichiarazione del doppio all'indietro.
     *
     * @param dieValue valore dichiarato
     * @return azione rigiocabile
     */
    public static RecordedTurnAction declareBackwardDouble(final int dieValue) {
        validateDieValue(dieValue);
        return new RecordedTurnAction(Kind.DECLARE_BACKWARD_DOUBLE, null, dieValue);
    }

    public Kind getKind() {
        return kind;
    }

    public Move getMove() {
        if (!Kind.MOVE.equals(kind)) {
            throw new IllegalStateException("Solo un'azione MOVE contiene una mossa.");
        }
        return move;
    }

    public int getDieValue() {
        if (!Kind.DECLARE_BACKWARD_DOUBLE.equals(kind)) {
            throw new IllegalStateException("Solo una dichiarazione del doppio contiene un valore di dado.");
        }
        return dieValue;
    }

    @Override
    public boolean equals(final Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof RecordedTurnAction action)) {
            return false;
        }
        return dieValue == action.dieValue
            && kind == action.kind
            && Objects.equals(move, action.move);
    }

    @Override
    public int hashCode() {
        return Objects.hash(kind, move, dieValue);
    }

    @Override
    public String toString() {
        return "RecordedTurnAction{kind=" + kind
            + ", move=" + move
            + ", dieValue=" + dieValue
            + "}";
    }

    private static void validateDieValue(final int dieValue) {
        if (dieValue < Roll.MIN_DIE_VALUE || dieValue > Roll.MAX_DIE_VALUE) {
            throw new IllegalArgumentException(INVALID_DIE_VALUE_MESSAGE);
        }
    }

    public enum Kind {
        MOVE,
        DECLARE_BACKWARD_DOUBLE
    }
}
