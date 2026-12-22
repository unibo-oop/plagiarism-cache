package it.unibo.tevla.controller;

import it.unibo.tevla.model.board.Point;
import it.unibo.tevla.model.dice.Roll;
import it.unibo.tevla.model.game.GameMode;
import it.unibo.tevla.model.game.GamePhase;
import it.unibo.tevla.model.game.GameState;
import it.unibo.tevla.model.player.CheckerLocation;
import it.unibo.tevla.model.player.Player;
import it.unibo.tevla.model.player.PlayerColor;
import it.unibo.tevla.viewstate.AreaViewState;
import it.unibo.tevla.viewstate.GameOverViewState;
import it.unibo.tevla.viewstate.GameViewAreas;
import it.unibo.tevla.viewstate.GameViewCommands;
import it.unibo.tevla.viewstate.GameViewState;
import it.unibo.tevla.viewstate.GameViewStateData;
import it.unibo.tevla.viewstate.HintsViewState;
import it.unibo.tevla.viewstate.PointViewState;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Converte lo stato del Model in una fotografia pronta per il rendering.
 */
public final class GameViewStateMapper {

    private static final String CHECKER_LIGHT = "checker-light";
    private static final String CHECKER_DARK = "checker-dark";
    private static final String EMPTY_TEXT = "";
    private static final String EMPTY_ROLL_TEXT = "Dadi: -";
    private static final String ROLL_SEPARATOR = " e ";
    private static final String WAITING_INSTRUCTION = "Lancia i dadi per iniziare il turno.";
    private static final String SELECT_SOURCE_INSTRUCTION = "Seleziona una pedina da muovere.";
    private static final String SELECT_BAR_INSTRUCTION = "Devi prima rientrare le pedine dalla barra.";
    private static final String SELECT_DESTINATION_INSTRUCTION =
        "Scegli una destinazione evidenziata o porta fuori la pedina.";
    private static final String BACKWARD_DOUBLE_INSTRUCTION = "Scegli il valore del doppio da giocare all'indietro.";
    private static final String TURN_FINISHED_INSTRUCTION = "Mosse esaurite: conferma la giocata o annulla le mosse.";
    private static final String GAME_OVER_INSTRUCTION = "La partita e' terminata.";
    private static final int EMPTY_DIE_VALUE = 0;

    private GameViewStateMapper() {
    }

    /**
     * Converte lo stato del Model in ViewState usando solo dati gia' calcolati dal Controller.
     *
     * @param state stato autoritativo della partita
     * @param mode modalita' corrente
     * @param selectedSource sorgente gia' selezionata dal Controller, o {@code null}
     * @param message messaggio da mostrare, o {@code null}
     * @param undoEnabled {@code true} se c'e' almeno una mossa annullabile nel turno
     * @param confirmEnabled {@code true} se il turno puo' essere confermato
     * @param hintsViewState hint JavaFX-free gia' convertiti per la View
     * @param legalBackwardDoubleValues valori di doppio all'indietro selezionabili
     * @param legalSourceLocations sorgenti che hanno almeno una destinazione legale
     * @return stato visualizzabile
     * @throws NullPointerException se stato, modalita', hint o collezioni obbligatorie sono nulli
     */
    public static GameViewState from(
        final GameState state,
        final GameMode mode,
        final CheckerLocation selectedSource,
        final String message,
        final boolean undoEnabled,
        final boolean confirmEnabled,
        final HintsViewState hintsViewState,
        final List<Integer> legalBackwardDoubleValues,
        final Collection<CheckerLocation> legalSourceLocations
    ) {
        final GameState checkedState = Objects.requireNonNull(state, "Lo stato non puo' essere nullo.");
        final GameMode checkedMode = Objects.requireNonNull(mode, "La modalita' non puo' essere nulla.");
        final HintsViewState checkedHints =
            Objects.requireNonNull(hintsViewState, "Gli hint visuali delle mosse non possono essere nulli.");
        final List<Integer> checkedLegalBackwardDoubleValues = List.copyOf(
            Objects.requireNonNull(
                legalBackwardDoubleValues,
                "I valori del doppio all'indietro non possono essere nulli."
            )
        );
        final Set<CheckerLocation> checkedLegalSourceLocations = Set.copyOf(
            Objects.requireNonNull(legalSourceLocations, "Le sorgenti selezionabili non possono essere nulle.")
        );
        final GameViewStateData data = new GameViewStateData(
            describeMode(checkedMode),
            describeColor(checkedState.getCurrentPlayer()),
            checkerStyleClass(checkedState.getCurrentPlayer()),
            describePhase(checkedState.getPhase()),
            describePhaseInstruction(checkedState, selectedSource),
            describeRoll(checkedState.getCurrentRoll()),
            diceValues(checkedState.getCurrentRoll()),
            mapPoints(
                checkedState,
                selectedSource,
                checkedHints,
                checkedLegalSourceLocations
            ),
            message
        );
        return new GameViewState(
            data,
            mapAreas(checkedState, selectedSource, checkedLegalSourceLocations),
            mapCommands(
                checkedState,
                selectedSource,
                undoEnabled,
                confirmEnabled,
                checkedHints,
                checkedLegalBackwardDoubleValues,
                checkedLegalSourceLocations
            )
        );
    }

    /**
     * Converte il vincitore in stato visualizzabile per la schermata di fine partita.
     *
     * @param winner vincitore della partita
     * @return stato visualizzabile di fine partita
     */
    public static GameOverViewState gameOver(final PlayerColor winner) {
        final PlayerColor checkedWinner = Objects.requireNonNull(winner, "Il vincitore non puo' essere nullo.");
        return new GameOverViewState(describeColor(checkedWinner), checkerStyleClass(checkedWinner));
    }

    private static List<PointViewState> mapPoints(
        final GameState state,
        final CheckerLocation selectedSource,
        final HintsViewState hintsViewState,
        final Set<CheckerLocation> legalSourceLocations
    ) {
        final List<PointViewState> points = new ArrayList<>();
        for (int identifier = Point.FIRST_IDENTIFIER; identifier <= Point.LAST_IDENTIFIER; identifier++) {
            points.add(
                mapPoint(
                    state,
                    identifier,
                    selectedSource,
                    hintsViewState,
                    legalSourceLocations
                )
            );
        }
        return points;
    }

    private static PointViewState mapPoint(
        final GameState state,
        final int pointIdentifier,
        final CheckerLocation selectedSource,
        final HintsViewState hintsViewState,
        final Set<CheckerLocation> legalSourceLocations
    ) {
        final int whiteCheckers = state.getWhitePlayer().countCheckersOnPoint(pointIdentifier);
        final int blackCheckers = state.getBlackPlayer().countCheckersOnPoint(pointIdentifier);
        if (whiteCheckers > 0 && blackCheckers > 0) {
            throw new IllegalArgumentException("Uno stesso punto non puo' contenere pedine di entrambi i giocatori.");
        }
        final boolean selected = isSelectedPoint(selectedSource, pointIdentifier);
        final boolean legalDestination = hintsViewState.isLegalDestination(pointIdentifier);
        if (whiteCheckers > 0) {
            return occupiedPoint(
                state,
                pointIdentifier,
                PlayerColor.WHITE,
                whiteCheckers,
                selectedSource,
                selected,
                legalDestination,
                legalSourceLocations
            );
        }
        if (blackCheckers > 0) {
            return occupiedPoint(
                state,
                pointIdentifier,
                PlayerColor.BLACK,
                blackCheckers,
                selectedSource,
                selected,
                legalDestination,
                legalSourceLocations
            );
        }
        return new PointViewState(pointIdentifier, EMPTY_TEXT, EMPTY_TEXT, 0, false, selected, legalDestination);
    }

    private static PointViewState occupiedPoint(
        final GameState state,
        final int pointIdentifier,
        final PlayerColor owner,
        final int checkerCount,
        final CheckerLocation selectedSource,
        final boolean selected,
        final boolean legalDestination,
        final Set<CheckerLocation> legalSourceLocations
    ) {
        final boolean selectable = isPointSourceSelectable(
            state,
            pointIdentifier,
            owner,
            selectedSource,
            legalSourceLocations
        );
        return new PointViewState(
            pointIdentifier,
            describeColor(owner),
            checkerStyleClass(owner),
            checkerCount,
            selectable,
            selected,
            legalDestination
        );
    }

    private static GameViewAreas mapAreas(
        final GameState state,
        final CheckerLocation selectedSource,
        final Set<CheckerLocation> legalSourceLocations
    ) {
        return new GameViewAreas(
            mapArea(
                state,
                PlayerColor.WHITE,
                CheckerLocation.Kind.BAR,
                "Barra bianco",
                selectedSource,
                legalSourceLocations
            ),
            mapArea(
                state,
                PlayerColor.BLACK,
                CheckerLocation.Kind.BAR,
                "Barra nero",
                selectedSource,
                legalSourceLocations
            ),
            mapArea(
                state,
                PlayerColor.WHITE,
                CheckerLocation.Kind.BORNE_OFF,
                "Uscite bianco",
                selectedSource,
                legalSourceLocations
            ),
            mapArea(
                state,
                PlayerColor.BLACK,
                CheckerLocation.Kind.BORNE_OFF,
                "Uscite nero",
                selectedSource,
                legalSourceLocations
            ),
            mapArea(
                state,
                PlayerColor.WHITE,
                CheckerLocation.Kind.OUTSIDE_BOARD,
                "Fuori bianco",
                selectedSource,
                legalSourceLocations
            ),
            mapArea(
                state,
                PlayerColor.BLACK,
                CheckerLocation.Kind.OUTSIDE_BOARD,
                "Fuori nero",
                selectedSource,
                legalSourceLocations
            )
        );
    }

    private static AreaViewState mapArea(
        final GameState state,
        final PlayerColor owner,
        final CheckerLocation.Kind kind,
        final String label,
        final CheckerLocation selectedSource,
        final Set<CheckerLocation> legalSourceLocations
    ) {
        final Player player = state.getPlayer(owner);
        final boolean activeOwner = owner.equals(state.getCurrentPlayer());
        final int checkerCount = player.countCheckersByKind(kind);
        final boolean selected = isSelectedArea(selectedSource, kind) && activeOwner;
        final boolean selectable = isAreaSourceSelectable(
            state,
            owner,
            kind,
            selectedSource,
            checkerCount,
            legalSourceLocations
        );
        return new AreaViewState(label, describeColor(owner), checkerStyleClass(owner), checkerCount, selectable, selected);
    }

    private static GameViewCommands mapCommands(
        final GameState state,
        final CheckerLocation selectedSource,
        final boolean undoEnabled,
        final boolean confirmEnabled,
        final HintsViewState hintsViewState,
        final List<Integer> legalBackwardDoubleValues,
        final Set<CheckerLocation> legalSourceLocations
    ) {
        final boolean moveInputEnabled = isMovePhase(state);
        final boolean hasSelectedSource = selectedSource != null;
        final boolean bearOffLegal = moveInputEnabled && hintsViewState.isBearOffLegal();
        return new GameViewCommands(
            GamePhase.WAITING_FOR_ROLL.equals(state.getPhase()),
            moveInputEnabled,
            isAreaCommandEnabled(state, CheckerLocation.Kind.BAR, selectedSource, legalSourceLocations),
            isAreaCommandEnabled(
                state,
                CheckerLocation.Kind.OUTSIDE_BOARD,
                selectedSource,
                legalSourceLocations
            ),
            bearOffLegal,
            GamePhase.CHOOSING_BACKWARD_DOUBLE.equals(state.getPhase()),
            hasSelectedSource,
            undoEnabled,
            confirmEnabled,
            bearOffLegal,
            legalBackwardDoubleValues
        );
    }

    private static boolean isPointSourceSelectable(
        final GameState state,
        final int pointIdentifier,
        final PlayerColor owner,
        final CheckerLocation selectedSource,
        final Set<CheckerLocation> legalSourceLocations
    ) {
        final boolean broadlySelectable = isMovePhase(state)
            && selectedSource == null
            && owner.equals(state.getCurrentPlayer());
        if (!broadlySelectable) {
            return false;
        }
        return legalSourceLocations.contains(CheckerLocation.onPoint(pointIdentifier));
    }

    private static boolean isAreaSourceSelectable(
        final GameState state,
        final PlayerColor owner,
        final CheckerLocation.Kind kind,
        final CheckerLocation selectedSource,
        final int checkerCount,
        final Set<CheckerLocation> legalSourceLocations
    ) {
        final boolean broadlySelectable = isMovePhase(state)
            && selectedSource == null
            && owner.equals(state.getCurrentPlayer())
            && checkerCount > 0
            && isSelectableArea(kind);
        if (!broadlySelectable) {
            return false;
        }
        return legalSourceLocations.contains(locationForSelectableArea(kind));
    }

    private static boolean isAreaCommandEnabled(
        final GameState state,
        final CheckerLocation.Kind kind,
        final CheckerLocation selectedSource,
        final Set<CheckerLocation> legalSourceLocations
    ) {
        return isAreaSourceSelectable(
            state,
            state.getCurrentPlayer(),
            kind,
            selectedSource,
            activeAreaCount(state, kind),
            legalSourceLocations
        );
    }

    private static int activeAreaCount(final GameState state, final CheckerLocation.Kind kind) {
        return state.getPlayer(state.getCurrentPlayer()).countCheckersByKind(kind);
    }

    private static boolean isMovePhase(final GameState state) {
        return GamePhase.PLAYING_REGULAR_MOVES.equals(state.getPhase())
            || GamePhase.PLAYING_BACKWARD_DOUBLE.equals(state.getPhase());
    }

    private static boolean isSelectableArea(final CheckerLocation.Kind kind) {
        return CheckerLocation.Kind.BAR.equals(kind) || CheckerLocation.Kind.OUTSIDE_BOARD.equals(kind);
    }

    private static CheckerLocation locationForSelectableArea(final CheckerLocation.Kind kind) {
        if (CheckerLocation.Kind.BAR.equals(kind)) {
            return CheckerLocation.onBar();
        }
        if (CheckerLocation.Kind.OUTSIDE_BOARD.equals(kind)) {
            return CheckerLocation.outsideBoard();
        }
        throw new IllegalArgumentException("L'area indicata non puo' essere selezionata come sorgente.");
    }

    private static boolean isSelectedPoint(final CheckerLocation selectedSource, final int pointIdentifier) {
        return selectedSource != null && selectedSource.isOnPoint()
            && selectedSource.getPointIdentifier() == pointIdentifier;
    }

    private static boolean isSelectedArea(final CheckerLocation selectedSource, final CheckerLocation.Kind kind) {
        return selectedSource != null && kind.equals(selectedSource.getKind());
    }

    private static String describeMode(final GameMode mode) {
        return switch (mode) {
            case STANDARD -> "Standard";
            case TEVLA -> "Tevla";
        };
    }

    private static String describeColor(final PlayerColor color) {
        return switch (color) {
            case WHITE -> "Bianco";
            case BLACK -> "Nero";
        };
    }

    private static String checkerStyleClass(final PlayerColor color) {
        return switch (color) {
            case WHITE -> CHECKER_LIGHT;
            case BLACK -> CHECKER_DARK;
        };
    }

    private static String describePhase(final GamePhase phase) {
        return switch (phase) {
            case WAITING_FOR_ROLL -> "Attesa lancio";
            case PLAYING_REGULAR_MOVES -> "Mosse ordinarie";
            case CHOOSING_BACKWARD_DOUBLE -> "Scelta doppio indietro";
            case PLAYING_BACKWARD_DOUBLE -> "Doppio indietro";
            case TURN_FINISHED -> "Turno concluso";
            case GAME_OVER -> "Partita terminata";
        };
    }

    private static String describePhaseInstruction(final GameState state, final CheckerLocation selectedSource) {
        return switch (state.getPhase()) {
            case WAITING_FOR_ROLL -> WAITING_INSTRUCTION;
            case PLAYING_REGULAR_MOVES, PLAYING_BACKWARD_DOUBLE -> describeMoveInstruction(state, selectedSource);
            case CHOOSING_BACKWARD_DOUBLE -> BACKWARD_DOUBLE_INSTRUCTION;
            case TURN_FINISHED -> TURN_FINISHED_INSTRUCTION;
            case GAME_OVER -> GAME_OVER_INSTRUCTION;
        };
    }

    private static String describeMoveInstruction(final GameState state, final CheckerLocation selectedSource) {
        if (selectedSource != null) {
            return SELECT_DESTINATION_INSTRUCTION;
        }
        if (activeAreaCount(state, CheckerLocation.Kind.BAR) > 0) {
            return SELECT_BAR_INSTRUCTION;
        }
        return SELECT_SOURCE_INSTRUCTION;
    }

    private static String describeRoll(final Roll roll) {
        if (roll == null) {
            return EMPTY_ROLL_TEXT;
        }
        return "Dadi: " + roll.getFirstValue() + ROLL_SEPARATOR + roll.getSecondValue();
    }

    private static List<Integer> diceValues(final Roll roll) {
        if (roll == null) {
            return List.of(EMPTY_DIE_VALUE, EMPTY_DIE_VALUE);
        }
        return List.of(roll.getFirstValue(), roll.getSecondValue());
    }
}
