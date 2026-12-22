package it.unibo.tevla.view.javafx;

import it.unibo.tevla.viewstate.GameViewState;
import it.unibo.tevla.viewstate.PointViewState;
import javafx.css.PseudoClass;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;

import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.IntConsumer;

/**
 * Schermata di gioco interattiva: renderizza la board a partire da {@link GameViewState}
 * e raccoglie le azioni dell'utente.
 *
 * <p>La View non calcola regole di gioco: legge solo lo stato visualizzabile e
 * notifica intenti al Controller. Anche selezione sorgente e comandi abilitati
 * arrivano dal ViewState.
 */
final class GameBoardView implements BoardDragAndDrop.Host {

    private static final String STYLESHEET = "/css/tevla-theme.css";

    private static final int ROOT_PADDING = 18;
    private static final int SECTION_SPACING = 14;
    private static final int HEADER_SPACING = 18;
    private static final int POINT_SPACING = 6;
    private static final double TURN_SWATCH_RADIUS = 12;
    private static final double DIVIDER_WIDTH = 20;
    private static final int POINTS_PER_QUADRANT = 6;
    private static final int SIDE_PANEL_WIDTH = 250;
    private static final int EMPTY_DIE_VALUE = 0;
    private static final int MIN_DIE_VALUE = 1;
    private static final int MAX_DIE_VALUE = 6;
    /** Pseudo-classe attiva sul tavoliere quando il giocatore deve muovere le pedine. */
    private static final PseudoClass MOVE_REQUIRED = PseudoClass.getPseudoClass("move-required");

    private Runnable onRollRequested = () -> { };
    private IntConsumer onSourceSelected = point -> { };
    private IntConsumer onDestinationSelected = point -> { };
    private Runnable onBarSelected = () -> { };
    private Runnable onOutsideSelected = () -> { };
    private Runnable onBearOffRequested = () -> { };
    private IntConsumer onBackwardDoubleDeclared = dieValue -> { };
    private Runnable onReturnHome = () -> { };
    private Runnable onExitGame = () -> { };
    private Runnable onSaveRequested = () -> { };
    private Runnable onUndoRequested = () -> { };
    private Runnable onTurnConfirmed = () -> { };

    private final BorderPane root = new BorderPane();
    private final Circle turnSwatch = new Circle(TURN_SWATCH_RADIUS);
    private final Label turnLabel = styled(new Label(), "info-value");
    private final Label phaseLabel = styled(new Label(), "info-value");
    private final HBox diceBox = new HBox(POINT_SPACING);
    private final StackPane boardHolder = new StackPane();
    private final HBox boardFrame = new HBox(boardHolder);
    private final JavaFxAreaPanel barPanel = new JavaFxAreaPanel("Barra:");
    private final JavaFxAreaPanel outsidePanel = new JavaFxAreaPanel("Fuori:");
    private final JavaFxAreaPanel borneOffPanel = new JavaFxAreaPanel("Uscite:");
    private final Button rollButton = new Button("Lancia i dadi");
    private final Button barButton = new Button("Rientra dalla barra");
    private final Button outsideButton = new Button("Entra da fuori (Tevla)");
    private final Button bearOffButton = new Button("Porta fuori (bear-off)");
    private final Button undoButton = new Button("Annulla mossa");
    private final Button confirmButton = new Button("Conferma giocata");
    private final Button saveButton = new Button("Salva partita");
    private final Button exitButton = new Button("Esci dal gioco");
    private final VBox declareBox = new VBox(POINT_SPACING);
    private final Label hintLabel = styled(new Label(), "hint-label");
    private final Label messageLabel = styled(new Label(), "message-label");
    private final Map<Integer, Region> pointCells = new HashMap<>();
    private final Map<Integer, Button> backwardDoubleButtons = new HashMap<>();
    private final BoardDragAndDrop dragAndDrop = new BoardDragAndDrop(this);

    private GameViewState state;

    GameBoardView() {
        root.getStyleClass().add("game-root");
        root.setPadding(new Insets(ROOT_PADDING));
        applyStylesheet(root);
        root.setTop(buildHeader());
        root.setCenter(buildBoardFrame());
        root.setRight(buildSidePanel());
        root.setBottom(buildFooter());
    }

    Parent getRoot() {
        return root;
    }

    void setOnRollRequested(final Runnable callback) {
        this.onRollRequested = requireCallback(callback);
    }

    void setOnSourceSelected(final IntConsumer callback) {
        this.onSourceSelected = requireCallback(callback);
    }

    void setOnDestinationSelected(final IntConsumer callback) {
        this.onDestinationSelected = requireCallback(callback);
    }

    void setOnBarSelected(final Runnable callback) {
        this.onBarSelected = requireCallback(callback);
    }

    void setOnOutsideSelected(final Runnable callback) {
        this.onOutsideSelected = requireCallback(callback);
    }

    void setOnBearOffRequested(final Runnable callback) {
        this.onBearOffRequested = requireCallback(callback);
    }

    void setOnBackwardDoubleDeclared(final IntConsumer callback) {
        this.onBackwardDoubleDeclared = requireCallback(callback);
    }

    void setOnReturnHome(final Runnable callback) {
        this.onReturnHome = requireCallback(callback);
    }

    void setOnExitGame(final Runnable callback) {
        this.onExitGame = requireCallback(callback);
    }

    void setOnSaveRequested(final Runnable callback) {
        this.onSaveRequested = requireCallback(callback);
    }

    void setOnUndoRequested(final Runnable callback) {
        this.onUndoRequested = requireCallback(callback);
    }

    void setOnTurnConfirmed(final Runnable callback) {
        this.onTurnConfirmed = requireCallback(callback);
    }

    void render(final GameViewState viewState) {
        this.state = Objects.requireNonNull(viewState, "Lo stato visuale non puo' essere nullo.");
        final JavaFxRenderSnapshot snapshot = JavaFxRenderSnapshot.from(viewState);
        renderBoard(snapshot);
        updateHeader();
        updateSidePanel(snapshot);
        updateRollLabel();
        messageLabel.setText(viewState.getMessage() == null ? "" : viewState.getMessage());
        updateActionStates();
        updateHint();
    }

    void showMessage(final String message) {
        messageLabel.setText(Objects.requireNonNull(message, "Il messaggio non puo' essere nullo."));
    }

    private Region buildHeader() {
        turnSwatch.getStyleClass().add("checker-light");
        final HBox turnChip = new HBox(POINT_SPACING, turnSwatch, turnLabel);
        turnChip.setAlignment(Pos.CENTER_LEFT);
        turnChip.getStyleClass().add("turn-chip");
        final Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        diceBox.setAlignment(Pos.CENTER);
        diceBox.getChildren().setAll(DieFace.create(EMPTY_DIE_VALUE), DieFace.create(EMPTY_DIE_VALUE));
        final HBox diceChip = new HBox(POINT_SPACING, diceBox);
        diceChip.setAlignment(Pos.CENTER_LEFT);
        diceChip.getStyleClass().add("dice-chip");
        final HBox info = new HBox(HEADER_SPACING, labelled("Fase", phaseLabel), diceChip);
        info.setAlignment(Pos.CENTER_RIGHT);
        // Turno (a sinistra) e info fase/dadi (a destra) restano ai lati...
        final HBox sides = new HBox(HEADER_SPACING, turnChip, spacer, info);
        sides.setAlignment(Pos.CENTER_LEFT);
        // ...mentre i comandi di turno (annulla/conferma) sono centrati nella top bar.
        final StackPane header = new StackPane(sides, buildTurnControls());
        header.setPadding(new Insets(0, 0, SECTION_SPACING, 0));
        return header;
    }

    private Region buildTurnControls() {
        configureAction(undoButton, "action-button", () -> onUndoRequested.run());
        undoButton.getStyleClass().add("undo-button");
        configureAction(confirmButton, "confirm-button", () -> onTurnConfirmed.run());
        final HBox controls = new HBox(POINT_SPACING, undoButton, confirmButton);
        controls.setAlignment(Pos.CENTER);
        controls.setPickOnBounds(false);
        return controls;
    }

    private Region buildBoardFrame() {
        boardHolder.setAlignment(Pos.CENTER);
        boardFrame.setAlignment(Pos.CENTER);
        boardFrame.getStyleClass().add("board-frame");
        HBox.setHgrow(boardHolder, Priority.ALWAYS);
        return boardFrame;
    }

    private Region buildSidePanel() {
        final VBox areasCard = card(barPanel.getRoot(), outsidePanel.getRoot(), borneOffPanel.getRoot());
        configureAction(rollButton, "roll-button", () -> onRollRequested.run());
        configureAction(barButton, "action-button", this::selectBarAsSource);
        configureAction(outsideButton, "action-button", this::selectOutsideAsSource);
        configureAction(bearOffButton, "action-button", this::requestBearOff);
        dragAndDrop.enableButtonDragSource(barButton, BoardDragAndDrop.BAR);
        dragAndDrop.enableButtonDragSource(outsideButton, BoardDragAndDrop.OUTSIDE);
        final VBox actionsCard =
            card(rollButton, barButton, outsideButton, bearOffButton);
        buildDeclareBox();
        final VBox panel = new VBox(SECTION_SPACING, areasCard, actionsCard, declareBox);
        panel.getStyleClass().add("side-panel");
        panel.setMinWidth(SIDE_PANEL_WIDTH);
        panel.setPrefWidth(SIDE_PANEL_WIDTH);
        panel.setPadding(new Insets(SECTION_SPACING));
        BorderPane.setMargin(panel, new Insets(0, 0, 0, SECTION_SPACING));
        return panel;
    }

    private void buildDeclareBox() {
        declareBox.getStyleClass().add("acey-box");
        final Label label = styled(new Label("Doppio all'indietro: scegli il valore"), "acey-label");
        final HBox dice = new HBox(POINT_SPACING);
        dice.setAlignment(Pos.CENTER_LEFT);
        for (int dieValue = MIN_DIE_VALUE; dieValue <= MAX_DIE_VALUE; dieValue++) {
            final int chosen = dieValue;
            final Button button = new Button(String.valueOf(dieValue));
            button.getStyleClass().add("declare-button");
            button.setDisable(true);
            button.setOnAction(event -> declareBackwardDouble(chosen));
            backwardDoubleButtons.put(dieValue, button);
            dice.getChildren().add(button);
        }
        declareBox.getChildren().setAll(label, dice);
        declareBox.setVisible(false);
        declareBox.setManaged(false);
    }

    private Region buildFooter() {
        final VBox messages = new VBox(POINT_SPACING, hintLabel, messageLabel);
        HBox.setHgrow(messages, Priority.ALWAYS);
        saveButton.getStyleClass().add("save-button");
        saveButton.setOnAction(event -> onSaveRequested.run());
        exitButton.getStyleClass().add("exit-button");
        exitButton.setOnAction(event -> confirmExit());
        // Salva/Esci stanno sotto la sidebar: stesso ingombro del pannello laterale
        // e allineati al suo bordo destro, con i due bottoni a larghezza uguale.
        saveButton.setMaxWidth(Double.MAX_VALUE);
        exitButton.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(saveButton, Priority.ALWAYS);
        HBox.setHgrow(exitButton, Priority.ALWAYS);
        final HBox actions = new HBox(POINT_SPACING, saveButton, exitButton);
        actions.setMinWidth(SIDE_PANEL_WIDTH);
        actions.setPrefWidth(SIDE_PANEL_WIDTH);
        actions.setMaxWidth(SIDE_PANEL_WIDTH);
        final HBox footer = new HBox(HEADER_SPACING, messages, actions);
        footer.setAlignment(Pos.BOTTOM_RIGHT);
        footer.setPadding(new Insets(SECTION_SPACING, 0, 0, 0));
        return footer;
    }

    private void confirmExit() {
        final ButtonType home = new ButtonType("Torna alla home", ButtonBar.ButtonData.OK_DONE);
        final ButtonType quit = new ButtonType("Esci dal gioco", ButtonBar.ButtonData.OTHER);
        final ButtonType cancel = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);
        final Alert dialog = new Alert(Alert.AlertType.CONFIRMATION);
        dialog.setTitle("Esci dal gioco");
        dialog.setHeaderText("Vuoi davvero lasciare la partita in corso?");
        dialog.setContentText("Puoi tornare alla schermata iniziale o chiudere l'applicazione.");
        dialog.getButtonTypes().setAll(home, quit, cancel);
        applyStylesheet(dialog.getDialogPane());
        final Scene scene = root.getScene();
        if (scene != null) {
            dialog.initOwner(scene.getWindow());
        }
        dialog.showAndWait().ifPresent(choice -> {
            if (choice == home) {
                onReturnHome.run();
            } else if (choice == quit) {
                onExitGame.run();
            }
        });
    }

    private void renderBoard(final JavaFxRenderSnapshot snapshot) {
        pointCells.clear();
        final boolean selectable = state.isMoveInputEnabled();
        final List<PointViewState> topPoints = snapshot.getTopRowPoints();
        final List<PointViewState> bottomPoints = snapshot.getBottomRowPoints();
        // Le due metà del tavoliere sono separate da un'unica barra centrale a tutta
        // altezza: ogni metà impila la sua porzione di fila alta e di fila bassa.
        final VBox leftHalf = createBoardHalf(topPoints, bottomPoints, 0, selectable);
        final VBox rightHalf = createBoardHalf(topPoints, bottomPoints, POINTS_PER_QUADRANT, selectable);
        final HBox board = new HBox(POINT_SPACING, leftHalf, createVerticalDivider(), rightHalf);
        board.setAlignment(Pos.CENTER);
        boardHolder.getChildren().setAll(board);
    }

    private VBox createBoardHalf(
            final List<PointViewState> topPoints,
            final List<PointViewState> bottomPoints,
            final int startColumn,
            final boolean selectable) {
        final int endColumn = startColumn + POINTS_PER_QUADRANT;
        final Region topStrip =
            createPointStrip(topPoints.subList(startColumn, endColumn), true, selectable, startColumn);
        final Region bottomStrip =
            createPointStrip(bottomPoints.subList(startColumn, endColumn), false, selectable, startColumn);
        final VBox half = new VBox(POINT_SPACING, topStrip, bottomStrip);
        half.setAlignment(Pos.CENTER);
        return half;
    }

    private Region createPointStrip(
            final List<PointViewState> points,
            final boolean topRow,
            final boolean selectable,
            final int startColumn) {
        final HBox strip = new HBox(POINT_SPACING);
        strip.setAlignment(Pos.CENTER);
        int column = startColumn;
        for (final PointViewState point : points) {
            strip.getChildren().add(createPointCell(point, topRow, selectable, column));
            column++;
        }
        return strip;
    }

    private static Region createVerticalDivider() {
        final Region divider = new Region();
        divider.setPrefWidth(DIVIDER_WIDTH);
        divider.setMinWidth(DIVIDER_WIDTH);
        divider.setMaxHeight(Double.MAX_VALUE);
        divider.getStyleClass().add("divider-bar");
        return divider;
    }

    private Region createPointCell(
            final PointViewState point, final boolean topRow, final boolean selectable, final int column) {
        final boolean lightCell = column % 2 == 0;
        final Region cell = new JavaFxPointPane(point, topRow, lightCell, selectable).getRoot();
        final int pointIdentifier = point.getIdentifier();
        if (point.isSelected()) {
            cell.getStyleClass().add("point-selected");
        }
        if (point.isLegalDestination()) {
            cell.getStyleClass().add("legal-target");
        }
        cell.setOnMouseClicked(event -> onPointClicked(pointIdentifier));
        dragAndDrop.enablePointDragSource(cell, point);
        dragAndDrop.enablePointDropTarget(cell, pointIdentifier);
        pointCells.put(pointIdentifier, cell);
        return cell;
    }

    private void updateHeader() {
        phaseLabel.setText(state.getPhaseText());
        turnLabel.setText(state.getActivePlayerText());
        turnSwatch.getStyleClass().setAll(state.getActiveCheckerStyleClass());
    }

    private void updateSidePanel(final JavaFxRenderSnapshot snapshot) {
        barPanel.render(snapshot.getWhiteBar(), snapshot.getBlackBar());
        outsidePanel.render(snapshot.getWhiteOutsideBoard(), snapshot.getBlackOutsideBoard());
        borneOffPanel.render(snapshot.getWhiteBorneOff(), snapshot.getBlackBorneOff());
    }

    private void updateRollLabel() {
        final List<Integer> diceValues = state.getDiceValues();
        diceBox.getChildren().setAll(DieFace.create(diceValues.get(0)), DieFace.create(diceValues.get(1)));
    }

    private void updateActionStates() {
        rollButton.setDisable(!state.isRollEnabled());
        barButton.setDisable(!state.isBarSelectionEnabled());
        outsideButton.setDisable(!state.isOutsideSelectionEnabled());
        bearOffButton.setDisable(!state.isBearingOffEnabled());
        undoButton.setDisable(!state.isUndoEnabled());
        confirmButton.setDisable(!state.isConfirmEnabled());
        boardFrame.pseudoClassStateChanged(MOVE_REQUIRED, state.isMoveInputEnabled());
        declareBox.setVisible(state.isBackwardDoubleChoiceVisible());
        declareBox.setManaged(state.isBackwardDoubleChoiceVisible());
        updateBackwardDoubleButtons();
    }

    private void updateBackwardDoubleButtons() {
        final Set<Integer> legalValues = Set.copyOf(state.getLegalBackwardDoubleValues());
        for (final Map.Entry<Integer, Button> entry : backwardDoubleButtons.entrySet()) {
            final int dieValue = entry.getKey();
            final Button button = entry.getValue();
            button.setDisable(!state.isBackwardDoubleChoiceVisible() || !legalValues.contains(dieValue));
        }
    }

    private void updateHint() {
        hintLabel.setText(state.getPhaseInstructionText());
    }

    private void onPointClicked(final int pointIdentifier) {
        if (state.hasSelectedSource()) {
            onDestinationSelected.accept(pointIdentifier);
            return;
        }
        final PointViewState point = state.getPoint(pointIdentifier);
        if (point.isSourceSelectable()) {
            onSourceSelected.accept(pointIdentifier);
        }
    }

    private void selectBarAsSource() {
        if (!state.isBarSelectionEnabled()) {
            return;
        }
        onBarSelected.run();
    }

    private void selectOutsideAsSource() {
        if (!state.isOutsideSelectionEnabled()) {
            return;
        }
        onOutsideSelected.run();
    }

    private void requestBearOff() {
        if (!state.isBearingOffEnabled()) {
            return;
        }
        onBearOffRequested.run();
    }

    private void declareBackwardDouble(final int dieValue) {
        if (state == null
                || !state.isBackwardDoubleChoiceVisible()
                || !state.getLegalBackwardDoubleValues().contains(dieValue)) {
            return;
        }
        onBackwardDoubleDeclared.accept(dieValue);
    }

    @Override
    public void clearSelection() {
        updateActionStates();
        updateHint();
    }

    @Override
    public void notifySource(final int point) {
        onSourceSelected.accept(point);
    }

    @Override
    public void notifyDestination(final int point) {
        onDestinationSelected.accept(point);
    }

    @Override
    public void notifyBar() {
        onBarSelected.run();
    }

    @Override
    public void notifyOutside() {
        onOutsideSelected.run();
    }

    @Override
    public void notifyBearOff() {
        onBearOffRequested.run();
    }

    @Override
    public boolean hasActiveState() {
        return state != null;
    }

    @Override
    public boolean isMoveInputEnabled() {
        return state != null && state.isMoveInputEnabled();
    }

    @Override
    public String activeCheckerStyleClass() {
        return state.getActiveCheckerStyleClass();
    }

    private static void configureAction(final Button button, final String styleClass, final Runnable action) {
        button.getStyleClass().add(styleClass);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setOnAction(event -> action.run());
    }

    private static VBox card(final Node... children) {
        final VBox box = new VBox(POINT_SPACING, children);
        box.getStyleClass().add("side-card");
        return box;
    }

    private static Region labelled(final String caption, final Label value) {
        final HBox box = new HBox(POINT_SPACING);
        box.setAlignment(Pos.CENTER_LEFT);
        if (!caption.isEmpty()) {
            box.getChildren().add(styled(new Label(caption), "info-label"));
        }
        box.getChildren().add(value);
        return box;
    }

    private static <T extends Label> T styled(final T label, final String styleClass) {
        label.getStyleClass().add(styleClass);
        return label;
    }

    private static <T> T requireCallback(final T callback) {
        return Objects.requireNonNull(callback, "Il callback non puo' essere nullo.");
    }

    private static void applyStylesheet(final Region region) {
        final URL stylesheet = GameBoardView.class.getResource(STYLESHEET);
        if (stylesheet != null) {
            region.getStylesheets().add(stylesheet.toExternalForm());
        }
    }
}
