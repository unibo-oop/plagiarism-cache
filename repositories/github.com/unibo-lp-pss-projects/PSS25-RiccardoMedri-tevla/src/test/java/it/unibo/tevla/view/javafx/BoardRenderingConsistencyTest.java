package it.unibo.tevla.view.javafx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unibo.tevla.controller.GameViewStateMapper;
import it.unibo.tevla.model.dice.Roll;
import it.unibo.tevla.model.game.GameFactory;
import it.unibo.tevla.model.game.GameMode;
import it.unibo.tevla.model.game.GamePhase;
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

class BoardRenderingConsistencyTest {

    private static final int TOP_RIGHT_INDEX_OFFSET = 1;
    private static final int BOTTOM_RIGHT_INDEX_OFFSET = 1;
    private static final int WHITE_STARTING_POINT = 1;
    private static final int BLACK_STARTING_POINT = 24;
    private static final int STANDARD_SOURCE_POINT = 1;
    private static final int STANDARD_DESTINATION_POINT = 4;
    private static final int STANDARD_FIRST_DIE = 3;
    private static final int STANDARD_SECOND_DIE = 5;
    private static final int UPDATED_STANDARD_CHECKERS_ON_SOURCE = 1;
    private static final int UPDATED_STANDARD_CHECKERS_ON_DESTINATION = 1;
    private static final int INITIAL_TEVLA_CHECKERS_ON_STARTING_POINT = 2;
    private static final int INITIAL_TEVLA_OUTSIDE_CHECKERS = 13;
    private static final int REMAINING_DICE_AFTER_ONE_MOVE = 1;

    @Test
    void standardMoveShouldRemainConsistentFromTurnManagerToVisualLayout() {
        final RuleSet ruleSet = new StandardRuleSet();
        final GameState initialState = ruleSet.createInitialState(PlayerColor.WHITE);
        final TurnManager manager = new TurnManager(initialState, new Roll(STANDARD_FIRST_DIE, STANDARD_SECOND_DIE), ruleSet);
        final Move move = new Move(
            PlayerColor.WHITE,
            CheckerLocation.onPoint(STANDARD_SOURCE_POINT),
            CheckerLocation.onPoint(STANDARD_DESTINATION_POINT),
            STANDARD_FIRST_DIE,
            MoveDirection.FORWARD
        );

        final boolean applied = manager.tryMove(move);
        final GameViewState viewState = map(manager.getCurrentState(), GameMode.STANDARD);
        final PointViewState topRightPoint = getTopRightPoint(viewState);

        assertTrue(applied);
        assertPoint(topRightPoint, WHITE_STARTING_POINT, PlayerColor.WHITE, UPDATED_STANDARD_CHECKERS_ON_SOURCE);
        assertPoint(
            viewState.getPoint(STANDARD_DESTINATION_POINT),
            STANDARD_DESTINATION_POINT,
            PlayerColor.WHITE,
            UPDATED_STANDARD_CHECKERS_ON_DESTINATION
        );
        assertEquals(GamePhase.PLAYING_REGULAR_MOVES, manager.getCurrentState().getPhase());
        assertEquals(REMAINING_DICE_AFTER_ONE_MOVE, manager.getCurrentState().getMovesRemaining());
    }

    @Test
    void tevlaInitialStateShouldPlaceStartingCheckersOnVisualRightEdge() {
        final GameState state = GameFactory.newGame(GameMode.TEVLA, PlayerColor.WHITE);

        final GameViewState viewState = map(state, GameMode.TEVLA);
        final PointViewState topRightPoint = getTopRightPoint(viewState);
        final PointViewState bottomRightPoint = getBottomRightPoint(viewState);

        assertPoint(topRightPoint, WHITE_STARTING_POINT, PlayerColor.WHITE, INITIAL_TEVLA_CHECKERS_ON_STARTING_POINT);
        assertPoint(bottomRightPoint, BLACK_STARTING_POINT, PlayerColor.BLACK, INITIAL_TEVLA_CHECKERS_ON_STARTING_POINT);
        assertEquals(INITIAL_TEVLA_OUTSIDE_CHECKERS, viewState.getWhiteOutsideBoard().getCheckerCount());
        assertEquals(INITIAL_TEVLA_OUTSIDE_CHECKERS, viewState.getBlackOutsideBoard().getCheckerCount());
    }

    private static PointViewState getTopRightPoint(final GameViewState viewState) {
        final int topRightPoint = BoardPointLayout.topRowPoints().get(
            BoardPointLayout.topRowPoints().size() - TOP_RIGHT_INDEX_OFFSET
        );
        return viewState.getPoint(topRightPoint);
    }

    private static GameViewState map(final GameState state, final GameMode mode) {
        return GameViewStateMapper.from(
            state,
            mode,
            null,
            null,
            false,
            false,
            HintsViewState.empty(),
            List.of(),
            Set.of()
        );
    }

    private static PointViewState getBottomRightPoint(final GameViewState viewState) {
        final int bottomRightPoint = BoardPointLayout.bottomRowPoints().get(
            BoardPointLayout.bottomRowPoints().size() - BOTTOM_RIGHT_INDEX_OFFSET
        );
        return viewState.getPoint(bottomRightPoint);
    }

    private static void assertPoint(
            final PointViewState point,
            final int expectedIdentifier,
            final PlayerColor expectedOwner,
            final int expectedCheckerCount) {
        assertEquals(expectedIdentifier, point.getIdentifier());
        assertEquals(ownerText(expectedOwner), point.getOwnerText());
        assertEquals(ownerStyle(expectedOwner), point.getCheckerStyleClass());
        assertEquals(expectedCheckerCount, point.getCheckerCount());
    }

    private static String ownerText(final PlayerColor owner) {
        return switch (owner) {
            case WHITE -> "Bianco";
            case BLACK -> "Nero";
        };
    }

    private static String ownerStyle(final PlayerColor owner) {
        return switch (owner) {
            case WHITE -> "checker-light";
            case BLACK -> "checker-dark";
        };
    }
}
