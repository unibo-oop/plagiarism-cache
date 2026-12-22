package it.unibo.tevla.viewstate;

import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

class ViewStateArchitectureTest {

    private static final Path VIEWSTATE_SOURCE_PATH = Path.of(
        "src",
        "main",
        "java",
        "it",
        "unibo",
        "tevla",
        "viewstate"
    );
    private static final Path VIEW_SOURCE_PATH = Path.of(
        "src",
        "main",
        "java",
        "it",
        "unibo",
        "tevla",
        "view"
    );
    private static final Path CONTROLLER_MAPPER_PATH = Path.of(
        "src",
        "main",
        "java",
        "it",
        "unibo",
        "tevla",
        "controller",
        "GameViewStateMapper.java"
    );
    @Test
    void viewStatePackageShouldNotImportJavaFx() throws IOException {
        try (Stream<Path> sourceFiles = Files.walk(VIEWSTATE_SOURCE_PATH)) {
            final boolean containsJavaFxImport = sourceFiles
                .filter(path -> path.toString().endsWith(".java"))
                .map(ViewStateArchitectureTest::readFile)
                .anyMatch(content -> content.contains("import javafx."));

            assertFalse(containsJavaFxImport);
        }
    }

    @Test
    void viewStatePackageShouldNotDependOnRuleOrTurnServices() throws IOException {
        try (Stream<Path> sourceFiles = Files.walk(VIEWSTATE_SOURCE_PATH)) {
            final boolean containsForbiddenService = sourceFiles
                .filter(path -> path.toString().endsWith(".java"))
                .map(ViewStateArchitectureTest::readFile)
                .anyMatch(ViewStateArchitectureTest::containsForbiddenService);

            assertFalse(containsForbiddenService);
        }
    }

    @Test
    void viewStatePackageShouldNotImportModelTypes() throws IOException {
        try (Stream<Path> sourceFiles = Files.walk(VIEWSTATE_SOURCE_PATH)) {
            final boolean containsForbiddenModelImport = sourceFiles
                .filter(path -> path.toString().endsWith(".java"))
                .map(ViewStateArchitectureTest::readFile)
                .anyMatch(content -> content.contains("import it.unibo.tevla.model."));

            assertFalse(containsForbiddenModelImport);
        }
    }

    @Test
    void viewPackageShouldNotImportModelTypes() throws IOException {
        try (Stream<Path> sourceFiles = Files.walk(VIEW_SOURCE_PATH)) {
            final boolean containsForbiddenModelImport = sourceFiles
                .filter(path -> path.toString().endsWith(".java"))
                .map(ViewStateArchitectureTest::readFile)
                .anyMatch(content -> content.contains("import it.unibo.tevla.model."));

            assertFalse(containsForbiddenModelImport);
        }
    }

    @Test
    void controllerMapperShouldNotDependOnJavaFxOrRuleServices() {
        final String content = readFile(CONTROLLER_MAPPER_PATH);

        assertFalse(content.contains("import javafx."));
        assertFalse(containsForbiddenService(content));
    }

    private static String readFile(final Path path) {
        try {
            return Files.readString(path);
        } catch (IOException e) {
            throw new IllegalStateException("Impossibile leggere il file sorgente del ViewState.", e);
        }
    }

    private static boolean containsForbiddenService(final String content) {
        return content.contains("RuleSet")
            || content.contains("MoveValidator")
            || content.contains("TurnManager");
    }
}
