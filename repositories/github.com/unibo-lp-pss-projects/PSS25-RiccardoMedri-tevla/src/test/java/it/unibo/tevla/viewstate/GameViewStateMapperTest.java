package it.unibo.tevla.viewstate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

class GameViewStateMapperTest {

    private static final String WHITE_TEXT = "Bianco";
    private static final String BLACK_TEXT = "Nero";
    private static final String WHITE_STYLE = "checker-light";
    private static final String BLACK_STYLE = "checker-dark";

    @Test
    void mappingStandardInitialStateShouldExposeGeneralGameInformation() {
        final GameState state = GameFactory.newGame(GameMode.STANDARD, PlayerColor.WHITE);

        final GameViewState viewState = map(state, GameMode.STANDARD);

        assertEquals("Standard", viewState.getModeText());
        assertEquals(WHITE_TEXT, viewState.getActivePlayerText());
        assertEquals(WHITE_STYLE, viewState.getActiveCheckerStyleClass());
        assertEquals("Attesa lancio", viewState.getPhaseText());
        assertEquals("Lancia i dadi per iniziare il turno.", viewState.getPhaseInstructionText());
        assertEquals("Dadi: -", viewState.getRollText());
        assertEquals(List.of(0, 0), viewState.getDiceValues());
        assertNull(viewState.getMessage());
        assertTrue(viewState.isRollEnabled());
        assertFalse(viewState.isMoveInputEnabled());
    }

    @Test
    void mappingStandardInitialStateShouldExposeTwentyFourPoints() {
        final GameState state = GameFactory.newGame(GameMode.STANDARD, PlayerColor.WHITE);

        final GameViewState viewState = map(state, GameMode.STANDARD);

        assertEquals(24, viewState.getPoints().size());
        assertEquals(1, viewState.getPoints().get(0).getIdentifier());
        assertEquals(24, viewState.getPoints().get(23).getIdentifier());
    }

    @Test
    void mappingStandardInitialStateShouldExposeCheckerCountsForOccupiedPoints() {
        final GameState state = GameFactory.newGame(GameMode.STANDARD, PlayerColor.WHITE);

        final GameViewState viewState = map(state, GameMode.STANDARD);

        assertPoint(viewState, 1, WHITE_TEXT, WHITE_STYLE, 2);
        assertPoint(viewState, 12, WHITE_TEXT, WHITE_STYLE, 5);
        assertPoint(viewState, 17, WHITE_TEXT, WHITE_STYLE, 3);
        assertPoint(viewState, 19, WHITE_TEXT, WHITE_STYLE, 5);
        assertPoint(viewState, 24, BLACK_TEXT, BLACK_STYLE, 2);
        assertPoint(viewState, 13, BLACK_TEXT, BLACK_STYLE, 5);
        assertPoint(viewState, 8, BLACK_TEXT, BLACK_STYLE, 3);
        assertPoint(viewState, 6, BLACK_TEXT, BLACK_STYLE, 5);
    }

    @Test
    void mappingStandardInitialStateShouldExposeEmptyPointsWithoutOwner() {
        final GameState state = GameFactory.newGame(GameMode.STANDARD, PlayerColor.WHITE);

        final GameViewState viewState = map(state, GameMode.STANDARD);

        assertPoint(viewState, 2, "", "", 0);
        assertPoint(viewState, 3, "", "", 0);
        assertPoint(viewState, 4, "", "", 0);
    }

    @Test
    void mappingStandardInitialStateShouldExposeEmptySpecialAreas() {
        final GameState state = GameFactory.newGame(GameMode.STANDARD, PlayerColor.WHITE);

        final GameViewState viewState = map(state, GameMode.STANDARD);

        assertArea(viewState.getWhiteBar(), "Barra bianco", WHITE_TEXT, WHITE_STYLE, 0);
        assertArea(viewState.getBlackBar(), "Barra nero", BLACK_TEXT, BLACK_STYLE, 0);
        assertArea(viewState.getWhiteBorneOff(), "Uscite bianco", WHITE_TEXT, WHITE_STYLE, 0);
        assertArea(viewState.getBlackBorneOff(), "Uscite nero", BLACK_TEXT, BLACK_STYLE, 0);
        assertArea(viewState.getWhiteOutsideBoard(), "Fuori bianco", WHITE_TEXT, WHITE_STYLE, 0);
        assertArea(viewState.getBlackOutsideBoard(), "Fuori nero", BLACK_TEXT, BLACK_STYLE, 0);
    }

    @Test
    void mappingTevlaInitialStateShouldExposeOutsideBoardCounts() {
        final GameState state = GameFactory.newGame(GameMode.TEVLA, PlayerColor.BLACK);

        final GameViewState viewState = map(state, GameMode.TEVLA);

        assertEquals("Tevla", viewState.getModeText());
        assertEquals(BLACK_TEXT, viewState.getActivePlayerText());
        assertArea(viewState.getWhiteOutsideBoard(), "Fuori bianco", WHITE_TEXT, WHITE_STYLE, 13);
        assertArea(viewState.getBlackOutsideBoard(), "Fuori nero", BLACK_TEXT, BLACK_STYLE, 13);
        assertPoint(viewState, 1, WHITE_TEXT, WHITE_STYLE, 2);
        assertPoint(viewState, 24, BLACK_TEXT, BLACK_STYLE, 2);
    }

    @Test
    void mappingMovePhaseShouldExposeSelectableSourcesAndCommandFlags() {
        final RuleSet ruleSet = new StandardRuleSet();
        final GameState initialState = ruleSet.createInitialState(PlayerColor.WHITE);
        final TurnManager manager = new TurnManager(initialState, new Roll(3, 5), ruleSet);

        final GameViewState viewState = map(
            manager.getCurrentState(),
            GameMode.STANDARD,
            Set.of(CheckerLocation.onPoint(1))
        );

        assertFalse(viewState.isRollEnabled());
        assertTrue(viewState.isMoveInputEnabled());
        assertTrue(viewState.getPoint(1).isSourceSelectable());
        assertFalse(viewState.getPoint(6).isSourceSelectable());
    }

    @Test
    void suppliedLegalSourcesShouldRestrictSelectablePoints() {
        final RuleSet ruleSet = new StandardRuleSet();
        final GameState initialState = ruleSet.createInitialState(PlayerColor.WHITE);
        final TurnManager manager = new TurnManager(initialState, new Roll(3, 5), ruleSet);

        final GameViewState viewState = map(
            manager.getCurrentState(),
            GameMode.STANDARD,
            Set.of(CheckerLocation.onPoint(1))
        );

        assertTrue(viewState.getPoint(1).isSourceSelectable());
        assertFalse(viewState.getPoint(12).isSourceSelectable());
    }

    @Test
    void suppliedLegalSourcesShouldRestrictSelectableAreas() {
        final GameState state = GameFactory.newGame(GameMode.TEVLA, PlayerColor.WHITE).withTurnProgress(
            GamePhase.PLAYING_REGULAR_MOVES,
            new Roll(3, 5),
            2
        );

        final GameViewState viewState = map(
            state,
            GameMode.TEVLA,
            Set.of(CheckerLocation.outsideBoard())
        );

        assertFalse(viewState.getPoint(1).isSourceSelectable());
        assertTrue(viewState.getWhiteOutsideBoard().isSourceSelectable());
        assertFalse(viewState.getWhiteBar().isSourceSelectable());
    }

    @Test
    void selectedPointShouldDisableNewSourcesWithoutLegalHints() {
        final RuleSet ruleSet = new StandardRuleSet();
        final GameState initialState = ruleSet.createInitialState(PlayerColor.WHITE);
        final TurnManager manager = new TurnManager(initialState, new Roll(3, 5), ruleSet);

        final GameViewState viewState = map(
            manager.getCurrentState(),
            GameMode.STANDARD,
            CheckerLocation.onPoint(1),
            null
        );

        assertTrue(viewState.hasSelectedSource());
        assertTrue(viewState.getPoint(1).isSelected());
        assertFalse(viewState.getPoint(1).isSourceSelectable());
        assertFalse(viewState.getPoint(4).isLegalDestination());
        assertFalse(viewState.isBearingOffEnabled());
    }

    @Test
    void suppliedHintsShouldExposeLegalDestinationsAndBearingOffCommand() {
        final RuleSet ruleSet = new StandardRuleSet();
        final GameState initialState = ruleSet.createInitialState(PlayerColor.WHITE);
        final TurnManager manager = new TurnManager(initialState, new Roll(3, 5), ruleSet);
        final HintsViewState hints = HintsViewState.of(Set.of(4), true);

        final GameViewState viewState = map(
            manager.getCurrentState(),
            GameMode.STANDARD,
            CheckerLocation.onPoint(1),
            null,
            hints
        );

        assertTrue(viewState.getPoint(4).isLegalDestination());
        assertFalse(viewState.getPoint(6).isLegalDestination());
        assertTrue(viewState.isBearingOffEnabled());
        assertTrue(viewState.isBearOffZoneEnabled());
    }

    @Test
    void suppliedBackwardDoubleValuesShouldBeExposedAsUnmodifiableViewStateData() {
        final GameState state = GameFactory.newGame(GameMode.TEVLA, PlayerColor.WHITE).withTurnProgress(
            GamePhase.CHOOSING_BACKWARD_DOUBLE,
            new Roll(1, 2),
            0
        );

        final GameViewState viewState = map(
            state,
            GameMode.TEVLA,
            null,
            null,
            HintsViewState.empty(),
            List.of(2, 4)
        );

        assertEquals(List.of(2, 4), viewState.getLegalBackwardDoubleValues());
        assertThrows(UnsupportedOperationException.class, () -> viewState.getLegalBackwardDoubleValues().add(6));
    }

    @Test
    void phaseInstructionShouldGuideTheCurrentTurnPhase() {
        final RuleSet ruleSet = new StandardRuleSet();
        final GameState initialState = ruleSet.createInitialState(PlayerColor.WHITE);
        final TurnManager manager = new TurnManager(initialState, new Roll(3, 5), ruleSet);
        final GameState choosingBackwardDouble = initialState.withTurnProgress(
            GamePhase.CHOOSING_BACKWARD_DOUBLE,
            new Roll(1, 2),
            0
        );
        final GameState turnFinished = initialState.withTurnProgress(GamePhase.TURN_FINISHED, new Roll(3, 5), 0);

        final GameViewState moveState = map(manager.getCurrentState(), GameMode.STANDARD);
        final GameViewState selectedState = map(
            manager.getCurrentState(),
            GameMode.STANDARD,
            CheckerLocation.onPoint(1),
            null
        );
        final GameViewState doubleChoiceState = map(choosingBackwardDouble, GameMode.TEVLA);
        final GameViewState finishedState = map(turnFinished, GameMode.STANDARD);

        assertEquals("Seleziona una pedina da muovere.", moveState.getPhaseInstructionText());
        assertEquals(
            "Scegli una destinazione evidenziata o porta fuori la pedina.",
            selectedState.getPhaseInstructionText()
        );
        assertEquals(
            "Scegli il valore del doppio da giocare all'indietro.",
            doubleChoiceState.getPhaseInstructionText()
        );
        assertEquals("Mosse esaurite: conferma la giocata o annulla le mosse.", finishedState.getPhaseInstructionText());
    }

    @Test
    void mappedPointListShouldNotBeModifiable() {
        final GameState state = GameFactory.newGame(GameMode.STANDARD, PlayerColor.WHITE);
        final GameViewState viewState = map(state, GameMode.STANDARD);
        final List<PointViewState> points = viewState.getPoints();

        assertThrows(UnsupportedOperationException.class, () -> points.add(new PointViewState(1, "", "", 0, false, false)));
    }

    @Test
    void viewStateDataShouldDefensivelyCopyDiceValues() {
        final List<Integer> diceValues = new ArrayList<>(List.of(0, 0));
        final GameViewStateData data = new GameViewStateData(
            "Standard",
            WHITE_TEXT,
            WHITE_STYLE,
            "Attesa lancio",
            "Lancia i dadi per iniziare il turno.",
            "Dadi: -",
            diceValues,
            List.of(new PointViewState(1, "", "", 0, false, false)),
            null
        );

        diceValues.add(6);

        assertEquals(List.of(0, 0), data.diceValues());
        assertThrows(UnsupportedOperationException.class, () -> data.diceValues().add(6));
    }

    @Test
    void viewStateDataShouldDefensivelyCopyPoints() {
        final List<PointViewState> points = new ArrayList<>();
        points.add(new PointViewState(1, "", "", 0, false, false));
        final GameViewStateData data = new GameViewStateData(
            "Standard",
            WHITE_TEXT,
            WHITE_STYLE,
            "Attesa lancio",
            "Lancia i dadi per iniziare il turno.",
            "Dadi: -",
            List.of(0, 0),
            points,
            null
        );

        points.add(new PointViewState(2, "", "", 0, false, false));

        assertEquals(1, data.points().size());
        assertThrows(
            UnsupportedOperationException.class,
            () -> data.points().add(new PointViewState(2, "", "", 0, false, false))
        );
    }

    @Test
    void mapperShouldAcceptOptionalMessage() {
        final GameState state = GameFactory.newGame(GameMode.STANDARD, PlayerColor.WHITE);

        final GameViewState viewState = map(state, GameMode.STANDARD, "Turno di WHITE");

        assertEquals("Turno di WHITE", viewState.getMessage());
    }

    @Test
    void viewStateShouldRejectPointListWithWrongSize() {
        final List<PointViewState> points = List.of(new PointViewState(1, "", "", 0, false, false));
        final GameViewStateData data = new GameViewStateData(
            "Standard",
            WHITE_TEXT,
            WHITE_STYLE,
            "Attesa lancio",
            "Lancia i dadi per iniziare il turno.",
            "Dadi: -",
            List.of(0, 0),
            points,
            null
        );

        assertThrows(IllegalArgumentException.class, () -> new GameViewState(
            data,
            emptyAreas(),
            new GameViewCommands(true, false, false, false, false, false, false, false, false, false)
        ));
    }

    private static GameViewAreas emptyAreas() {
        return new GameViewAreas(
            new AreaViewState("Barra bianco", WHITE_TEXT, WHITE_STYLE, 0, false, false),
            new AreaViewState("Barra nero", BLACK_TEXT, BLACK_STYLE, 0, false, false),
            new AreaViewState("Uscite bianco", WHITE_TEXT, WHITE_STYLE, 0, false, false),
            new AreaViewState("Uscite nero", BLACK_TEXT, BLACK_STYLE, 0, false, false),
            new AreaViewState("Fuori bianco", WHITE_TEXT, WHITE_STYLE, 0, false, false),
            new AreaViewState("Fuori nero", BLACK_TEXT, BLACK_STYLE, 0, false, false)
        );
    }

    private static GameViewState map(final GameState state, final GameMode mode) {
        return map(state, mode, (String) null);
    }

    private static GameViewState map(final GameState state, final GameMode mode, final String message) {
        return map(state, mode, null, message);
    }

    private static GameViewState map(
            final GameState state,
            final GameMode mode,
            final Set<CheckerLocation> legalSources) {
        return map(state, mode, null, null, HintsViewState.empty(), List.of(), legalSources);
    }

    private static GameViewState map(
            final GameState state,
            final GameMode mode,
            final CheckerLocation selectedSource,
            final String message) {
        return map(state, mode, selectedSource, message, HintsViewState.empty(), List.of(), Set.of());
    }

    private static GameViewState map(
            final GameState state,
            final GameMode mode,
            final CheckerLocation selectedSource,
            final String message,
            final HintsViewState hints) {
        return map(state, mode, selectedSource, message, hints, List.of(), Set.of());
    }

    private static GameViewState map(
            final GameState state,
            final GameMode mode,
            final CheckerLocation selectedSource,
            final String message,
            final HintsViewState hints,
            final List<Integer> legalBackwardDoubleValues) {
        return map(state, mode, selectedSource, message, hints, legalBackwardDoubleValues, Set.of());
    }

    private static GameViewState map(
            final GameState state,
            final GameMode mode,
            final CheckerLocation selectedSource,
            final String message,
            final HintsViewState hints,
            final List<Integer> legalBackwardDoubleValues,
            final Set<CheckerLocation> legalSources) {
        return GameViewStateMapper.from(
            state,
            mode,
            selectedSource,
            message,
            false,
            false,
            hints,
            legalBackwardDoubleValues,
            legalSources
        );
    }

    private static void assertPoint(
            final GameViewState viewState,
            final int pointIdentifier,
            final String expectedOwnerText,
            final String expectedCheckerStyleClass,
            final int expectedCheckerCount) {
        final PointViewState point = viewState.getPoint(pointIdentifier);

        assertEquals(pointIdentifier, point.getIdentifier());
        assertEquals(expectedOwnerText, point.getOwnerText());
        assertEquals(expectedCheckerStyleClass, point.getCheckerStyleClass());
        assertEquals(expectedCheckerCount, point.getCheckerCount());
        if (expectedCheckerCount == 0) {
            assertFalse(point.hasCheckers());
        }
    }

    private static void assertArea(
            final AreaViewState area,
            final String expectedLabel,
            final String expectedOwnerText,
            final String expectedCheckerStyleClass,
            final int expectedCheckerCount) {
        assertEquals(expectedLabel, area.getLabel());
        assertEquals(expectedOwnerText, area.getOwnerText());
        assertEquals(expectedCheckerStyleClass, area.getCheckerStyleClass());
        assertEquals(expectedCheckerCount, area.getCheckerCount());
    }
}
