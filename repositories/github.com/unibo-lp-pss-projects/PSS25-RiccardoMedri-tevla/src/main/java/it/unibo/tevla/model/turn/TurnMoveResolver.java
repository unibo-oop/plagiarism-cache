package it.unibo.tevla.model.turn;

import it.unibo.tevla.model.game.GameState;
import it.unibo.tevla.model.move.Move;
import it.unibo.tevla.model.move.MoveDirection;
import it.unibo.tevla.model.move.MoveGeometry;
import it.unibo.tevla.model.player.CheckerLocation;
import it.unibo.tevla.model.player.Player;
import it.unibo.tevla.model.player.PlayerColor;
import it.unibo.tevla.model.rules.MoveValidator;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Risolve le mosse giocabili del turno applicando le regole d'uso dei dadi.
 */
final class TurnMoveResolver {

    private final MoveValidator moveValidator;

    TurnMoveResolver(final MoveValidator moveValidator) {
        this.moveValidator = Objects.requireNonNull(moveValidator, "Il validatore delle mosse non puo' essere nullo.");
    }

    Set<Move> legalOpeningMoves(
        final GameState state,
        final List<Integer> availableDieValues,
        final MoveDirection direction
    ) {
        final List<Integer> dice = List.copyOf(
            Objects.requireNonNull(availableDieValues, "I valori dei dadi non possono essere nulli.")
        );
        final int maximumCount = maximumPlayableMoveCount(state, dice, direction);
        if (maximumCount == 0) {
            return Set.of();
        }

        final Set<Move> candidates = new LinkedHashSet<>();
        final Set<Integer> inspectedValues = new LinkedHashSet<>();
        for (int index = 0; index < dice.size(); index++) {
            final int dieValue = dice.get(index);
            if (!inspectedValues.add(dieValue)) {
                continue;
            }
            for (final Move move : legalMovesForDie(state, dieValue, direction)) {
                final GameState afterMove = moveValidator.applyMove(state, move);
                final int playableCount = 1 + maximumPlayableMoveCount(afterMove, withoutIndex(dice, index), direction);
                if (playableCount == maximumCount) {
                    candidates.add(move);
                }
            }
        }
        return filterHigherDieWhenOnlyOneCanBePlayed(candidates, dice, maximumCount);
    }

    int maximumPlayableMoveCount(
        final GameState state,
        final List<Integer> availableDieValues,
        final MoveDirection direction
    ) {
        Objects.requireNonNull(state, "Lo stato di gioco non puo' essere nullo.");
        Objects.requireNonNull(direction, "La direzione della mossa non puo' essere nulla.");
        final List<Integer> dice = List.copyOf(
            Objects.requireNonNull(availableDieValues, "I valori dei dadi non possono essere nulli.")
        );
        if (dice.isEmpty()) {
            return 0;
        }

        int maximumCount = 0;
        final Set<Integer> inspectedValues = new LinkedHashSet<>();
        for (int index = 0; index < dice.size(); index++) {
            final int dieValue = dice.get(index);
            if (!inspectedValues.add(dieValue)) {
                continue;
            }
            for (final Move move : legalMovesForDie(state, dieValue, direction)) {
                final GameState afterMove = moveValidator.applyMove(state, move);
                final int playableCount = 1 + maximumPlayableMoveCount(afterMove, withoutIndex(dice, index), direction);
                maximumCount = Math.max(maximumCount, playableCount);
            }
        }
        return maximumCount;
    }

    Set<Move> legalMovesForDie(final GameState state, final int dieValue, final MoveDirection direction) {
        Objects.requireNonNull(state, "Lo stato di gioco non puo' essere nullo.");
        Objects.requireNonNull(direction, "La direzione della mossa non puo' essere nulla.");
        final Set<Move> moves = new LinkedHashSet<>();
        final PlayerColor playerColor = state.getCurrentPlayer();
        for (final CheckerLocation source : candidateSources(state.getPlayer(playerColor))) {
            addPointMoves(state, playerColor, source, dieValue, direction, moves);
            if (source.isOnPoint() && MoveDirection.FORWARD.equals(direction)) {
                addBearingOffMove(state, playerColor, source, dieValue, direction, moves);
            }
        }
        return Set.copyOf(moves);
    }

    private Set<Move> filterHigherDieWhenOnlyOneCanBePlayed(
        final Set<Move> candidates,
        final List<Integer> dice,
        final int maximumCount
    ) {
        if (maximumCount != 1 || dice.size() != 2 || dice.get(0).equals(dice.get(1))) {
            return Set.copyOf(candidates);
        }

        final int higherDie = Math.max(dice.get(0), dice.get(1));
        final Set<Move> higherDieMoves = new LinkedHashSet<>();
        for (final Move move : candidates) {
            if (move.getDieValue() == higherDie) {
                higherDieMoves.add(move);
            }
        }
        if (higherDieMoves.isEmpty()) {
            return Set.copyOf(candidates);
        }
        return Set.copyOf(higherDieMoves);
    }

    private Set<CheckerLocation> candidateSources(final Player player) {
        final Set<CheckerLocation> sources = new LinkedHashSet<>();
        if (player.countCheckersByKind(CheckerLocation.Kind.BAR) > 0) {
            sources.add(CheckerLocation.onBar());
            return sources;
        }
        if (player.countCheckersByKind(CheckerLocation.Kind.OUTSIDE_BOARD) > 0) {
            sources.add(CheckerLocation.outsideBoard());
        }
        for (final CheckerLocation location : player.getCheckerLocations()) {
            if (location.isOnPoint()) {
                sources.add(location);
            }
        }
        return sources;
    }

    private void addPointMoves(
        final GameState state,
        final PlayerColor playerColor,
        final CheckerLocation source,
        final int dieValue,
        final MoveDirection direction,
        final Set<Move> moves
    ) {
        if (CheckerLocation.Kind.BAR.equals(source.getKind()) || CheckerLocation.Kind.OUTSIDE_BOARD.equals(source.getKind())) {
            addEntryMove(state, playerColor, source, dieValue, direction, moves);
            return;
        }
        if (!source.isOnPoint()) {
            return;
        }
        final int destination = MoveGeometry.calculateDestination(
            playerColor,
            source.getPointIdentifier(),
            dieValue,
            direction
        );
        final int resolvedDestination = MoveDirection.BACKWARD.equals(direction)
            ? MoveGeometry.clampBackwardDestination(playerColor, destination)
            : destination;
        if (!MoveGeometry.isBoardPoint(resolvedDestination) || resolvedDestination == source.getPointIdentifier()) {
            return;
        }
        addMoveIfLegal(
            state,
            new Move(playerColor, source, CheckerLocation.onPoint(resolvedDestination), dieValue, direction),
            moves
        );
    }

    private void addBearingOffMove(
        final GameState state,
        final PlayerColor playerColor,
        final CheckerLocation source,
        final int dieValue,
        final MoveDirection direction,
        final Set<Move> moves
    ) {
        addMoveIfLegal(state, new Move(playerColor, source, CheckerLocation.borneOff(), dieValue, direction), moves);
    }

    private void addMoveIfLegal(final GameState state, final Move move, final Set<Move> moves) {
        if (moveValidator.isMoveLegal(state, move)) {
            moves.add(move);
        }
    }

    private static List<Integer> withoutIndex(final List<Integer> values, final int removedIndex) {
        final List<Integer> result = new ArrayList<>(values);
        result.remove(removedIndex);
        return result;
    }

    private void addEntryMove(
        final GameState state,
        final PlayerColor playerColor,
        final CheckerLocation source,
        final int dieValue,
        final MoveDirection direction,
        final Set<Move> moves
    ) {
        if (!MoveDirection.FORWARD.equals(direction)) {
            return;
        }
        addMoveIfLegal(
            state,
            new Move(
                playerColor,
                source,
                CheckerLocation.onPoint(MoveGeometry.entryPoint(playerColor, dieValue)),
                dieValue,
                direction
            ),
            moves
        );
    }
}
