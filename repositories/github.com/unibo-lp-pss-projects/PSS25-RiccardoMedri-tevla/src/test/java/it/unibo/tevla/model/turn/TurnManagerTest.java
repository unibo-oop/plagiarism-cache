package it.unibo.tevla.model.turn;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unibo.tevla.model.dice.Roll;
import it.unibo.tevla.model.game.GamePhase;
import it.unibo.tevla.model.game.GameState;
import it.unibo.tevla.model.move.Move;
import it.unibo.tevla.model.move.MoveDirection;
import it.unibo.tevla.model.player.CheckerLocation;
import it.unibo.tevla.model.player.Player;
import it.unibo.tevla.model.player.PlayerColor;
import it.unibo.tevla.model.rules.RuleSet;
import it.unibo.tevla.model.rules.StandardRuleSet;
import it.unibo.tevla.model.rules.TevlaRuleSet;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

class TurnManagerTest {

    @Test
    void standardTurnShouldApplyValidRegularMoveThroughRuleSet() {
        final RuleSet ruleSet = new StandardRuleSet();
        final GameState initialState = ruleSet.createInitialState(PlayerColor.WHITE);
        final TurnManager manager = new TurnManager(initialState, new Roll(3, 5), ruleSet);
        final Move move = new Move(
            PlayerColor.WHITE,
            CheckerLocation.onPoint(1),
            CheckerLocation.onPoint(4),
            3,
            MoveDirection.FORWARD
        );

        final boolean applied = manager.tryMove(move);

        assertTrue(applied);
        assertEquals(1, manager.getCurrentState().getWhitePlayer().countCheckersOnPoint(1));
        assertEquals(1, manager.getCurrentState().getWhitePlayer().countCheckersOnPoint(4));
        assertEquals(1, manager.getCurrentState().getMovesRemaining());
        assertEquals(GamePhase.PLAYING_REGULAR_MOVES, manager.getCurrentState().getPhase());
        assertEquals(PlayerColor.WHITE, manager.getCurrentState().getCurrentPlayer());
    }

    @Test
    void tevlaTurnShouldApplyOutsideBoardEntryThroughRuleSet() {
        final RuleSet ruleSet = new TevlaRuleSet();
        final GameState initialState = ruleSet.createInitialState(PlayerColor.WHITE);
        final TurnManager manager = new TurnManager(initialState, new Roll(3, 5), ruleSet);
        final Move move = new Move(
            PlayerColor.WHITE,
            CheckerLocation.outsideBoard(),
            CheckerLocation.onPoint(3),
            3,
            MoveDirection.FORWARD
        );

        final boolean applied = manager.tryMove(move);

        assertTrue(applied);
        assertEquals(12, manager.getCurrentState().getWhitePlayer().countCheckersByKind(CheckerLocation.Kind.OUTSIDE_BOARD));
        assertEquals(1, manager.getCurrentState().getWhitePlayer().countCheckersOnPoint(3));
        assertEquals(1, manager.getCurrentState().getMovesRemaining());
    }

    @Test
    void tevlaBackwardPhaseShouldApplyBackwardMoveThroughRuleSet() {
        final RuleSet ruleSet = new TevlaRuleSet();
        final GameState initialState = ruleSet.createInitialState(PlayerColor.WHITE);
        final TurnManager manager = new TurnManager(initialState, new Roll(1, 2), ruleSet);

        manager.tryMove(new Move(
            PlayerColor.WHITE,
            CheckerLocation.onPoint(1),
            CheckerLocation.onPoint(2),
            1,
            MoveDirection.FORWARD
        ));
        manager.tryMove(new Move(
            PlayerColor.WHITE,
            CheckerLocation.onPoint(2),
            CheckerLocation.onPoint(4),
            2,
            MoveDirection.FORWARD
        ));
        manager.declareBackwardDouble(2);

        final boolean applied = manager.tryMove(new Move(
            PlayerColor.WHITE,
            CheckerLocation.onPoint(4),
            CheckerLocation.onPoint(2),
            2,
            MoveDirection.BACKWARD
        ));

        assertTrue(applied);
        assertEquals(GamePhase.PLAYING_BACKWARD_DOUBLE, manager.getCurrentState().getPhase());
        assertEquals(1, manager.getCurrentState().getWhitePlayer().countCheckersOnPoint(2));
        assertEquals(0, manager.getCurrentState().getWhitePlayer().countCheckersOnPoint(4));
        assertEquals(3, manager.getCurrentState().getMovesRemaining());
    }

    @Test
    void declaringPlayableBackwardDoubleShouldEnterBackwardPhaseWithFourMoves() {
        final RuleSet ruleSet = new TevlaRuleSet();
        final GameState initialState = ruleSet.createInitialState(PlayerColor.WHITE);
        final TurnManager manager = new TurnManager(initialState, new Roll(1, 2), ruleSet);

        manager.tryMove(new Move(
            PlayerColor.WHITE,
            CheckerLocation.onPoint(1),
            CheckerLocation.onPoint(2),
            1,
            MoveDirection.FORWARD
        ));
        manager.tryMove(new Move(
            PlayerColor.WHITE,
            CheckerLocation.onPoint(2),
            CheckerLocation.onPoint(4),
            2,
            MoveDirection.FORWARD
        ));

        manager.declareBackwardDouble(2);

        assertEquals(GamePhase.PLAYING_BACKWARD_DOUBLE, manager.getCurrentState().getPhase());
        assertEquals(4, manager.getCurrentState().getMovesRemaining());
        assertEquals(PlayerColor.WHITE, manager.getCurrentState().getCurrentPlayer());
    }

    @Test
    void turnManagerShouldNotExposeVoluntaryBackwardDoubleSkip() {
        assertThrows(NoSuchMethodException.class, () -> TurnManager.class.getDeclaredMethod("skipBackwardDouble"));
    }

    @Test
    void illegalMoveShouldLeaveStateAndDiceUnchangedWithRealRuleSet() {
        final RuleSet ruleSet = new StandardRuleSet();
        final GameState initialState = ruleSet.createInitialState(PlayerColor.WHITE);
        final TurnManager manager = new TurnManager(initialState, new Roll(3, 5), ruleSet);
        final GameState before = manager.getCurrentState();
        final Move move = new Move(
            PlayerColor.WHITE,
            CheckerLocation.onPoint(1),
            CheckerLocation.onPoint(6),
            5,
            MoveDirection.FORWARD
        );

        final boolean applied = manager.tryMove(move);

        assertFalse(applied);
        assertSame(before, manager.getCurrentState());
        assertEquals(2, manager.getCurrentState().getMovesRemaining());
        assertEquals(2, manager.getCurrentState().getWhitePlayer().countCheckersOnPoint(1));
        assertEquals(5, manager.getCurrentState().getBlackPlayer().countCheckersOnPoint(6));
    }

    @Test
    void legalDestinationsShouldUseAvailableDiceAndRuleSet() {
        final RuleSet ruleSet = new StandardRuleSet();
        final GameState initialState = ruleSet.createInitialState(PlayerColor.WHITE);
        final TurnManager manager = new TurnManager(initialState, new Roll(3, 5), ruleSet);

        final Set<CheckerLocation> destinations = manager.getLegalDestinations(CheckerLocation.onPoint(1));

        assertEquals(Set.of(CheckerLocation.onPoint(4)), destinations);
        assertEquals(MoveDirection.FORWARD, manager.getCurrentMoveDirection());
    }

    @Test
    void legalDestinationsShouldIncludeBarEntryPoints() {
        final RuleSet ruleSet = new StandardRuleSet();
        final GameState initialState = waitingState(
            playerWithLocations(PlayerColor.WHITE, CheckerLocation.onBar(), CheckerLocation.onPoint(12)),
            playerWithLocations(PlayerColor.BLACK, CheckerLocation.onPoint(24), CheckerLocation.onPoint(24)),
            PlayerColor.WHITE
        );
        final TurnManager manager = new TurnManager(initialState, new Roll(3, 5), ruleSet);

        final Set<CheckerLocation> destinations = manager.getLegalDestinations(CheckerLocation.onBar());

        assertEquals(Set.of(CheckerLocation.onPoint(3), CheckerLocation.onPoint(5)), destinations);
    }

    @Test
    void legalDestinationsShouldHidePointSourcesWhenBarReEntryIsRequired() {
        final RuleSet ruleSet = new StandardRuleSet();
        final GameState initialState = waitingState(
            playerWithLocations(PlayerColor.WHITE, CheckerLocation.onBar(), CheckerLocation.onPoint(12)),
            playerWithLocations(PlayerColor.BLACK, CheckerLocation.onPoint(24), CheckerLocation.onPoint(24)),
            PlayerColor.WHITE
        );
        final TurnManager manager = new TurnManager(initialState, new Roll(3, 5), ruleSet);

        final Set<CheckerLocation> destinations = manager.getLegalDestinations(CheckerLocation.onPoint(12));

        assertTrue(destinations.isEmpty());
        assertEquals(Set.of(CheckerLocation.onBar()), manager.getLegalSources());
    }

    @Test
    void legalDestinationsShouldIncludeTevlaOutsideEntryPoints() {
        final RuleSet ruleSet = new TevlaRuleSet();
        final GameState initialState = ruleSet.createInitialState(PlayerColor.WHITE);
        final TurnManager manager = new TurnManager(initialState, new Roll(3, 5), ruleSet);

        final Set<CheckerLocation> destinations = manager.getLegalDestinations(CheckerLocation.outsideBoard());

        assertEquals(Set.of(CheckerLocation.onPoint(3), CheckerLocation.onPoint(5)), destinations);
    }

    @Test
    void legalDestinationsShouldUseBackwardDirectionDuringBackwardDoublePhase() {
        final RuleSet ruleSet = new TevlaRuleSet();
        final GameState initialState = ruleSet.createInitialState(PlayerColor.WHITE);
        final TurnManager manager = new TurnManager(initialState, new Roll(1, 2), ruleSet);

        manager.tryMove(new Move(
            PlayerColor.WHITE,
            CheckerLocation.onPoint(1),
            CheckerLocation.onPoint(2),
            1,
            MoveDirection.FORWARD
        ));
        manager.tryMove(new Move(
            PlayerColor.WHITE,
            CheckerLocation.onPoint(2),
            CheckerLocation.onPoint(4),
            2,
            MoveDirection.FORWARD
        ));
        manager.declareBackwardDouble(2);

        final Set<CheckerLocation> destinations = manager.getLegalDestinations(CheckerLocation.onPoint(4));

        assertEquals(Set.of(CheckerLocation.onPoint(2)), destinations);
        assertEquals(MoveDirection.BACKWARD, manager.getCurrentMoveDirection());
    }

    @Test
    void legalDestinationsShouldIncludeBearingOffWhenLegal() {
        final RuleSet ruleSet = new StandardRuleSet();
        final GameState initialState = waitingState(
            playerWithLocations(PlayerColor.WHITE, CheckerLocation.onPoint(23), CheckerLocation.onPoint(23)),
            playerWithLocations(PlayerColor.BLACK, CheckerLocation.onPoint(1), CheckerLocation.onPoint(1)),
            PlayerColor.WHITE
        );
        final TurnManager manager = new TurnManager(initialState, new Roll(2, 5), ruleSet);

        final Set<CheckerLocation> destinations = manager.getLegalDestinations(CheckerLocation.onPoint(23));

        assertEquals(Set.of(CheckerLocation.borneOff()), destinations);
    }

    @Test
    void lowerDieMoveShouldBeRejectedWhenOnlyHigherDieCanBePlayed() {
        final RuleSet ruleSet = new StandardRuleSet();
        final GameState initialState = waitingState(
            playerWithLocations(PlayerColor.WHITE, CheckerLocation.onPoint(1), CheckerLocation.borneOff()),
            playerWithLocations(PlayerColor.BLACK, CheckerLocation.onPoint(4), CheckerLocation.onPoint(4)),
            PlayerColor.WHITE
        );
        final TurnManager manager = new TurnManager(initialState, new Roll(1, 2), ruleSet);
        final Move lowerDieMove = new Move(
            PlayerColor.WHITE,
            CheckerLocation.onPoint(1),
            CheckerLocation.onPoint(2),
            1,
            MoveDirection.FORWARD
        );
        final Move higherDieMove = new Move(
            PlayerColor.WHITE,
            CheckerLocation.onPoint(1),
            CheckerLocation.onPoint(3),
            2,
            MoveDirection.FORWARD
        );

        final boolean lowerApplied = manager.tryMove(lowerDieMove);
        final boolean higherApplied = manager.tryMove(higherDieMove);

        assertFalse(lowerApplied);
        assertTrue(higherApplied);
        assertEquals(1, manager.getCurrentState().getWhitePlayer().countCheckersOnPoint(3));
    }

    @Test
    void firstMoveThatPreventsUsingBothDiceShouldBeRejected() {
        final RuleSet ruleSet = new StandardRuleSet();
        final GameState initialState = waitingState(
            playerWithListedLocations(PlayerColor.WHITE, CheckerLocation.onPoint(1), CheckerLocation.onPoint(5)),
            playerWithListedLocations(
                PlayerColor.BLACK,
                CheckerLocation.onPoint(4),
                CheckerLocation.onPoint(4),
                CheckerLocation.onPoint(7),
                CheckerLocation.onPoint(7)
            ),
            PlayerColor.WHITE
        );
        final TurnManager manager = new TurnManager(initialState, new Roll(1, 2), ruleSet);
        final Move nonOptimalMove = new Move(
            PlayerColor.WHITE,
            CheckerLocation.onPoint(1),
            CheckerLocation.onPoint(2),
            1,
            MoveDirection.FORWARD
        );
        final Move optimalMove = new Move(
            PlayerColor.WHITE,
            CheckerLocation.onPoint(1),
            CheckerLocation.onPoint(3),
            2,
            MoveDirection.FORWARD
        );

        final Set<CheckerLocation> destinations = manager.getLegalDestinations(CheckerLocation.onPoint(1));
        final boolean nonOptimalApplied = manager.tryMove(nonOptimalMove);
        final boolean optimalApplied = manager.tryMove(optimalMove);

        assertEquals(Set.of(CheckerLocation.onPoint(3)), destinations);
        assertFalse(nonOptimalApplied);
        assertTrue(optimalApplied);
    }

    @Test
    void aceyDeuceyShouldNotOfferBackwardDoubleBeforeBothRegularDiceAreConsumed() {
        final RuleSet ruleSet = new TevlaRuleSet();
        final GameState initialState = waitingState(
            playerWithListedLocations(PlayerColor.WHITE, CheckerLocation.onPoint(1)),
            playerWithListedLocations(
                PlayerColor.BLACK,
                CheckerLocation.onPoint(3),
                CheckerLocation.onPoint(3),
                CheckerLocation.onPoint(4),
                CheckerLocation.onPoint(4)
            ),
            PlayerColor.WHITE
        );
        final TurnManager manager = new TurnManager(initialState, new Roll(1, 2), ruleSet);

        final boolean applied = manager.tryMove(new Move(
            PlayerColor.WHITE,
            CheckerLocation.onPoint(1),
            CheckerLocation.onPoint(2),
            1,
            MoveDirection.FORWARD
        ));

        assertTrue(applied);
        assertTrue(manager.isTurnComplete());
        assertEquals(GamePhase.PLAYING_REGULAR_MOVES, manager.getCurrentState().getPhase());
        assertTrue(manager.getLegalBackwardDoubleValues().isEmpty());
    }

    @Test
    void aceyDeuceyShouldExposeOnlyPlayableBackwardDoubleValues() {
        final RuleSet ruleSet = new TevlaRuleSet();
        final GameState initialState = waitingState(
            playerWithListedLocations(PlayerColor.WHITE, CheckerLocation.onPoint(1)),
            playerWithListedLocations(PlayerColor.BLACK, CheckerLocation.onPoint(3), CheckerLocation.onPoint(3)),
            PlayerColor.WHITE
        );
        final TurnManager manager = new TurnManager(initialState, new Roll(1, 2), ruleSet);
        manager.tryMove(new Move(
            PlayerColor.WHITE,
            CheckerLocation.onPoint(1),
            CheckerLocation.onPoint(2),
            1,
            MoveDirection.FORWARD
        ));
        manager.tryMove(new Move(
            PlayerColor.WHITE,
            CheckerLocation.onPoint(2),
            CheckerLocation.onPoint(4),
            2,
            MoveDirection.FORWARD
        ));

        final Set<Integer> legalValues = manager.getLegalBackwardDoubleValues();
        final IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> manager.declareBackwardDouble(1)
        );

        assertEquals(GamePhase.CHOOSING_BACKWARD_DOUBLE, manager.getCurrentState().getPhase());
        assertFalse(legalValues.contains(1));
        assertTrue(legalValues.contains(2));
        assertEquals("Il doppio all'indietro scelto non ha mosse legali.", exception.getMessage());
        assertEquals(GamePhase.CHOOSING_BACKWARD_DOUBLE, manager.getCurrentState().getPhase());
    }

    @Test
    void aceyDeuceyShouldFinishAfterRegularDiceWhenNoBackwardDoubleValueIsPlayable() {
        final RuleSet ruleSet = new TevlaRuleSet();
        final GameState initialState = waitingState(
            playerWithListedLocations(
                PlayerColor.WHITE,
                CheckerLocation.onBar(),
                CheckerLocation.onBar(),
                CheckerLocation.onBar()
            ),
            playerWithListedLocations(PlayerColor.BLACK),
            PlayerColor.WHITE
        );
        final TurnManager manager = new TurnManager(initialState, new Roll(1, 2), ruleSet);

        manager.tryMove(new Move(
            PlayerColor.WHITE,
            CheckerLocation.onBar(),
            CheckerLocation.onPoint(1),
            1,
            MoveDirection.FORWARD
        ));
        manager.tryMove(new Move(
            PlayerColor.WHITE,
            CheckerLocation.onBar(),
            CheckerLocation.onPoint(2),
            2,
            MoveDirection.FORWARD
        ));

        assertTrue(manager.isTurnComplete());
        assertEquals(GamePhase.TURN_FINISHED, manager.getCurrentState().getPhase());
        assertTrue(manager.getLegalBackwardDoubleValues().isEmpty());
    }

    @Test
    void legalDestinationsShouldBeEmptyOutsideMovePhases() {
        final RuleSet ruleSet = new TevlaRuleSet();
        final GameState initialState = ruleSet.createInitialState(PlayerColor.WHITE);
        final TurnManager manager = new TurnManager(initialState, new Roll(1, 2), ruleSet);
        manager.tryMove(new Move(
            PlayerColor.WHITE,
            CheckerLocation.onPoint(1),
            CheckerLocation.onPoint(2),
            1,
            MoveDirection.FORWARD
        ));
        manager.tryMove(new Move(
            PlayerColor.WHITE,
            CheckerLocation.onPoint(2),
            CheckerLocation.onPoint(4),
            2,
            MoveDirection.FORWARD
        ));

        final Set<CheckerLocation> destinations = manager.getLegalDestinations(CheckerLocation.onPoint(4));

        assertTrue(destinations.isEmpty());
    }

    @Test
    void gameOverStateShouldPreventTurnCreation() {
        final RuleSet ruleSet = new StandardRuleSet();
        final GameState gameOverState = createGameOverState(PlayerColor.WHITE);

        assertThrows(
            IllegalStateException.class,
            () -> new TurnManager(gameOverState, new Roll(3, 5), ruleSet)
        );
    }

    private static GameState bearOffReadyWhiteState() {
        final List<CheckerLocation> whiteLocations = new ArrayList<>();
        whiteLocations.add(CheckerLocation.onPoint(24));
        whiteLocations.add(CheckerLocation.onPoint(23));
        for (int index = 2; index < Player.CHECKER_COUNT; index++) {
            whiteLocations.add(CheckerLocation.borneOff());
        }
        final List<CheckerLocation> blackLocations = new ArrayList<>();
        for (int index = 0; index < Player.CHECKER_COUNT; index++) {
            blackLocations.add(CheckerLocation.outsideBoard());
        }
        return new GameState(
            new Player(PlayerColor.WHITE, whiteLocations),
            new Player(PlayerColor.BLACK, blackLocations),
            PlayerColor.WHITE,
            GamePhase.WAITING_FOR_ROLL,
            null,
            0,
            null
        );
    }

    private static GameState createGameOverState(final PlayerColor winner) {
        final List<CheckerLocation> whiteLocations = new ArrayList<>();
        final List<CheckerLocation> blackLocations = new ArrayList<>();
        for (int index = 0; index < Player.CHECKER_COUNT; index++) {
            whiteLocations.add(CheckerLocation.borneOff());
            blackLocations.add(CheckerLocation.outsideBoard());
        }
        return new GameState(
            new Player(PlayerColor.WHITE, whiteLocations),
            new Player(PlayerColor.BLACK, blackLocations),
            winner,
            GamePhase.GAME_OVER,
            null,
            0,
            winner
        );
    }

    private static GameState waitingState(
        final Player whitePlayer,
        final Player blackPlayer,
        final PlayerColor currentPlayer
    ) {
        return new GameState(whitePlayer, blackPlayer, currentPlayer, GamePhase.WAITING_FOR_ROLL, null, 0, null);
    }

    private static Player playerWithLocations(
        final PlayerColor color,
        final CheckerLocation firstLocation,
        final CheckerLocation fallbackLocation
    ) {
        final List<CheckerLocation> locations = new ArrayList<>();
        locations.add(firstLocation);
        while (locations.size() < Player.CHECKER_COUNT) {
            locations.add(fallbackLocation);
        }
        return new Player(color, locations);
    }

    private static Player playerWithListedLocations(final PlayerColor color, final CheckerLocation... occupiedLocations) {
        final List<CheckerLocation> locations = new ArrayList<>();
        for (final CheckerLocation location : occupiedLocations) {
            locations.add(location);
        }
        while (locations.size() < Player.CHECKER_COUNT) {
            locations.add(CheckerLocation.borneOff());
        }
        return new Player(color, locations);
    }
}
