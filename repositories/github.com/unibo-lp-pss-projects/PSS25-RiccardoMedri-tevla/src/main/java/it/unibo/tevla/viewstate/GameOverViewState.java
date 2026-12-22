package it.unibo.tevla.viewstate;

import java.util.Objects;

/**
 * Stato visualizzabile della schermata di fine partita.
 */
public final class GameOverViewState {

    private final String winnerText;
    private final String winnerCheckerStyleClass;

    /**
     * Crea lo stato visualizzabile della fine partita.
     *
     * @param winnerText testo presentabile del vincitore
     * @param winnerCheckerStyleClass classe CSS della pedina del vincitore
     * @throws NullPointerException se testo del vincitore o classe CSS sono nulli
     */
    public GameOverViewState(final String winnerText, final String winnerCheckerStyleClass) {
        this.winnerText = Objects.requireNonNull(winnerText, "Il testo del vincitore non puo' essere nullo.");
        this.winnerCheckerStyleClass = Objects.requireNonNull(
            winnerCheckerStyleClass,
            "La classe CSS del vincitore non puo' essere nulla."
        );
    }

    public String getWinnerText() {
        return winnerText;
    }

    public String getWinnerCheckerStyleClass() {
        return winnerCheckerStyleClass;
    }

    @Override
    public String toString() {
        return "GameOverViewState{winnerText=" + winnerText
            + ", winnerCheckerStyleClass=" + winnerCheckerStyleClass
            + "}";
    }
}
