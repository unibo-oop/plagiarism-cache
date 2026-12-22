package it.unibo.tevla.view.javafx;

import it.unibo.tevla.controller.GameControllerImpl;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Punto d'ingresso JavaFX. Carica i font, crea il triplice MVC e mostra lo
 * splash iniziale (che ospita la selezione della modalità di gioco).
 * La classe che contiene {@code main()} è separata: vedi {@code Launcher}.
 */
public final class TevlaApplication extends Application {

    @Override
    public void start(final Stage primaryStage) {
        primaryStage.setTitle("Tevla");
        Fonts.load();

        final JavaFxGameView view = new JavaFxGameView(primaryStage);
        final GameControllerImpl controller = new GameControllerImpl(view);

        view.showSplash(controller);
        primaryStage.show();
    }
}
