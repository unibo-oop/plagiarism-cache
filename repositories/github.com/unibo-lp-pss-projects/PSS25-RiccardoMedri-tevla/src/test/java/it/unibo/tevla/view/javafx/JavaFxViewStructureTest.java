package it.unibo.tevla.view.javafx;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

class JavaFxViewStructureTest {

    private static final Path JAVA_FX_GAME_VIEW = Path.of(
        "src",
        "main",
        "java",
        "it",
        "unibo",
        "tevla",
        "view",
        "javafx",
        "JavaFxGameView.java"
    );
    private static final Path GAME_BOARD_VIEW = Path.of(
        "src",
        "main",
        "java",
        "it",
        "unibo",
        "tevla",
        "view",
        "javafx",
        "GameBoardView.java"
    );
    private static final String SHOW_GAME_STATE_SIGNATURE = "public void showGameState";
    private static final String BUILD_DECLARE_BOX_SIGNATURE = "private void buildDeclareBox";
    private static final String UPDATE_ACTION_STATES_SIGNATURE = "private void updateActionStates";
    private static final String UPDATE_BACKWARD_DOUBLE_BUTTONS_SIGNATURE = "private void updateBackwardDoubleButtons";
    private static final String DECLARE_BACKWARD_DOUBLE_SIGNATURE = "private void declareBackwardDouble";

    @Test
    void gameViewShouldDelegateBoardRendering() throws IOException {
        final String source = Files.readString(JAVA_FX_GAME_VIEW);

        // La facade deve delegare il rendering alla board dedicata, non costruirlo inline.
        assertTrue(source.contains("GameBoardView"));
        assertTrue(source.contains("boardView.render"));
        assertFalse(source.contains("private Node createBoard"));
        assertFalse(source.contains("private static Node createPoint"));
        assertFalse(source.contains("import it.unibo.tevla.viewstate.AreaViewState;"));
        assertFalse(source.contains("import it.unibo.tevla.viewstate.PointViewState;"));
    }

    @Test
    void showGameStateShouldNotRecreateBoardOnEveryRedraw() throws IOException {
        final String source = Files.readString(JAVA_FX_GAME_VIEW);
        final String methodBody = extractMethodBody(source, SHOW_GAME_STATE_SIGNATURE);

        // La scena/board si crea una sola volta (guardia lazy) e i redraw delegano solo a render.
        assertTrue(methodBody.contains("if (boardView == null)"));
        assertTrue(methodBody.contains("boardView.render(state)"));
    }

    @Test
    void backwardDoubleButtonsShouldUseOnlyLegalViewStateValues() throws IOException {
        final String source = Files.readString(GAME_BOARD_VIEW);
        final String buildDeclareBox = extractMethodBody(source, BUILD_DECLARE_BOX_SIGNATURE);
        final String updateActionStates = extractMethodBody(source, UPDATE_ACTION_STATES_SIGNATURE);
        final String updateButtons = extractMethodBody(source, UPDATE_BACKWARD_DOUBLE_BUTTONS_SIGNATURE);
        final String declareBackwardDouble = extractMethodBody(source, DECLARE_BACKWARD_DOUBLE_SIGNATURE);

        assertTrue(source.contains("backwardDoubleButtons"));
        assertTrue(buildDeclareBox.contains("backwardDoubleButtons.put(dieValue, button)"));
        assertTrue(updateActionStates.contains("updateBackwardDoubleButtons()"));
        assertTrue(updateButtons.contains("state.getLegalBackwardDoubleValues()"));
        assertTrue(updateButtons.contains("button.setDisable"));
        assertTrue(declareBackwardDouble.contains("state.getLegalBackwardDoubleValues().contains(dieValue)"));
    }

    private static String extractMethodBody(final String source, final String signature) {
        final int signatureStart = source.indexOf(signature);
        if (signatureStart < 0) {
            throw new IllegalArgumentException("Metodo non trovato nel sorgente.");
        }
        final int bodyStart = source.indexOf('{', signatureStart);
        if (bodyStart < 0) {
            throw new IllegalArgumentException("Corpo del metodo non trovato nel sorgente.");
        }
        int depth = 0;
        for (int index = bodyStart; index < source.length(); index++) {
            final char current = source.charAt(index);
            if (current == '{') {
                depth++;
            }
            if (current == '}') {
                depth--;
                if (depth == 0) {
                    return source.substring(bodyStart, index + 1);
                }
            }
        }
        throw new IllegalArgumentException("Corpo del metodo non chiuso nel sorgente.");
    }
}
