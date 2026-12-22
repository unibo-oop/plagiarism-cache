package it.unibo.tevla;

import it.unibo.tevla.view.javafx.TevlaApplication;
import javafx.application.Application;

public final class Launcher {

    private Launcher() {
    }

    public static void main(final String[] args) {
        Application.launch(TevlaApplication.class, args);
    }
}
