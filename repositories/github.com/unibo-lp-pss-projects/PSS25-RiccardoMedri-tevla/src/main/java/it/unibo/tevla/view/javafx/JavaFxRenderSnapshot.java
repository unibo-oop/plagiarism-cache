package it.unibo.tevla.view.javafx;
import it.unibo.tevla.viewstate.AreaViewState;
import it.unibo.tevla.viewstate.GameViewState;
import it.unibo.tevla.viewstate.PointViewState;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Fotografia JavaFX-free dei dati che la view concreta deve renderizzare.
 * Ogni istanza viene derivata da un solo `GameViewState`, cosi' un redraw non
 * riusa accidentalmente testi o punti appartenenti allo stato precedente.
 */
final class JavaFxRenderSnapshot {

    private static final String EMPTY_MESSAGE = "";
    private final String modeText;
    private final String activePlayerText;
    private final String phaseText;
    private final String rollText;
    private final String messageText;
    private final List<PointViewState> topRowPoints;
    private final List<PointViewState> bottomRowPoints;
    private final AreaViewState whiteBar;
    private final AreaViewState blackBar;
    private final AreaViewState whiteOutsideBoard;
    private final AreaViewState blackOutsideBoard;
    private final AreaViewState whiteBorneOff;
    private final AreaViewState blackBorneOff;

    private JavaFxRenderSnapshot(final GameViewState state) {
        final GameViewState checkedState = Objects.requireNonNull(state, "Lo stato visuale non puo' essere nullo.");
        this.modeText = checkedState.getModeText();
        this.activePlayerText = checkedState.getActivePlayerText();
        this.phaseText = checkedState.getPhaseText();
        this.rollText = checkedState.getRollText();
        this.messageText = checkedState.getMessage() == null ? EMPTY_MESSAGE : checkedState.getMessage();
        this.topRowPoints = mapPoints(checkedState, BoardPointLayout.topRowPoints());
        this.bottomRowPoints = mapPoints(checkedState, BoardPointLayout.bottomRowPoints());
        this.whiteBar = checkedState.getWhiteBar();
        this.blackBar = checkedState.getBlackBar();
        this.whiteOutsideBoard = checkedState.getWhiteOutsideBoard();
        this.blackOutsideBoard = checkedState.getBlackOutsideBoard();
        this.whiteBorneOff = checkedState.getWhiteBorneOff();
        this.blackBorneOff = checkedState.getBlackBorneOff();
    }

    /**
     * Crea una fotografia renderizzabile a partire dallo stato visuale corrente.
     *
     * @param state stato visualizzabile prodotto dal Controller
     * @return fotografia JavaFX-free per il render della view
     */
    static JavaFxRenderSnapshot from(final GameViewState state) {
        return new JavaFxRenderSnapshot(state);
    }

    String getModeText() {
        return modeText;
    }

    String getActivePlayerText() {
        return activePlayerText;
    }

    String getPhaseText() {
        return phaseText;
    }

    String getRollText() {
        return rollText;
    }

    String getMessageText() {
        return messageText;
    }

    List<PointViewState> getTopRowPoints() {
        return topRowPoints;
    }

    List<PointViewState> getBottomRowPoints() {
        return bottomRowPoints;
    }

    AreaViewState getWhiteBar() {
        return whiteBar;
    }

    AreaViewState getBlackBar() {
        return blackBar;
    }

    AreaViewState getWhiteOutsideBoard() {
        return whiteOutsideBoard;
    }

    AreaViewState getBlackOutsideBoard() {
        return blackOutsideBoard;
    }

    AreaViewState getWhiteBorneOff() {
        return whiteBorneOff;
    }

    AreaViewState getBlackBorneOff() {
        return blackBorneOff;
    }

    /**
     * Restituisce un punto per identificativo cercandolo nella disposizione visuale.
     *
     * @param pointIdentifier identificativo del punto
     * @return punto renderizzabile
     * @throws IllegalArgumentException se il punto non appartiene alla board visuale
     */
    PointViewState getPoint(final int pointIdentifier) {
        for (final PointViewState point : topRowPoints) {
            if (point.getIdentifier() == pointIdentifier) {
                return point;
            }
        }
        for (final PointViewState point : bottomRowPoints) {
            if (point.getIdentifier() == pointIdentifier) {
                return point;
            }
        }
        throw new IllegalArgumentException("Il punto richiesto non appartiene alla board visuale.");
    }

    @Override
    public String toString() {
        return "JavaFxRenderSnapshot{modeText=" + modeText
            + ", activePlayerText=" + activePlayerText
            + ", phaseText=" + phaseText
            + ", rollText=" + rollText
            + ", messageText=" + messageText
            + ", topRowPoints=" + topRowPoints
            + ", bottomRowPoints=" + bottomRowPoints
            + ", whiteBar=" + whiteBar
            + ", blackBar=" + blackBar
            + ", whiteOutsideBoard=" + whiteOutsideBoard
            + ", blackOutsideBoard=" + blackOutsideBoard
            + ", whiteBorneOff=" + whiteBorneOff
            + ", blackBorneOff=" + blackBorneOff
            + "}";
    }

    private static List<PointViewState> mapPoints(final GameViewState state, final List<Integer> pointIdentifiers) {
        final List<PointViewState> points = new ArrayList<>();
        for (final int pointIdentifier : pointIdentifiers) {
            points.add(state.getPoint(pointIdentifier));
        }
        return List.copyOf(points);
    }
}
