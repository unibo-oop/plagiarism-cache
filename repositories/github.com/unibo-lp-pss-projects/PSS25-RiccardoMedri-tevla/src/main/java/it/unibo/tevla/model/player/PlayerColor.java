package it.unibo.tevla.model.player;

/**
 * Insieme stabile dei colori dei giocatori e della loro direzione di movimento normale nel modello.
 */
public enum PlayerColor {

    WHITE(1),
    BLACK(-1);

    private final int movementDirection;

    PlayerColor(final int movementDirection) {
        this.movementDirection = movementDirection;
    }

    public int getMovementDirection() {
        return movementDirection;
    }

    @Override
    public String toString() {
        return name() + "{movementDirection=" + movementDirection + "}";
    }
}
