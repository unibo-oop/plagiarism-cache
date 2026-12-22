package it.unibo.tevla.viewstate;

/**
 * Aree speciali renderizzabili del tavoliere.
 *
 * @param whiteBar barra del bianco
 * @param blackBar barra del nero
 * @param whiteBorneOff area uscita del bianco
 * @param blackBorneOff area uscita del nero
 * @param whiteOutsideBoard area fuori tavolo del bianco
 * @param blackOutsideBoard area fuori tavolo del nero
 */
public record GameViewAreas(
    AreaViewState whiteBar,
    AreaViewState blackBar,
    AreaViewState whiteBorneOff,
    AreaViewState blackBorneOff,
    AreaViewState whiteOutsideBoard,
    AreaViewState blackOutsideBoard
) {
}
