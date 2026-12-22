package it.unibo.tevla.view.javafx;

import javafx.geometry.Pos;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;

/**
 * Faccia grafica di un dado: una griglia 3×3 di pip accesi secondo il valore.
 * È sola presentazione (classi CSS del tema condiviso), senza alcuno stato.
 */
final class DieFace {

    private static final int GRID = 3;
    private static final int CELLS = GRID * GRID;
    private static final double PIP_CELL = 11;
    private static final double PIP_RADIUS = 3.5;
    private static final double PIP_GAP = 2;

    private DieFace() {
    }

    /**
     * Crea una faccia del dado. Un valore fuori da 1–6 (es. 0) produce una faccia
     * vuota, usata come segnaposto finché non si lancia.
     *
     * @param value valore del dado (1–6), o 0 per la faccia vuota
     * @return il nodo della faccia del dado
     */
    static Region create(final int value) {
        final GridPane face = new GridPane();
        face.getStyleClass().add("die-face");
        face.setHgap(PIP_GAP);
        face.setVgap(PIP_GAP);
        face.setAlignment(Pos.CENTER);
        final boolean[] pips = pipPattern(value);
        for (int index = 0; index < CELLS; index++) {
            final StackPane slot = new StackPane();
            slot.setPrefSize(PIP_CELL, PIP_CELL);
            slot.setMinSize(PIP_CELL, PIP_CELL);
            if (pips[index]) {
                final Circle pip = new Circle(PIP_RADIUS);
                pip.getStyleClass().add("die-pip");
                slot.getChildren().add(pip);
            }
            face.add(slot, index % GRID, index / GRID);
        }
        return face;
    }

    // Pattern dei pip su griglia 3×3 (indici 0..8: 0 1 2 / 3 4 5 / 6 7 8).
    private static boolean[] pipPattern(final int value) {
        return switch (value) {
            case 1 -> pipMask(4);
            case 2 -> pipMask(0, 8);
            case 3 -> pipMask(0, 4, 8);
            case 4 -> pipMask(0, 2, 6, 8);
            case 5 -> pipMask(0, 2, 4, 6, 8);
            case 6 -> pipMask(0, 2, 3, 5, 6, 8);
            default -> pipMask();
        };
    }

    private static boolean[] pipMask(final int... positions) {
        final boolean[] mask = new boolean[CELLS];
        for (final int position : positions) {
            mask[position] = true;
        }
        return mask;
    }
}
