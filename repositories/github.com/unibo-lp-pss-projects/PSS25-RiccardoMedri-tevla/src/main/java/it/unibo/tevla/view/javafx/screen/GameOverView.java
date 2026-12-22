package it.unibo.tevla.view.javafx.screen;

import it.unibo.tevla.viewstate.GameOverViewState;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;

import java.util.Objects;

/**
 * Schermata di fine partita: comunica che la partita e' terminata e mostra il vincitore.
 */
public final class GameOverView extends AbstractScreen {

    private static final double SWATCH_RADIUS = 22;
    private static final int CONTENT_SPACING = 22;
    private static final int WINNER_ROW_SPACING = 12;
    private static final int BUTTON_SPACING = 16;

    private Runnable onNewGame = () -> { };
    private Runnable onExit = () -> { };

    /**
     * Costruisce la schermata di fine partita.
     *
     * @param state stato visualizzabile di fine partita
     */
    public GameOverView(final GameOverViewState state) {
        super("gameover-root");
        final GameOverViewState checkedState =
            Objects.requireNonNull(state, "Lo stato di fine partita non puo' essere nullo.");

        final Label title = new Label("Partita terminata");
        title.getStyleClass().add("gameover-title");

        final Circle swatch = new Circle(SWATCH_RADIUS);
        swatch.getStyleClass().add(checkedState.getWinnerCheckerStyleClass());

        final Label winnerLabel = new Label("Vince il " + checkedState.getWinnerText());
        winnerLabel.getStyleClass().add("gameover-winner");

        final HBox winnerRow = new HBox(WINNER_ROW_SPACING, swatch, winnerLabel);
        winnerRow.setAlignment(Pos.CENTER);

        final HBox buttons = new HBox(BUTTON_SPACING,
            createButton("Nuova partita", () -> onNewGame.run()),
            createButton("Esci", () -> onExit.run()));
        buttons.setAlignment(Pos.CENTER);

        final VBox content = new VBox(CONTENT_SPACING, title, winnerRow, buttons);
        content.setAlignment(Pos.CENTER);
        setContent(content);
    }

    /**
     * Registra l'azione per "Nuova partita".
     *
     * @param onNewGame azione da eseguire
     */
    public void setOnNewGame(final Runnable onNewGame) {
        this.onNewGame = Objects.requireNonNull(onNewGame, "Il callback di nuova partita non puo' essere nullo.");
    }

    /**
     * Registra l'azione per "Esci".
     *
     * @param onExit azione da eseguire
     */
    public void setOnExit(final Runnable onExit) {
        this.onExit = Objects.requireNonNull(onExit, "Il callback di uscita non puo' essere nullo.");
    }
}
