package it.unibo.tevla.view.javafx;

import java.util.List;

/**
 * Ordine visuale dei punti nella board JavaFX.
 * Questa classe non decide dove si trovano le pedine: quello resta nello stato
 * del Model. Qui viene definita solo la disposizione grafica dei numeri punto.
 */
final class BoardPointLayout {

    private static final int FIRST_POINT_IDENTIFIER = 1;
    private static final int LAST_POINT_IDENTIFIER = 24;
    private static final int EVEN_DIVISOR = 2;
    private static final int LIGHT_POINT_REMAINDER = 1;

    private static final List<Integer> TOP_ROW_POINTS = List.of(
        12, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1
    );
    private static final List<Integer> BOTTOM_ROW_POINTS = List.of(
        13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24
    );

    private BoardPointLayout() {
    }

    /**
     * Restituisce i punti mostrati nella fila superiore, da sinistra a destra.
     *
     * @return ordine visuale della fila superiore
     */
    static List<Integer> topRowPoints() {
        return TOP_ROW_POINTS;
    }

    /**
     * Restituisce i punti mostrati nella fila inferiore, da sinistra a destra.
     *
     * @return ordine visuale della fila inferiore
     */
    static List<Integer> bottomRowPoints() {
        return BOTTOM_ROW_POINTS;
    }

    /**
     * Indica se un punto deve usare il colore chiaro nella board.
     * La convenzione grafica alterna i colori: i punti dispari sono chiari,
     * i punti pari sono scuri.
     *
     * @param pointIdentifier identificativo del punto
     * @return {@code true} se il punto e' chiaro
     */
    static boolean isLightPoint(final int pointIdentifier) {
        validatePointIdentifier(pointIdentifier);
        return pointIdentifier % EVEN_DIVISOR == LIGHT_POINT_REMAINDER;
    }

    private static void validatePointIdentifier(final int pointIdentifier) {
        if (pointIdentifier < FIRST_POINT_IDENTIFIER || pointIdentifier > LAST_POINT_IDENTIFIER) {
            throw new IllegalArgumentException("Il punto deve essere compreso tra 1 e 24.");
        }
    }
}
