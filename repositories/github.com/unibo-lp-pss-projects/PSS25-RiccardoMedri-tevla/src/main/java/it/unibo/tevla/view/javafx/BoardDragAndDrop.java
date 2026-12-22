package it.unibo.tevla.view.javafx;

import it.unibo.tevla.viewstate.PointViewState;
import javafx.scene.Node;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.Button;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.DragEvent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

/**
 * Drag &amp; drop del tavoliere, estratto da {@link GameBoardView}.
 *
 * <p>Il trascinamento riusa lo stesso protocollo della selezione a click
 * (sorgente → destinazione): al rilascio notifica all'ospite le due intenzioni
 * in sequenza e lascia ogni giudizio di legalità al Controller. Un rilascio su
 * una destinazione illegale non muove nulla (il Controller segnala l'errore e
 * non ridisegna), quindi la pedina resta dov'è.
 *
 * <p>Non conosce né regole né observer: dialoga con la board solo tramite
 * {@link Host}, esattamente come il flusso a click.
 */
final class BoardDragAndDrop {

    // Protocollo del payload nel dragboard: la sorgente è codificata come stringa
    // e decodificata al rilascio. Le costanti BAR/OUTSIDE sono riusate dalla board
    // per i pulsanti che fungono da sorgente di trascinamento.
    static final String POINT_PREFIX = "POINT:";
    static final String BAR = "BAR";
    static final String OUTSIDE = "OUTSIDE";

    private static final String STYLE_DRAG_OVER = "drag-over";
    private static final String STYLE_DRAGGING = "dragging";

    // "Fantasma" trascinato: una pedina ingrandita con ombra. I looked-up color del
    // tema non si risolvono su un nodo fuori dalla scena, quindi qui si usano gli
    // stessi hex letterali del CSS.
    private static final double GHOST_RADIUS = 16;
    private static final double GHOST_SHADOW_RADIUS = 9;
    private static final double CHECKER_STROKE_WIDTH = 1.5;
    private static final Color GHOST_SHADOW_COLOR = Color.rgb(0, 0, 0, 0.5);
    private static final Color GHOST_LIGHT_FILL = Color.web("#F0EBE0");
    private static final Color GHOST_LIGHT_STROKE = Color.web("#8A8275");
    private static final Color GHOST_DARK_FILL = Color.web("#20262D");
    private static final Color GHOST_DARK_STROKE = Color.web("#ECE8E1");

    /**
     * Operazioni che il drag &amp; drop richiede alla board ospite: lettura di
     * fase e proprietà, reset della selezione e notifica delle intenzioni
     * (sorgente, destinazione, barra, fuori, bear-off), come il flusso a click.
     */
    interface Host {
        boolean isMoveInputEnabled();

        boolean hasActiveState();

        String activeCheckerStyleClass();

        void clearSelection();

        void notifySource(int point);

        void notifyDestination(int point);

        void notifyBar();

        void notifyOutside();

        void notifyBearOff();
    }

    private final Host host;

    BoardDragAndDrop(final Host host) {
        this.host = host;
    }

    void enablePointDragSource(final Region cell, final PointViewState point) {
        if (!point.isSourceSelectable()) {
            return;
        }
        final String payload = pointPayload(point.getIdentifier());
        cell.setOnDragDetected(event -> {
            beginDrag(cell, payload, point.getCheckerStyleClass());
            // La pila d'origine si attenua mentre la pedina è "in volo".
            cell.getStyleClass().add(STYLE_DRAGGING);
            event.consume();
        });
        cell.setOnDragDone(event -> cell.getStyleClass().remove(STYLE_DRAGGING));
    }

    void enablePointDropTarget(final Region cell, final int destinationPoint) {
        cell.setOnDragOver(event -> {
            if (event.getGestureSource() != cell && hasMovePayload(event)) {
                event.acceptTransferModes(TransferMode.MOVE);
            }
            event.consume();
        });
        cell.setOnDragEntered(event -> {
            if (event.getGestureSource() != cell && hasMovePayload(event)) {
                cell.getStyleClass().add(STYLE_DRAG_OVER);
            }
        });
        cell.setOnDragExited(event -> cell.getStyleClass().remove(STYLE_DRAG_OVER));
        cell.setOnDragDropped(event -> {
            final boolean completed = dropOnPoint(destinationPoint, event.getDragboard().getString());
            cell.getStyleClass().remove(STYLE_DRAG_OVER);
            event.setDropCompleted(completed);
            event.consume();
        });
    }

    void enableButtonDragSource(final Button button, final String payload) {
        button.setOnDragDetected(event -> {
            if (host.hasActiveState() && !button.isDisabled() && host.isMoveInputEnabled()) {
                beginDrag(button, payload, host.activeCheckerStyleClass());
            }
            event.consume();
        });
    }

    private void beginDrag(final Node source, final String payload, final String checkerStyleClass) {
        host.clearSelection();
        final Dragboard dragboard = source.startDragAndDrop(TransferMode.MOVE);
        final ClipboardContent content = new ClipboardContent();
        content.putString(payload);
        dragboard.setContent(content);
        final Image ghost = checkerGhost(checkerStyleClass);
        if (ghost != null) {
            dragboard.setDragView(ghost, ghost.getWidth() / 2, ghost.getHeight() / 2);
        }
    }

    boolean dropOnPoint(final int destinationPoint, final String payload) {
        if (payload == null) {
            return false;
        }
        if (payload.startsWith(POINT_PREFIX)) {
            final int source = parsePointPayload(payload);
            if (source == destinationPoint) {
                return false;
            }
            host.notifySource(source);
        } else if (BAR.equals(payload)) {
            host.notifyBar();
        } else if (OUTSIDE.equals(payload)) {
            host.notifyOutside();
        } else {
            return false;
        }
        host.notifyDestination(destinationPoint);
        return true;
    }

    boolean dropOnBearOff(final String payload) {
        if (payload == null || !payload.startsWith(POINT_PREFIX)) {
            return false;
        }
        host.notifySource(parsePointPayload(payload));
        host.notifyBearOff();
        return true;
    }

    private static boolean hasMovePayload(final DragEvent event) {
        final Dragboard dragboard = event.getDragboard();
        return dragboard.hasString() && isMovePayload(dragboard.getString());
    }

    /** Indica se il payload è una sorgente valida per una mossa su punto (punto, barra o fuori). */
    static boolean isMovePayload(final String payload) {
        return payload != null
            && (payload.startsWith(POINT_PREFIX) || BAR.equals(payload) || OUTSIDE.equals(payload));
    }

    /** Indica se il payload è una pedina su punto, l'unica origine valida per il bear-off. */
    static boolean isBearOffPayload(final String payload) {
        return payload != null && payload.startsWith(POINT_PREFIX);
    }

    /** Costruisce il payload del dragboard per una pedina sul punto indicato. */
    static String pointPayload(final int pointIdentifier) {
        return POINT_PREFIX + pointIdentifier;
    }

    static int parsePointPayload(final String payload) {
        return Integer.parseInt(payload.substring(POINT_PREFIX.length()));
    }

    private static Image checkerGhost(final String checkerStyleClass) {
        final Circle ghost = new Circle(GHOST_RADIUS);
        if ("checker-light".equals(checkerStyleClass)) {
            ghost.setFill(GHOST_LIGHT_FILL);
            ghost.setStroke(GHOST_LIGHT_STROKE);
        } else {
            ghost.setFill(GHOST_DARK_FILL);
            ghost.setStroke(GHOST_DARK_STROKE);
        }
        ghost.setStrokeWidth(CHECKER_STROKE_WIDTH);
        ghost.setEffect(new DropShadow(GHOST_SHADOW_RADIUS, GHOST_SHADOW_COLOR));
        final SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        return ghost.snapshot(params, null);
    }
}
