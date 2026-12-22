package it.unibo.tevla.view.javafx;

import it.unibo.tevla.view.GameView;
import it.unibo.tevla.view.ViewObserver;
import it.unibo.tevla.view.javafx.screen.GameOverView;
import it.unibo.tevla.view.javafx.screen.SplashView;
import it.unibo.tevla.viewstate.GameOverViewState;
import it.unibo.tevla.viewstate.GameViewState;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.Objects;

/**
 * Implementazione JavaFX di {@link GameView} e facade della parte di vista.
 */
public final class JavaFxGameView implements GameView {

    private static final int SCENE_WIDTH = 1100;
    private static final int SCENE_HEIGHT = 720;

    private final Stage stage;
    private ViewObserver observer;
    private GameBoardView boardView;

    /**
     * Crea la view legata allo stage principale dell'applicazione.
     *
     * @param stage stage JavaFX da cui gestire le scene
     */
    public JavaFxGameView(final Stage stage) {
        this.stage = Objects.requireNonNull(stage, "Lo stage non puo' essere nullo.");
    }

    /**
     * Mostra la schermata di apertura con selezione modalita'.
     *
     * @param observer destinatario degli eventi utente
     */
    public void showSplash(final ViewObserver observer) {
        this.observer = Objects.requireNonNull(observer, "L'observer non puo' essere nullo.");
        this.boardView = null;
        final SplashView splash = new SplashView();
        splash.setOnStandardGameRequested(observer::onStandardGameRequested);
        splash.setOnTevlaGameRequested(observer::onTevlaGameRequested);
        splash.setOnContinueRequested(observer::onContinueRequested);
        splash.setContinueEnabled(observer.hasSavedGame());
        stage.setScene(new Scene(splash.getRoot(), SCENE_WIDTH, SCENE_HEIGHT));
        splash.play();
    }

    @Override
    public void showGameState(final GameViewState state) {
        Objects.requireNonNull(state, "Lo stato visuale non puo' essere nullo.");
        if (boardView == null) {
            boardView = createBoardView();
            stage.setScene(new Scene(boardView.getRoot(), SCENE_WIDTH, SCENE_HEIGHT));
        }
        boardView.render(state);
    }

    @Override
    public void showMessage(final String message) {
        Objects.requireNonNull(message, "Il messaggio non puo' essere nullo.");
        if (boardView != null) {
            boardView.showMessage(message);
        }
    }

    @Override
    public void showGameOver(final GameOverViewState state) {
        Objects.requireNonNull(state, "Lo stato di fine partita non puo' essere nullo.");
        this.boardView = null;
        final GameOverView gameOver = new GameOverView(state);
        gameOver.setOnNewGame(() -> showSplash(observer));
        gameOver.setOnExit(Platform::exit);
        stage.setScene(new Scene(gameOver.getRoot(), SCENE_WIDTH, SCENE_HEIGHT));
        gameOver.play();
    }

    private GameBoardView createBoardView() {
        final GameBoardView board = new GameBoardView();
        board.setOnRollRequested(observer::onDiceRolled);
        board.setOnSourceSelected(observer::onCheckerSelected);
        board.setOnDestinationSelected(observer::onDestinationSelected);
        board.setOnBarSelected(observer::onBarCheckerSelected);
        board.setOnOutsideSelected(observer::onExternalCheckerSelected);
        board.setOnBearOffRequested(observer::onBearingOffRequested);
        board.setOnBackwardDoubleDeclared(observer::onDeclareBackwardDouble);
        board.setOnReturnHome(() -> showSplash(observer));
        board.setOnExitGame(Platform::exit);
        board.setOnSaveRequested(observer::onSaveRequested);
        board.setOnUndoRequested(observer::onUndoRequested);
        board.setOnTurnConfirmed(observer::onTurnConfirmed);
        return board;
    }
}
