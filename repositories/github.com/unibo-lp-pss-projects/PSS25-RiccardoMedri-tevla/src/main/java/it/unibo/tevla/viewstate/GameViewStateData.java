package it.unibo.tevla.viewstate;

import java.util.List;
import java.util.Objects;

/**
 * Dati principali renderizzabili della partita.
 *
 * @param modeText modalita' presentabile
 * @param activePlayerText giocatore attivo presentabile
 * @param activeCheckerStyleClass classe CSS della pedina del giocatore attivo
 * @param phaseText fase presentabile
 * @param phaseInstructionText istruzione operativa associata alla fase corrente
 * @param rollText lancio presentabile
 * @param diceValues valori dei dadi da renderizzare
 * @param points punti del tavoliere
 * @param message messaggio opzionale
 */
public record GameViewStateData(
    String modeText,
    String activePlayerText,
    String activeCheckerStyleClass,
    String phaseText,
    String phaseInstructionText,
    String rollText,
    List<Integer> diceValues,
    List<PointViewState> points,
    String message
) {

    /**
     * Crea i dati visuali copiando le collezioni ricevute.
     *
     * @throws NullPointerException se i valori dei dadi, i punti o uno dei loro elementi sono nulli
     */
    public GameViewStateData {
        diceValues = List.copyOf(Objects.requireNonNull(diceValues, "I valori dei dadi non possono essere nulli."));
        points = List.copyOf(Objects.requireNonNull(points, "Gli stati dei punti non possono essere nulli."));
    }

    /**
     * Crea i dati visuali senza istruzione di fase esplicita.
     *
     * @param modeText modalita' presentabile
     * @param activePlayerText giocatore attivo presentabile
     * @param activeCheckerStyleClass classe CSS della pedina del giocatore attivo
     * @param phaseText fase presentabile
     * @param rollText lancio presentabile
     * @param diceValues valori dei dadi da renderizzare
     * @param points punti del tavoliere
     * @param message messaggio opzionale
     * @throws NullPointerException se i valori dei dadi, i punti o uno dei loro elementi sono nulli
     */
    public GameViewStateData(
        final String modeText,
        final String activePlayerText,
        final String activeCheckerStyleClass,
        final String phaseText,
        final String rollText,
        final List<Integer> diceValues,
        final List<PointViewState> points,
        final String message
    ) {
        this(modeText, activePlayerText, activeCheckerStyleClass, phaseText, "", rollText, diceValues, points, message);
    }
}
