package it.unibo.tevla.view.javafx;

import javafx.scene.text.Font;

import java.io.IOException;
import java.io.InputStream;

/**
 * Carica e registra i font imbarcati dell'applicazione.
 *
 * <p>Va invocato una sola volta all'avvio, dopo che il toolkit JavaFX è attivo
 * (es. dentro {@code Application.start}). Se un font non è disponibile la vista
 * degrada al fallback serif/sans del tema senza errori.
 */
public final class Fonts {

    private static final String CORMORANT_GARAMOND = "/fonts/CormorantGaramond.ttf";
    private static final double LOAD_SIZE = 12;

    private static boolean loaded;

    private Fonts() {
    }

    /**
     * Carica i font imbarcati (idempotente).
     */
    public static void load() {
        if (loaded) {
            return;
        }
        loaded = true;
        loadFont(CORMORANT_GARAMOND);
    }

    private static void loadFont(final String resourcePath) {
        try (InputStream stream = Fonts.class.getResourceAsStream(resourcePath)) {
            if (stream == null) {
                return;
            }
            Font.loadFont(stream, LOAD_SIZE);
        } catch (final IOException ignored) {
            // Font assente o illeggibile: si usa il fallback definito nel tema.
        }
    }
}
