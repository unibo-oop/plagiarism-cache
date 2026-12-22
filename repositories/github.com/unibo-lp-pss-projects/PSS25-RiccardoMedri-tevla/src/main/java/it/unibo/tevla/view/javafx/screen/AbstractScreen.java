package it.unibo.tevla.view.javafx.screen;

import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

import java.net.URL;

/**
 * Base comune delle schermate a tutto-stage (splash, fine partita): radice
 * {@code StackPane} centrata con tema {@code css/tevla-theme.css}, dissolvenza
 * in entrata e factory dei pulsanti di azione.
 *
 * <p>Le sottoclassi restano UI pura e disaccoppiata (nessun riferimento a
 * {@code Stage}, {@code ViewObserver} o Controller): costruiscono il proprio
 * contenuto e lo registrano con {@link #setContent(Region)}; la facade collega
 * i loro callback e inserisce {@link #getRoot()} nella {@code Scene}.
 */
abstract class AbstractScreen {

    private static final String STYLESHEET = "/css/tevla-theme.css";

    private static final double FADE_IN_SECONDS = 0.8;
    private static final int BUTTON_WIDTH = 170;
    private static final int PADDING = 32;

    private final StackPane root;

    /**
     * Prepara la radice della schermata con il tema applicato.
     *
     * @param rootStyleClass classe di stile della radice (es. {@code splash-root})
     */
    protected AbstractScreen(final String rootStyleClass) {
        this.root = new StackPane();
        this.root.setAlignment(Pos.CENTER);
        this.root.getStyleClass().add(rootStyleClass);
        applyStylesheet(this.root);
    }

    /**
     * Restituisce il nodo radice da inserire in una {@code Scene}.
     *
     * @return la radice della schermata
     */
    public final Parent getRoot() {
        return root;
    }

    /**
     * Avvia la dissolvenza in entrata della schermata. Va invocata dopo che la
     * scena è visibile.
     */
    public final void play() {
        final FadeTransition fadeIn = new FadeTransition(Duration.seconds(FADE_IN_SECONDS), root);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);
        fadeIn.play();
    }

    /**
     * Registra il contenuto della schermata, applicandovi il padding standard.
     *
     * @param content contenuto da centrare nella radice
     */
    protected final void setContent(final Region content) {
        content.setPadding(new Insets(PADDING));
        this.root.getChildren().setAll(content);
    }

    /**
     * Crea un pulsante di azione con lo stile e la larghezza standard.
     *
     * @param text etichetta del pulsante
     * @param action azione da eseguire al click
     * @return il pulsante configurato
     */
    protected final Button createButton(final String text, final Runnable action) {
        final Button button = new Button(text);
        button.getStyleClass().add("mode-button");
        button.setPrefWidth(BUTTON_WIDTH);
        button.setOnAction(event -> action.run());
        return button;
    }

    private static void applyStylesheet(final Region region) {
        final URL stylesheet = AbstractScreen.class.getResource(STYLESHEET);
        if (stylesheet != null) {
            region.getStylesheets().add(stylesheet.toExternalForm());
        }
    }
}
