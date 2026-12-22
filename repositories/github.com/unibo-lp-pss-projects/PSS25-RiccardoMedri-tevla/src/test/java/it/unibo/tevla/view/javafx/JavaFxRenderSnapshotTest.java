package it.unibo.tevla.view.javafx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unibo.tevla.controller.GameViewStateMapper;
import it.unibo.tevla.model.dice.Roll;
import it.unibo.tevla.model.game.GameFactory;
import it.unibo.tevla.model.game.GameMode;
import it.unibo.tevla.model.game.GameState;
import it.unibo.tevla.model.move.Move;
import it.unibo.tevla.model.move.MoveDirection;
import it.unibo.tevla.model.player.CheckerLocation;
import it.unibo.tevla.model.player.PlayerColor;
import it.unibo.tevla.model.rules.RuleSet;
import it.unibo.tevla.model.rules.StandardRuleSet;
import it.unibo.tevla.model.turn.TurnManager;
import it.unibo.tevla.viewstate.GameViewState;
import it.unibo.tevla.viewstate.HintsViewState;
import it.unibo.tevla.viewstate.PointViewState;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

class JavaFxRenderSnapshotTest {

    private static final int WHITE_STARTING_POINT = 1;
    private static final int STANDARD_DESTINATION_POINT = 4;
    private static final int STANDARD_FIRST_DIE = 3;
    private static final int STANDARD_SECOND_DIE = 5;
    private static final int INITIAL_CHECKERS_ON_SOURCE = 2;
    private static final int UPDATED_CHECKERS_ON_SOURCE = 1;
    private static final int UPDATED_CHECKERS_ON_DESTINATION = 1;
    private static final int TOP_RIGHT_INDEX_OFFSET = 1;
    private static final String ERROR_MESSAGE = "Mossa non valida.";

    @Test
    void snapshotShouldClearMessageWhenNextViewStateHasNoMessage() {
        final GameState state = GameFactory.newGame(GameMode.STANDARD, PlayerColor.WHITE);
        final GameViewState stateWithMessage = map(state, GameMode.STANDARD, ERROR_MESSAGE);
        final GameViewState stateWithoutMessage = map(state, GameMode.STANDARD);

        final JavaFxRenderSnapshot firstSnapshot = JavaFxRenderSnapshot.from(stateWithMessage);
        final JavaFxRenderSnapshot secondSnapshot = JavaFxRenderSnapshot.from(stateWithoutMessage);

        assertEquals(ERROR_MESSAGE, firstSnapshot.getMessageText());
        assertEquals("", secondSnapshot.getMessageText());
    }

    @Test
    void snapshotShouldExposeOnlyLatestCheckerCountsAfterStateUpdate() {
        final RuleSet ruleSet = new StandardRuleSet();
        final GameState initialState = ruleSet.createInitialState(PlayerColor.WHITE);
        final GameViewState initialViewState = map(initialState, GameMode.STANDARD);
        final TurnManager manager = new TurnManager(initialState, new Roll(STANDARD_FIRST_DIE, STANDARD_SECOND_DIE), ruleSet);

        manager.tryMove(new Move(
            PlayerColor.WHITE,
            CheckerLocation.onPoint(WHITE_STARTING_POINT),
            CheckerLocation.onPoint(STANDARD_DESTINATION_POINT),
            STANDARD_FIRST_DIE,
            MoveDirection.FORWARD
        ));

        final GameViewState updatedViewState = map(manager.getCurrentState(), GameMode.STANDARD);
        final JavaFxRenderSnapshot initialSnapshot = JavaFxRenderSnapshot.from(initialViewState);
        final JavaFxRenderSnapshot updatedSnapshot = JavaFxRenderSnapshot.from(updatedViewState);
        final PointViewState initialTopRightPoint = getTopRightPoint(initialSnapshot);
        final PointViewState updatedTopRightPoint = getTopRightPoint(updatedSnapshot);

        assertEquals(INITIAL_CHECKERS_ON_SOURCE, initialTopRightPoint.getCheckerCount());
        assertEquals(UPDATED_CHECKERS_ON_SOURCE, updatedTopRightPoint.getCheckerCount());
        assertEquals(UPDATED_CHECKERS_ON_DESTINATION, updatedSnapshot.getPoint(STANDARD_DESTINATION_POINT).getCheckerCount());
        assertEquals("Dadi: 3 e 5", updatedSnapshot.getRollText());
        assertEquals("Bianco", updatedSnapshot.getActivePlayerText());
        assertEquals("Mosse ordinarie", updatedSnapshot.getPhaseText());
    }

    @Test
    void snapshotShouldPreserveLegalDestinationFlags() {
        final RuleSet ruleSet = new StandardRuleSet();
        final GameState initialState = ruleSet.createInitialState(PlayerColor.WHITE);
        final TurnManager manager = new TurnManager(initialState, new Roll(STANDARD_FIRST_DIE, STANDARD_SECOND_DIE), ruleSet);
        final GameViewState viewState = map(
            manager.getCurrentState(),
            GameMode.STANDARD,
            CheckerLocation.onPoint(WHITE_STARTING_POINT),
            null,
            HintsViewState.of(Set.of(STANDARD_DESTINATION_POINT), false)
        );

        final JavaFxRenderSnapshot snapshot = JavaFxRenderSnapshot.from(viewState);

        assertTrue(snapshot.getPoint(STANDARD_DESTINATION_POINT).isLegalDestination());
    }

    private static PointViewState getTopRightPoint(final JavaFxRenderSnapshot snapshot) {
        return snapshot.getTopRowPoints().get(snapshot.getTopRowPoints().size() - TOP_RIGHT_INDEX_OFFSET);
    }

    private static GameViewState map(final GameState state, final GameMode mode) {
        return map(state, mode, null);
    }

    private static GameViewState map(final GameState state, final GameMode mode, final String message) {
        return map(state, mode, null, message, HintsViewState.empty());
    }

    private static GameViewState map(
            final GameState state,
            final GameMode mode,
            final CheckerLocation selectedSource,
            final String message,
            final HintsViewState hints) {
        return GameViewStateMapper.from(
            state,
            mode,
            selectedSource,
            message,
            false,
            false,
            hints,
            List.of(),
            Set.of()
        );
    }
}
