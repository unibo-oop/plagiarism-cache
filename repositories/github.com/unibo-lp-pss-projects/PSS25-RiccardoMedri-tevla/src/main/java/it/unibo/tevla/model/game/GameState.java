package it.unibo.tevla.model.game;

import it.unibo.tevla.model.dice.Roll;
import it.unibo.tevla.model.player.Player;
import it.unibo.tevla.model.player.PlayerColor;

import java.util.Objects;

/**
 * Stato immutabile di una partita.
 * Contiene solo dati di dominio e non include logica dipendente dalla variante.
 */
public final class GameState {

    private static final int MAX_MOVES_REMAINING = 4;
    private static final String GAME_OVER_TURN_PROGRESS_MESSAGE =
        "La progressione del turno non puo' impostare la fase GAME_OVER.";
    private static final String WAITING_PHASE_TURN_DATA_MESSAGE =
        "Uno stato in attesa di lancio non puo' avere lancio o mosse residue.";
    private static final String GAME_OVER_TURN_DATA_MESSAGE =
        "Uno stato terminato non puo' avere lancio o mosse residue.";
    private static final String MOVING_PHASE_ROLL_MESSAGE =
        "Uno stato di movimento deve avere un lancio corrente.";
    private static final String MOVING_PHASE_MOVES_MESSAGE =
        "Uno stato di movimento deve avere almeno una mossa residua.";
    private static final String NON_MOVING_PHASE_MOVES_MESSAGE =
        "Questa fase non puo' avere mosse residue.";

    private final Player whitePlayer;
    private final Player blackPlayer;
    private final PlayerColor currentPlayer;
    private final GamePhase phase;
    private final Roll currentRoll;
    private final int movesRemaining;
    private final PlayerColor winner;

    /**
     * Crea una snapshot immutabile della partita.
     *
     * @param whitePlayer giocatore bianco
     * @param blackPlayer giocatore nero
     * @param currentPlayer giocatore di turno
     * @param phase fase corrente della partita
     * @param currentRoll lancio corrente, oppure nullo quando la fase non lo prevede
     * @param movesRemaining numero di mosse residue nel turno corrente
     * @param winner vincitore, valorizzato solo se la fase e' GAME_OVER
     * @throws NullPointerException se giocatori, giocatore corrente o fase sono nulli
     * @throws IllegalArgumentException se i giocatori hanno colore errato o lo stato di fase/progresso e' incoerente
     */
    public GameState(
        final Player whitePlayer,
        final Player blackPlayer,
        final PlayerColor currentPlayer,
        final GamePhase phase,
        final Roll currentRoll,
        final int movesRemaining,
        final PlayerColor winner
    ) {
        this.whitePlayer = validatePlayer(whitePlayer, PlayerColor.WHITE);
        this.blackPlayer = validatePlayer(blackPlayer, PlayerColor.BLACK);
        this.currentPlayer = Objects.requireNonNull(currentPlayer, "Il giocatore di turno non puo' essere nullo.");
        this.phase = Objects.requireNonNull(phase, "La fase di gioco non puo' essere nulla.");
        this.currentRoll = currentRoll;
        validateMovesRemaining(movesRemaining);
        validateWinnerConsistency(phase, winner);
        validatePhaseProgressConsistency(this.phase, this.currentRoll, movesRemaining);
        this.movesRemaining = movesRemaining;
        this.winner = winner;
    }

    public Player getWhitePlayer() {
        return whitePlayer;
    }

    public Player getBlackPlayer() {
        return blackPlayer;
    }

    /**
     * Restituisce il giocatore del colore indicato.
     *
     * @param color colore richiesto
     * @return giocatore corrispondente
     * @throws NullPointerException se il colore e' nullo
     */
    public Player getPlayer(final PlayerColor color) {
        Objects.requireNonNull(color, "Il colore del giocatore non deve essere nullo.");
        if (PlayerColor.WHITE.equals(color)) {
            return whitePlayer;
        }
        return blackPlayer;
    }

    public PlayerColor getCurrentPlayer() {
        return currentPlayer;
    }

    public GamePhase getPhase() {
        return phase;
    }

    public Roll getCurrentRoll() {
        return currentRoll;
    }

    public int getMovesRemaining() {
        return movesRemaining;
    }

    public PlayerColor getWinner() {
        return winner;
    }

    public boolean isGameOver() {
        return GamePhase.GAME_OVER.equals(phase);
    }

    /**
     * Crea una nuova snapshot sostituendo solo i giocatori.
     *
     * @param whitePlayer nuovo giocatore bianco
     * @param blackPlayer nuovo giocatore nero
     * @return nuovo stato con gli stessi dati di turno e i giocatori indicati
     * @throws NullPointerException se uno dei giocatori e' nullo
     * @throws IllegalArgumentException se un giocatore ha colore non coerente
     */
    public GameState withPlayers(final Player whitePlayer, final Player blackPlayer) {
        return new GameState(
            whitePlayer,
            blackPlayer,
            currentPlayer,
            phase,
            currentRoll,
            movesRemaining,
            winner
        );
    }

    /**
     * Crea una nuova snapshot aggiornando solo l'avanzamento non terminale del turno.
     *
     * @param phase fase non terminale da impostare
     * @param currentRoll lancio corrente, oppure nullo quando non presente
     * @param movesRemaining mosse rimanenti
     * @return nuovo stato con gli stessi giocatori e giocatore attivo
     * @throws NullPointerException se la fase e' nulla
     * @throws IllegalArgumentException se la fase e' GAME_OVER o lo stato di fase/progresso e' incoerente
     */
    public GameState withTurnProgress(final GamePhase phase, final Roll currentRoll, final int movesRemaining) {
        if (GamePhase.GAME_OVER.equals(phase)) {
            throw new IllegalArgumentException(GAME_OVER_TURN_PROGRESS_MESSAGE);
        }
        return new GameState(
            whitePlayer,
            blackPlayer,
            currentPlayer,
            phase,
            currentRoll,
            movesRemaining,
            winner
        );
    }

    /**
     * Crea una nuova snapshot pronta per il lancio del giocatore indicato.
     *
     * @param nextPlayer prossimo giocatore attivo
     * @return nuovo stato in WAITING_FOR_ROLL senza lancio, mosse residue o vincitore
     * @throws NullPointerException se il giocatore indicato e' nullo
     */
    public GameState withWaitingForRoll(final PlayerColor nextPlayer) {
        return new GameState(
            whitePlayer,
            blackPlayer,
            nextPlayer,
            GamePhase.WAITING_FOR_ROLL,
            null,
            0,
            null
        );
    }

    /**
     * Crea una nuova snapshot terminale in cui il giocatore corrente e' il vincitore.
     *
     * @return nuovo stato in GAME_OVER con vincitore uguale al giocatore corrente
     */
    public GameState withCurrentPlayerWinner() {
        return new GameState(
            whitePlayer,
            blackPlayer,
            currentPlayer,
            GamePhase.GAME_OVER,
            null,
            0,
            currentPlayer
        );
    }

    @Override
    public String toString() {
        return "GameState{whitePlayer=" + whitePlayer
            + ", blackPlayer=" + blackPlayer
            + ", currentPlayer=" + currentPlayer
            + ", phase=" + phase
            + ", currentRoll=" + currentRoll
            + ", movesRemaining=" + movesRemaining
            + ", winner=" + winner
            + "}";
    }

    private static Player validatePlayer(final Player player, final PlayerColor expectedColor) {
        final Player checkedPlayer = Objects.requireNonNull(player, "Il giocatore non puo' essere nullo.");
        if (!expectedColor.equals(checkedPlayer.getColor())) {
            throw new IllegalArgumentException("Il giocatore deve avere il colore " + expectedColor.name() + ".");
        }
        return checkedPlayer;
    }

    private static void validateMovesRemaining(final int movesRemaining) {
        if (movesRemaining < 0) {
            throw new IllegalArgumentException("Le mosse rimanenti non possono essere negative: " + movesRemaining);
        }
        if (movesRemaining > MAX_MOVES_REMAINING) {
            throw new IllegalArgumentException("Le mosse rimanenti non possono essere maggiori di 4: " + movesRemaining);
        }
    }

    private static void validateWinnerConsistency(final GamePhase phase, final PlayerColor winner) {
        if (GamePhase.GAME_OVER.equals(phase) && winner == null) {
            throw new IllegalArgumentException("Il vincitore deve essere specificato quando la partita e' terminata.");
        }
        if (!GamePhase.GAME_OVER.equals(phase) && winner != null) {
            throw new IllegalArgumentException("Il vincitore non puo' essere presente se la partita non e' terminata.");
        }
    }

    private static void validatePhaseProgressConsistency(
        final GamePhase phase,
        final Roll currentRoll,
        final int movesRemaining
    ) {
        switch (phase) {
            case WAITING_FOR_ROLL -> validateWaitingForRollState(currentRoll, movesRemaining);
            case PLAYING_REGULAR_MOVES, PLAYING_BACKWARD_DOUBLE -> validateMovingState(currentRoll, movesRemaining);
            case CHOOSING_BACKWARD_DOUBLE, TURN_FINISHED -> validateNoRemainingMoves(movesRemaining);
            case GAME_OVER -> validateGameOverState(currentRoll, movesRemaining);
        }
    }

    private static void validateWaitingForRollState(final Roll currentRoll, final int movesRemaining) {
        if (currentRoll != null || movesRemaining != 0) {
            throw new IllegalArgumentException(WAITING_PHASE_TURN_DATA_MESSAGE);
        }
    }

    private static void validateMovingState(final Roll currentRoll, final int movesRemaining) {
        if (currentRoll == null) {
            throw new IllegalArgumentException(MOVING_PHASE_ROLL_MESSAGE);
        }
        if (movesRemaining == 0) {
            throw new IllegalArgumentException(MOVING_PHASE_MOVES_MESSAGE);
        }
    }

    private static void validateNoRemainingMoves(final int movesRemaining) {
        if (movesRemaining != 0) {
            throw new IllegalArgumentException(NON_MOVING_PHASE_MOVES_MESSAGE);
        }
    }

    private static void validateGameOverState(final Roll currentRoll, final int movesRemaining) {
        if (currentRoll != null || movesRemaining != 0) {
            throw new IllegalArgumentException(GAME_OVER_TURN_DATA_MESSAGE);
        }
    }
}
