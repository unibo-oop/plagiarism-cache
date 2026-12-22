package it.unibo.tevla.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import it.unibo.tevla.model.dice.Dice;
import it.unibo.tevla.model.game.GameMode;
import it.unibo.tevla.model.game.GamePhase;
import it.unibo.tevla.model.game.GameSession;
import it.unibo.tevla.model.game.GameState;
import it.unibo.tevla.model.player.CheckerLocation;
import it.unibo.tevla.model.player.Player;
import it.unibo.tevla.model.player.PlayerColor;
import it.unibo.tevla.persistence.GameSaveRepository;
import it.unibo.tevla.persistence.JsonGameSaveRepository;
import it.unibo.tevla.view.GameView;
import it.unibo.tevla.view.ViewObserver;
import it.unibo.tevla.viewstate.GameOverViewState;
import it.unibo.tevla.viewstate.GameViewState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.util.ArrayList;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Optional;
import java.util.Queue;
import java.util.random.RandomGenerator;

class GameControllerTest {

    private static final int TEVLA_OUTSIDE_CHECKERS = 13;

    /**
     * Vista stub che registra le chiamate senza alcuna dipendenza JavaFX.
     */
    private static final class StubView implements GameView {
        GameViewState lastViewState;
        GameOverViewState lastGameOverState;
        String lastMessage;
        int callCount;

        @Override
        public void showGameState(final GameViewState state) {
            lastViewState = state;
            callCount++;
        }

        @Override
        public void showMessage(final String message) {
            lastMessage = message;
        }

        @Override
        public void showGameOver(final GameOverViewState state) {
            lastGameOverState = state;
        }
    }

    /**
     * Generatore deterministico: restituisce in sequenza i valori di dado forniti.
     */
    private static final class FixedRandom implements RandomGenerator {
        private final Queue<Integer> values;

        FixedRandom(final Integer... dieValues) {
            this.values = new ArrayDeque<>(List.of(dieValues));
        }

        @Override
        public int nextInt(final int origin, final int bound) {
            return values.remove();
        }

        @Override
        public long nextLong() {
            return 0;
        }
    }

    private static final class FixedLoadRepository implements GameSaveRepository {
        private final GameSession session;

        FixedLoadRepository(final GameSession session) {
            this.session = session;
        }

        @Override
        public boolean save(final GameSession session) {
            return true;
        }

        @Override
        public Optional<GameSession> load() {
            return Optional.of(session);
        }

        @Override
        public boolean savedGameExists() {
            return true;
        }
    }

    private StubView view;
    private GameControllerImpl controller;

    @TempDir
    private Path tempDir;

    @BeforeEach
    void setUp() {
        view = new StubView();
        controller = new GameControllerImpl(view);
    }

    @Test
    void getCurrentStateShouldReturnNullBeforeAnyGameIsStarted() {
        assertNull(controller.getCurrentState());
    }

    @Test
    void publicControllerApiShouldExposeViewStateInsteadOfModelState() {
        final GameController publicController = controller;

        assertNull(publicController.getCurrentViewState());

        controller.onStandardGameRequested();

        assertEquals("Standard", publicController.getCurrentViewState().getModeText());
    }

    @Test
    void startingStandardModeShouldProduceStandardRuleSetState() {
        controller.onStandardGameRequested();

        assertEquals("Standard", view.lastViewState.getModeText());
        assertEquals(0, controller.getCurrentState().getWhitePlayer().countCheckersByKind(CheckerLocation.Kind.OUTSIDE_BOARD));
        assertEquals(0, controller.getCurrentState().getBlackPlayer().countCheckersByKind(CheckerLocation.Kind.OUTSIDE_BOARD));
    }

    @Test
    void startingStandardModeShouldSetDefaultStartingPlayer() {
        controller.onStandardGameRequested();

        assertEquals("Bianco", view.lastViewState.getActivePlayerText());
        assertEquals("checker-light", view.lastViewState.getActiveCheckerStyleClass());
    }

    @Test
    void startingTevlaModeShouldProduceTevlaRuleSetState() {
        controller.onTevlaGameRequested();

        assertEquals("Tevla", view.lastViewState.getModeText());
        assertEquals(TEVLA_OUTSIDE_CHECKERS,
            controller.getCurrentState().getWhitePlayer().countCheckersByKind(CheckerLocation.Kind.OUTSIDE_BOARD));
        assertEquals(TEVLA_OUTSIDE_CHECKERS,
            controller.getCurrentState().getBlackPlayer().countCheckersByKind(CheckerLocation.Kind.OUTSIDE_BOARD));
    }

    @Test
    void startingTevlaModeShouldSetDefaultStartingPlayer() {
        controller.onTevlaGameRequested();

        assertEquals("Bianco", view.lastViewState.getActivePlayerText());
    }

    @Test
    void viewShouldNotBeNotifiedBeforeGameStart() {
        assertEquals(0, view.callCount);
    }

    @Test
    void viewShouldBeNotifiedExactlyOnceAfterGameStart() {
        controller.onStandardGameRequested();

        assertEquals(1, view.callCount);
    }

    @Test
    void notifiedStateShouldBeWaitingForRoll() {
        controller.onStandardGameRequested();

        assertEquals(GamePhase.WAITING_FOR_ROLL, controller.getCurrentState().getPhase());
        assertEquals("Attesa lancio", view.lastViewState.getPhaseText());
        assertEquals(List.of(0, 0), view.lastViewState.getDiceValues());
    }

    @Test
    void notifiedViewStateShouldRepresentCurrentState() {
        controller.onStandardGameRequested();

        assertNotNull(controller.getCurrentState());
        assertEquals("Bianco", view.lastViewState.getActivePlayerText());
        assertEquals("Attesa lancio", view.lastViewState.getPhaseText());
    }

    @Test
    void switchingModesShouldUpdateCurrentStateAndNotifyView() {
        controller.onStandardGameRequested();
        controller.onTevlaGameRequested();

        assertEquals(2, view.callCount);
        assertEquals("Tevla", view.lastViewState.getModeText());
        assertEquals("Bianco", view.lastViewState.getActivePlayerText());
    }

    @Test
    void rollingDiceShouldStartTurnInPlayingPhaseAndExposeRollInViewState() {
        controller = new GameControllerImpl(view, fixedDice(3, 5));
        controller.onStandardGameRequested();

        controller.onDiceRolled();

        assertEquals(List.of(3, 5), view.lastViewState.getDiceValues());
        assertEquals("Dadi: 3 e 5", view.lastViewState.getRollText());
        assertEquals(GamePhase.PLAYING_REGULAR_MOVES, controller.getCurrentState().getPhase());
        assertEquals(2, controller.getCurrentState().getMovesRemaining());
    }

    @Test
    void rollingDiceBeforeSelectingModeShouldNotify() {
        controller.onDiceRolled();

        assertNull(controller.getCurrentState());
        assertEquals("Seleziona prima una modalita' di gioco.", view.lastMessage);
    }

    @Test
    void legalForwardMoveShouldUpdateBoardAndConsumeDie() {
        controller = new GameControllerImpl(view, fixedDice(3, 5));
        controller.onStandardGameRequested();
        controller.onDiceRolled();

        controller.onCheckerSelected(1);
        controller.onDestinationSelected(4);

        assertEquals(1, controller.getCurrentState().getWhitePlayer().countCheckersOnPoint(1));
        assertEquals(1, controller.getCurrentState().getWhitePlayer().countCheckersOnPoint(4));
        assertEquals(1, controller.getCurrentState().getMovesRemaining());
    }

    @Test
    void selectingSourceShouldExposeSelectedPointInViewState() {
        controller = new GameControllerImpl(view, fixedDice(3, 5));
        controller.onStandardGameRequested();
        controller.onDiceRolled();

        controller.onCheckerSelected(1);

        assertEquals(true, view.lastViewState.hasSelectedSource());
        assertEquals(true, view.lastViewState.getPoint(1).isSelected());
        assertEquals(true, view.lastViewState.getPoint(4).isLegalDestination());
        assertEquals(false, view.lastViewState.getPoint(6).isLegalDestination());
        assertEquals(false, view.lastViewState.isBearingOffEnabled());
    }

    @Test
    void rollingWithCheckerOnBarShouldExposeOnlyBarAsSelectableSource() {
        final GameState state = waitingState(
            playerWithLocations(PlayerColor.WHITE, CheckerLocation.onBar(), CheckerLocation.onPoint(12)),
            playerWithLocations(PlayerColor.BLACK),
            PlayerColor.WHITE
        );
        final GameSession session = GameSession.restoreStable(GameMode.STANDARD, state);
        controller = new GameControllerImpl(view, fixedDice(3, 5), new FixedLoadRepository(session));

        controller.onContinueRequested();
        controller.onDiceRolled();

        assertEquals(true, view.lastViewState.getWhiteBar().isSourceSelectable());
        assertEquals(false, view.lastViewState.getPoint(12).isSourceSelectable());
        assertEquals(false, view.lastViewState.isOutsideSelectionEnabled());
    }

    @Test
    void blockedMoveShouldNotifyAndLeaveStateUnchanged() {
        controller = new GameControllerImpl(view, fixedDice(3, 5));
        controller.onStandardGameRequested();
        controller.onDiceRolled();
        final GameState before = controller.getCurrentState();

        controller.onCheckerSelected(1);
        controller.onDestinationSelected(6);

        assertEquals("Mossa non valida.", view.lastMessage);
        assertEquals("Mossa non valida.", view.lastViewState.getMessage());
        assertEquals(false, view.lastViewState.hasSelectedSource());
        assertEquals(2, controller.getCurrentState().getMovesRemaining());
        assertEquals(2, before.getWhitePlayer().countCheckersOnPoint(1));
        assertEquals(2, controller.getCurrentState().getWhitePlayer().countCheckersOnPoint(1));
    }

    @Test
    void unreachableDestinationShouldNotifyInvalidMove() {
        controller = new GameControllerImpl(view, fixedDice(3, 5));
        controller.onStandardGameRequested();
        controller.onDiceRolled();

        controller.onCheckerSelected(1);
        controller.onDestinationSelected(10);

        assertEquals("Mossa non valida.", view.lastMessage);
        assertEquals(2, controller.getCurrentState().getMovesRemaining());
    }

    @Test
    void enteringExternalCheckerShouldPlaceItOnEntryPoint() {
        controller = new GameControllerImpl(view, fixedDice(3, 5));
        controller.onTevlaGameRequested();
        controller.onDiceRolled();

        controller.onExternalCheckerSelected();
        controller.onDestinationSelected(3);

        assertEquals(1, controller.getCurrentState().getWhitePlayer().countCheckersOnPoint(3));
        assertEquals(TEVLA_OUTSIDE_CHECKERS - 1,
            controller.getCurrentState().getWhitePlayer().countCheckersByKind(CheckerLocation.Kind.OUTSIDE_BOARD));
        assertEquals(1, controller.getCurrentState().getMovesRemaining());
    }

    @Test
    void aceyDeuceyChoiceShouldExposeLegalBackwardDoubleValuesInViewState() {
        controller = new GameControllerImpl(view, fixedDice(1, 2));
        controller.onTevlaGameRequested();
        controller.onDiceRolled();

        controller.onCheckerSelected(1);
        controller.onDestinationSelected(2);
        controller.onCheckerSelected(2);
        controller.onDestinationSelected(4);

        assertEquals(GamePhase.CHOOSING_BACKWARD_DOUBLE, controller.getCurrentState().getPhase());
        assertEquals(true, view.lastViewState.isBackwardDoubleChoiceVisible());
        assertEquals(false, view.lastViewState.getLegalBackwardDoubleValues().isEmpty());
    }

    @Test
    void selectingDestinationBeforeRollingShouldNotify() {
        controller.onStandardGameRequested();

        controller.onDestinationSelected(4);

        assertEquals("Lancia prima i dadi.", view.lastMessage);
    }

    @Test
    void turnShouldNotEndAutomaticallyAfterConsumingAllDice() {
        controller = new GameControllerImpl(view, fixedDice(3, 5));
        controller.onStandardGameRequested();
        controller.onDiceRolled();

        controller.onCheckerSelected(1);
        controller.onDestinationSelected(4);    // consuma il dado 3
        controller.onCheckerSelected(12);
        controller.onDestinationSelected(17);   // consuma il dado 5

        // Nessun passaggio automatico: il turno e' concluso ma tocca ancora al
        // Bianco, in attesa che confermi la giocata o annulli le mosse.
        assertEquals(0, controller.getCurrentState().getMovesRemaining());
        assertEquals(GamePhase.TURN_FINISHED, controller.getCurrentState().getPhase());
        assertEquals(PlayerColor.WHITE, controller.getCurrentState().getCurrentPlayer());
    }

    @Test
    void confirmingCompletedTurnShouldPassToOpponent() {
        controller = new GameControllerImpl(view, fixedDice(3, 5));
        controller.onStandardGameRequested();
        controller.onDiceRolled();
        controller.onCheckerSelected(1);
        controller.onDestinationSelected(4);
        controller.onCheckerSelected(12);
        controller.onDestinationSelected(17);

        controller.onTurnConfirmed();

        assertEquals(GamePhase.WAITING_FOR_ROLL, controller.getCurrentState().getPhase());
        assertEquals(PlayerColor.BLACK, controller.getCurrentState().getCurrentPlayer());
    }

    @Test
    void confirmingTurnWithPlayableMovesLeftShouldBeRejected() {
        controller = new GameControllerImpl(view, fixedDice(3, 5));
        controller.onStandardGameRequested();
        controller.onDiceRolled();
        controller.onCheckerSelected(1);
        controller.onDestinationSelected(4);    // resta ancora il dado 5 da giocare

        controller.onTurnConfirmed();

        assertEquals("Gioca tutte le mosse disponibili prima di confermare.", view.lastMessage);
        assertEquals(GamePhase.PLAYING_REGULAR_MOVES, controller.getCurrentState().getPhase());
        assertEquals(PlayerColor.WHITE, controller.getCurrentState().getCurrentPlayer());
    }

    @Test
    void confirmingTurnBeforeRollingShouldNotify() {
        controller.onStandardGameRequested();

        controller.onTurnConfirmed();

        assertEquals("Lancia prima i dadi.", view.lastMessage);
    }

    @Test
    void undoingAfterLastMoveShouldRestoreTheTurn() {
        controller = new GameControllerImpl(view, fixedDice(3, 5));
        controller.onStandardGameRequested();
        controller.onDiceRolled();
        controller.onCheckerSelected(1);
        controller.onDestinationSelected(4);
        controller.onCheckerSelected(12);
        controller.onDestinationSelected(17);   // turno con i dadi esauriti

        controller.onUndoRequested();

        // L'ultima mossa è annullata: il dado 5 torna disponibile e il turno resta al Bianco.
        assertEquals(1, controller.getCurrentState().getMovesRemaining());
        assertEquals(5, controller.getCurrentState().getWhitePlayer().countCheckersOnPoint(12));
        assertEquals(GamePhase.PLAYING_REGULAR_MOVES, controller.getCurrentState().getPhase());
        assertEquals(PlayerColor.WHITE, controller.getCurrentState().getCurrentPlayer());
    }

    @Test
    void loadingSavedMidTurnShouldRestoreUndoableTurn() {
        final JsonGameSaveRepository repository = new JsonGameSaveRepository(tempDir.resolve("savegame.json"));
        controller = new GameControllerImpl(view, fixedDice(3, 5), repository);
        controller.onStandardGameRequested();
        controller.onDiceRolled();
        controller.onCheckerSelected(1);
        controller.onDestinationSelected(4);
        controller.onSaveRequested();
        final StubView restoredView = new StubView();
        final GameControllerImpl restoredController =
            new GameControllerImpl(restoredView, fixedDice(6, 6), repository);

        restoredController.onContinueRequested();

        assertEquals(GamePhase.PLAYING_REGULAR_MOVES, restoredController.getCurrentState().getPhase());
        assertEquals(1, restoredController.getCurrentState().getMovesRemaining());
        assertEquals(true, restoredView.lastViewState.isUndoEnabled());
        restoredController.onUndoRequested();
        assertEquals(2, restoredController.getCurrentState().getMovesRemaining());
        assertEquals(2, restoredController.getCurrentState().getWhitePlayer().countCheckersOnPoint(1));
    }

    @Test
    void viewObserverShouldNotExposeVoluntaryBackwardDoubleDecline() {
        assertThrows(NoSuchMethodException.class, () -> ViewObserver.class.getDeclaredMethod("onDeclineBackwardDouble"));
    }

    private static Dice fixedDice(final Integer... dieValues) {
        return new Dice(new FixedRandom(dieValues));
    }

    private static GameState waitingState(
        final Player whitePlayer,
        final Player blackPlayer,
        final PlayerColor currentPlayer
    ) {
        return new GameState(whitePlayer, blackPlayer, currentPlayer, GamePhase.WAITING_FOR_ROLL, null, 0, null);
    }

    private static Player playerWithLocations(final PlayerColor color, final CheckerLocation... occupiedLocations) {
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
