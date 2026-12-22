package it.unibo.tevla.model.game;

/**
 * Fasi del turno gestite dal modello.
 */
public enum GamePhase {

    WAITING_FOR_ROLL,

    PLAYING_REGULAR_MOVES,

    CHOOSING_BACKWARD_DOUBLE,

    PLAYING_BACKWARD_DOUBLE,

    TURN_FINISHED,

    GAME_OVER
}
