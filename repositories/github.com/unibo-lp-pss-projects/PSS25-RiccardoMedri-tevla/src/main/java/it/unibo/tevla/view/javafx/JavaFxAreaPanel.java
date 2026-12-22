package it.unibo.tevla.view.javafx;

import it.unibo.tevla.viewstate.AreaViewState;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;

import java.util.Objects;

/**
 * Riga JavaFX di un'area speciale del tavoliere (barra, fuori, uscite): una
 * didascalia fissa accanto al conteggio aggiornabile di pedine bianche e nere.
 * Usa le classi CSS del tema condiviso, coerenti con il resto della board.
 */
final class JavaFxAreaPanel {

    private static final int SPACING = 6;

    private final HBox root;
    private final Label valueLine;

    /**
     * Crea la riga con la didascalia indicata e un conteggio inizialmente vuoto.
     *
     * @param caption didascalia dell'area (es. "Barra:")
     */
    JavaFxAreaPanel(final String caption) {
        Objects.requireNonNull(caption, "La didascalia dell'area non puo' essere nulla.");
        final Label captionLabel = new Label(caption);
        captionLabel.getStyleClass().add("info-label");
        this.valueLine = new Label();
        this.valueLine.getStyleClass().add("area-line");
        this.root = new HBox(SPACING, captionLabel, valueLine);
        this.root.setAlignment(Pos.CENTER_LEFT);
    }

    /**
     * Restituisce il nodo radice della riga.
     *
     * @return la riga dell'area
     */
    Region getRoot() {
        return root;
    }

    /**
     * Aggiorna il conteggio mostrato per le due fazioni.
     *
     * @param whiteArea area del bianco
     * @param blackArea area del nero
     */
    void render(final AreaViewState whiteArea, final AreaViewState blackArea) {
        valueLine.setText(formatPair(whiteArea, blackArea));
    }

    private static String formatPair(final AreaViewState whiteArea, final AreaViewState blackArea) {
        final AreaViewState white = Objects.requireNonNull(whiteArea, "L'area del bianco non puo' essere nulla.");
        final AreaViewState black = Objects.requireNonNull(blackArea, "L'area del nero non puo' essere nulla.");
        return "Bianco " + white.getCheckerCount() + "    Nero " + black.getCheckerCount();
    }
}
