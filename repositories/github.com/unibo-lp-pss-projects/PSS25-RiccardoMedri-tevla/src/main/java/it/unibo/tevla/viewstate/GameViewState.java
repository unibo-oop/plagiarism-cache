package it.unibo.tevla.viewstate;

import java.util.List;
import java.util.Objects;

/**
 * Fotografia immutabile dello stato renderizzabile dalla View.
 */
public final class GameViewState {

    private static final int POINT_COUNT = 24;
    private static final int FIRST_POINT_IDENTIFIER = 1;

    private final String modeText;
    private final String activePlayerText;
    private final String activeCheckerStyleClass;
    private final String phaseText;
    private final String phaseInstructionText;
    private final String rollText;
    private final List<Integer> diceValues;
    private final List<PointViewState> points;
    private final AreaViewState whiteBar;
    private final AreaViewState blackBar;
    private final AreaViewState whiteBorneOff;
    private final AreaViewState blackBorneOff;
    private final AreaViewState whiteOutsideBoard;
    private final AreaViewState blackOutsideBoard;
    private final String message;
    private final boolean rollEnabled;
    private final boolean moveInputEnabled;
    private final boolean barSelectionEnabled;
    private final boolean outsideSelectionEnabled;
    private final boolean bearingOffEnabled;
    private final boolean backwardDoubleChoiceVisible;
    private final boolean hasSelectedSource;
    private final boolean undoEnabled;
    private final boolean confirmEnabled;
    private final boolean bearOffZoneEnabled;
    private final List<Integer> legalBackwardDoubleValues;

    /**
     * Crea lo stato visualizzabile della partita.
     *
     * @param data dati principali di intestazione e stato
     * @param areas aree speciali del tavoliere
     * @param commands stato dei comandi disponibili per la View
     * @throws NullPointerException se dati, aree, comandi o campi obbligatori sono nulli
     * @throws IllegalArgumentException se la lista dei punti non contiene i punti 1..24 in ordine
     */
    public GameViewState(
        final GameViewStateData data,
        final GameViewAreas areas,
        final GameViewCommands commands
    ) {
        final GameViewStateData checkedData =
            Objects.requireNonNull(data, "I dati visuali non possono essere nulli.");
        final GameViewAreas checkedAreas =
            Objects.requireNonNull(areas, "Le aree visuali non possono essere nulle.");
        final GameViewCommands checkedCommands =
            Objects.requireNonNull(commands, "Lo stato dei comandi non puo' essere nullo.");
        this.modeText = requireText(checkedData.modeText(), "La modalita' visuale non puo' essere nulla.");
        this.activePlayerText = requireText(
            checkedData.activePlayerText(),
            "Il giocatore attivo visuale non puo' essere nullo."
        );
        this.activeCheckerStyleClass = requireText(
            checkedData.activeCheckerStyleClass(),
            "La classe CSS del giocatore attivo non puo' essere nulla."
        );
        this.phaseText = requireText(checkedData.phaseText(), "La fase visuale non puo' essere nulla.");
        this.phaseInstructionText = requireText(
            checkedData.phaseInstructionText(),
            "L'istruzione della fase non puo' essere nulla."
        );
        this.rollText = requireText(checkedData.rollText(), "Il testo del lancio non puo' essere nullo.");
        this.diceValues = List.copyOf(
            Objects.requireNonNull(checkedData.diceValues(), "I valori dei dadi non possono essere nulli.")
        );
        this.points = List.copyOf(validatePoints(checkedData.points()));
        this.whiteBar = Objects.requireNonNull(checkedAreas.whiteBar(), "La barra del bianco non puo' essere nulla.");
        this.blackBar = Objects.requireNonNull(checkedAreas.blackBar(), "La barra del nero non puo' essere nulla.");
        this.whiteBorneOff = Objects.requireNonNull(
            checkedAreas.whiteBorneOff(),
            "L'area uscita del bianco non puo' essere nulla."
        );
        this.blackBorneOff = Objects.requireNonNull(
            checkedAreas.blackBorneOff(),
            "L'area uscita del nero non puo' essere nulla."
        );
        this.whiteOutsideBoard = Objects.requireNonNull(
            checkedAreas.whiteOutsideBoard(),
            "L'area fuori tavolo del bianco non puo' essere nulla."
        );
        this.blackOutsideBoard = Objects.requireNonNull(
            checkedAreas.blackOutsideBoard(),
            "L'area fuori tavolo del nero non puo' essere nulla."
        );
        this.message = checkedData.message();
        this.rollEnabled = checkedCommands.rollEnabled();
        this.moveInputEnabled = checkedCommands.moveInputEnabled();
        this.barSelectionEnabled = checkedCommands.barSelectionEnabled();
        this.outsideSelectionEnabled = checkedCommands.outsideSelectionEnabled();
        this.bearingOffEnabled = checkedCommands.bearingOffEnabled();
        this.backwardDoubleChoiceVisible = checkedCommands.backwardDoubleChoiceVisible();
        this.hasSelectedSource = checkedCommands.hasSelectedSource();
        this.undoEnabled = checkedCommands.undoEnabled();
        this.confirmEnabled = checkedCommands.confirmEnabled();
        this.bearOffZoneEnabled = checkedCommands.bearOffZoneEnabled();
        this.legalBackwardDoubleValues = List.copyOf(checkedCommands.legalBackwardDoubleValues());
    }

    public String getModeText() {
        return modeText;
    }

    public String getActivePlayerText() {
        return activePlayerText;
    }

    public String getActiveCheckerStyleClass() {
        return activeCheckerStyleClass;
    }

    public String getPhaseText() {
        return phaseText;
    }

    public String getPhaseInstructionText() {
        return phaseInstructionText;
    }

    public String getRollText() {
        return rollText;
    }

    public List<Integer> getDiceValues() {
        return diceValues;
    }

    public List<PointViewState> getPoints() {
        return points;
    }

    /**
     * Restituisce lo stato visualizzabile di un punto del tavoliere.
     *
     * @param pointIdentifier identificativo del punto
     * @return stato del punto richiesto
     * @throws IllegalArgumentException se l'identificativo non appartiene al tavoliere
     */
    public PointViewState getPoint(final int pointIdentifier) {
        validateIdentifier(pointIdentifier);
        return points.get(pointIdentifier - FIRST_POINT_IDENTIFIER);
    }

    public AreaViewState getWhiteBar() {
        return whiteBar;
    }

    public AreaViewState getBlackBar() {
        return blackBar;
    }

    public AreaViewState getWhiteBorneOff() {
        return whiteBorneOff;
    }

    public AreaViewState getBlackBorneOff() {
        return blackBorneOff;
    }

    public AreaViewState getWhiteOutsideBoard() {
        return whiteOutsideBoard;
    }

    public AreaViewState getBlackOutsideBoard() {
        return blackOutsideBoard;
    }

    public String getMessage() {
        return message;
    }

    public boolean isRollEnabled() {
        return rollEnabled;
    }

    public boolean isMoveInputEnabled() {
        return moveInputEnabled;
    }

    public boolean isBarSelectionEnabled() {
        return barSelectionEnabled;
    }

    public boolean isOutsideSelectionEnabled() {
        return outsideSelectionEnabled;
    }

    public boolean isBearingOffEnabled() {
        return bearingOffEnabled;
    }

    public boolean isBackwardDoubleChoiceVisible() {
        return backwardDoubleChoiceVisible;
    }

    public boolean hasSelectedSource() {
        return hasSelectedSource;
    }

    public boolean isUndoEnabled() {
        return undoEnabled;
    }

    public boolean isConfirmEnabled() {
        return confirmEnabled;
    }

    public boolean isBearOffZoneEnabled() {
        return bearOffZoneEnabled;
    }

    public List<Integer> getLegalBackwardDoubleValues() {
        return legalBackwardDoubleValues;
    }

    @Override
    public String toString() {
        return "GameViewState{modeText=" + modeText
            + ", activePlayerText=" + activePlayerText
            + ", activeCheckerStyleClass=" + activeCheckerStyleClass
            + ", phaseText=" + phaseText
            + ", phaseInstructionText=" + phaseInstructionText
            + ", rollText=" + rollText
            + ", diceValues=" + diceValues
            + ", points=" + points
            + ", message=" + message
            + ", rollEnabled=" + rollEnabled
            + ", moveInputEnabled=" + moveInputEnabled
            + ", hasSelectedSource=" + hasSelectedSource
            + ", undoEnabled=" + undoEnabled
            + ", confirmEnabled=" + confirmEnabled
            + ", bearOffZoneEnabled=" + bearOffZoneEnabled
            + ", legalBackwardDoubleValues=" + legalBackwardDoubleValues
            + "}";
    }

    private static List<PointViewState> validatePoints(final List<PointViewState> points) {
        final List<PointViewState> checkedPoints = List.copyOf(
            Objects.requireNonNull(points, "Gli stati dei punti non possono essere nulli.")
        );
        if (checkedPoints.size() != POINT_COUNT) {
            throw new IllegalArgumentException("Lo stato visuale deve contenere 24 punti.");
        }
        for (int index = 0; index < POINT_COUNT; index++) {
            final int expectedIdentifier = FIRST_POINT_IDENTIFIER + index;
            if (checkedPoints.get(index).getIdentifier() != expectedIdentifier) {
                throw new IllegalArgumentException("Gli stati dei punti devono essere ordinati da 1 a 24.");
            }
        }
        return checkedPoints;
    }

    private static String requireText(final String value, final String message) {
        return Objects.requireNonNull(value, message);
    }

    private static void validateIdentifier(final int identifier) {
        if (identifier < FIRST_POINT_IDENTIFIER || identifier > POINT_COUNT) {
            throw new IllegalArgumentException("L'identificativo del punto deve essere compreso tra 1 e 24.");
        }
    }
}
