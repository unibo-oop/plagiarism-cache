package it.unibo.tevla.view.javafx.screen;

import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;

import java.util.Objects;

/**
 * Schermata di apertura e menu iniziale dell'applicazione.
 */
public final class SplashView extends AbstractScreen {

    private static final int CONTENT_SPACING = 18;
    private static final int BUTTON_HGAP = 18;
    private static final int CONTINUE_HINT_GAP = 8;
    private static final double COLUMN_PERCENT = 50;
    private static final int SEPARATOR_WIDTH = 140;
    private static final int SEPARATOR_HEIGHT = 2;

    private Runnable onStandardGameRequested = () -> { };
    private Runnable onTevlaGameRequested = () -> { };
    private Runnable onContinueRequested = () -> { };

    private final Button continueButton;
    private final Label continueHint;

    /**
     * Costruisce il nodo radice dello splash con titolo, sottotitolo, separatore
     * e i pulsanti di selezione modalita'.
     */
    public SplashView() {
        super("splash-root");

        final Label title = new Label("TEVLA");
        title.getStyleClass().add("splash-title");

        final Label subtitle = new Label("Una variante del Backgammon");
        subtitle.getStyleClass().add("splash-subtitle");

        final Region separator = new Region();
        separator.getStyleClass().add("splash-separator");
        separator.setMaxWidth(SEPARATOR_WIDTH);
        separator.setMinHeight(SEPARATOR_HEIGHT);
        separator.setPrefHeight(SEPARATOR_HEIGHT);

        final Label prompt = new Label("Seleziona la modalita' di gioco");
        prompt.getStyleClass().add("splash-prompt");

        final Button standardButton = createButton("Standard", () -> onStandardGameRequested.run());
        final Button tevlaButton = createButton("Tevla", () -> onTevlaGameRequested.run());
        standardButton.setMaxWidth(Double.MAX_VALUE);
        tevlaButton.setMaxWidth(Double.MAX_VALUE);

        // Due colonne uguali (50% ciascuna): Standard e Tevla restano della stessa larghezza.
        final ColumnConstraints leftColumn = new ColumnConstraints();
        leftColumn.setPercentWidth(COLUMN_PERCENT);
        leftColumn.setHalignment(HPos.CENTER);
        final ColumnConstraints rightColumn = new ColumnConstraints();
        rightColumn.setPercentWidth(COLUMN_PERCENT);
        rightColumn.setHalignment(HPos.CENTER);

        final GridPane modePair = new GridPane();
        modePair.setAlignment(Pos.CENTER);
        modePair.setHgap(BUTTON_HGAP);
        modePair.setMaxWidth(Region.USE_PREF_SIZE);
        modePair.getColumnConstraints().addAll(leftColumn, rightColumn);
        modePair.add(standardButton, 0, 0);
        modePair.add(tevlaButton, 1, 0);

        // Sottotesto + "Continua partita": entrambi larghi quanto la coppia sopra.
        // Le loro larghezze sono agganciate a quella della coppia, senza influenzarla,
        // cosi' il testo va a capo invece di allargare il blocco dei bottoni.
        this.continueHint = new Label("Hai la possibilita' di continuare la partita salvata");
        this.continueHint.getStyleClass().add("splash-prompt");
        this.continueHint.setWrapText(true);
        this.continueHint.setTextAlignment(TextAlignment.CENTER);
        this.continueHint.setAlignment(Pos.CENTER);
        this.continueHint.maxWidthProperty().bind(modePair.widthProperty());
        this.continueHint.setVisible(false);
        this.continueHint.setManaged(false);

        this.continueButton = createButton("Continua partita", () -> onContinueRequested.run());
        this.continueButton.setDisable(true);
        this.continueButton.setMaxWidth(Region.USE_PREF_SIZE);
        this.continueButton.prefWidthProperty().bind(modePair.widthProperty());

        final VBox continueGroup = new VBox(CONTINUE_HINT_GAP, continueHint, continueButton);
        continueGroup.setAlignment(Pos.CENTER);
        continueGroup.setMaxWidth(Region.USE_PREF_SIZE);

        final VBox content = new VBox(CONTENT_SPACING, title, subtitle, separator, prompt, modePair, continueGroup);
        content.setAlignment(Pos.CENTER);
        setContent(content);
    }

    /**
     * Registra l'azione per la richiesta di nuova partita standard.
     *
     * @param onStandardGameRequested azione da eseguire
     */
    public void setOnStandardGameRequested(final Runnable onStandardGameRequested) {
        this.onStandardGameRequested = Objects.requireNonNull(
            onStandardGameRequested,
            "Il callback della partita standard non puo' essere nullo."
        );
    }

    /**
     * Registra l'azione per la richiesta di nuova partita Tevla.
     *
     * @param onTevlaGameRequested azione da eseguire
     */
    public void setOnTevlaGameRequested(final Runnable onTevlaGameRequested) {
        this.onTevlaGameRequested = Objects.requireNonNull(
            onTevlaGameRequested,
            "Il callback della partita Tevla non puo' essere nullo."
        );
    }

    /**
     * Registra l'azione per la richiesta di ripresa della partita salvata.
     *
     * @param onContinueRequested azione da eseguire
     */
    public void setOnContinueRequested(final Runnable onContinueRequested) {
        this.onContinueRequested = Objects.requireNonNull(
            onContinueRequested,
            "Il callback di ripresa partita non puo' essere nullo."
        );
    }

    /**
     * Abilita o disabilita il pulsante "Continua partita" in base alla presenza di
     * un salvataggio ripristinabile.
     *
     * @param enabled {@code true} se esiste una partita da riprendere
     */
    public void setContinueEnabled(final boolean enabled) {
        this.continueButton.setDisable(!enabled);
        this.continueHint.setVisible(enabled);
        this.continueHint.setManaged(enabled);
    }
}
