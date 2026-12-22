package it.unibo.tevla.view.javafx;
import it.unibo.tevla.viewstate.PointViewState;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;

import java.util.Objects;

/**
 * Nodo JavaFX di un singolo punto del tavoliere: numero, pila di pedine (cerchi)
 * ed eventuale indicatore di overflow. Disegna solo presentazione, con le classi
 * CSS del tema condiviso; l'interazione (click, drag &amp; drop, evidenziazione)
 * resta a carico della {@link GameBoardView} che ospita il nodo.
 */
final class JavaFxPointPane {

    private static final int POINT_SPACING = 5;
    private static final double POINT_WIDTH = 55;
    private static final double POINT_HEIGHT = 265;
    private static final double CHECKER_RADIUS = 12;
    private static final int MAX_VISIBLE_CHECKERS = 7;

    private final VBox root;

    /**
     * Costruisce e popola la cella del punto a partire dalla sua fotografia.
     *
     * @param point      stato visualizzabile del punto
     * @param topRow     {@code true} se il punto sta nella fila superiore
     * @param lightCell  {@code true} se la cella usa il colore chiaro
     * @param selectable {@code true} se la cella è selezionabile in questa fase
     */
    JavaFxPointPane(final PointViewState point, final boolean topRow, final boolean lightCell, final boolean selectable) {
        final PointViewState checkedPoint = Objects.requireNonNull(point, "Il punto visuale non puo' essere nullo.");
        this.root = new VBox(POINT_SPACING);
        this.root.setPrefSize(POINT_WIDTH, POINT_HEIGHT);
        this.root.setMinSize(POINT_WIDTH, POINT_HEIGHT);
        this.root.setAlignment(topRow ? Pos.TOP_CENTER : Pos.BOTTOM_CENTER);
        this.root.setPadding(new Insets(POINT_SPACING));
        this.root.getStyleClass().addAll("point-cell", lightCell ? "point-cell-light" : "point-cell-dark");
        if (selectable) {
            this.root.getStyleClass().add("selectable");
        }

        final Label number = new Label(String.valueOf(checkedPoint.getIdentifier()));
        number.getStyleClass().addAll("point-number", lightCell ? "point-number-on-light" : "point-number-on-dark");

        if (topRow) {
            this.root.getChildren().add(number);
            addCheckerStack(checkedPoint);
        } else {
            addCheckerStack(checkedPoint);
            this.root.getChildren().add(number);
        }
    }

    /**
     * Restituisce il nodo radice della cella, su cui la board aggancia gli
     * handler di interazione.
     *
     * @return la cella del punto
     */
    Region getRoot() {
        return root;
    }

    private void addCheckerStack(final PointViewState point) {
        final int visibleCheckers = Math.min(point.getCheckerCount(), MAX_VISIBLE_CHECKERS);
        for (int index = 0; index < visibleCheckers; index++) {
            root.getChildren().add(createChecker(point.getCheckerStyleClass()));
        }
        if (point.getCheckerCount() > MAX_VISIBLE_CHECKERS) {
            final Label overflow = new Label("+" + (point.getCheckerCount() - MAX_VISIBLE_CHECKERS));
            overflow.getStyleClass().add("checker-overflow");
            root.getChildren().add(overflow);
        }
    }

    private static Circle createChecker(final String checkerStyleClass) {
        final Circle checker = new Circle(CHECKER_RADIUS);
        checker.getStyleClass().add(checkerStyleClass);
        return checker;
    }
}
