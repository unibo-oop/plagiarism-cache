package it.unibo.tevla.controller;

import it.unibo.tevla.model.board.Point;
import it.unibo.tevla.model.dice.Dice;
import it.unibo.tevla.model.dice.Roll;
import it.unibo.tevla.model.game.GameMode;
import it.unibo.tevla.model.game.GamePhase;
import it.unibo.tevla.model.game.GameSession;
import it.unibo.tevla.model.game.GameState;
import it.unibo.tevla.model.move.Move;
import it.unibo.tevla.model.move.MoveDirection;
import it.unibo.tevla.model.player.CheckerLocation;
import it.unibo.tevla.model.player.PlayerColor;
import it.unibo.tevla.persistence.GameSaveRepository;
import it.unibo.tevla.persistence.JsonGameSaveRepository;
import it.unibo.tevla.view.GameView;
import it.unibo.tevla.view.ViewObserver;
import it.unibo.tevla.viewstate.GameViewState;
import it.unibo.tevla.viewstate.HintsViewState;

import java.util.Objects;
import java.util.Optional;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Controller MVC: riceve eventi dalla View, invoca il Model e aggiorna la ViewState.
 */
public final class GameControllerImpl implements GameController, ViewObserver {

    private static final String NO_GAME_MESSAGE = "Seleziona prima una modalita' di gioco.";
    private static final String ROLL_NOT_ALLOWED_MESSAGE = "Il lancio dei dadi non e' consentito in questa fase.";
    private static final String ROLL_FIRST_MESSAGE = "Lancia prima i dadi.";
    private static final String SELECT_CHECKER_FIRST_MESSAGE = "Seleziona prima una pedina.";
    private static final String INVALID_POINT_MESSAGE = "Punto del tavoliere non valido.";
    private static final String ILLEGAL_MOVE_MESSAGE = "Mossa non valida.";
    private static final String NO_LEGAL_MOVE_MESSAGE = "Nessuna mossa legale: turno passato.";
    private static final String SAVE_OK_MESSAGE = "Partita salvata. Puoi continuare a giocare o uscire.";
    private static final String SAVE_FAIL_MESSAGE = "Impossibile salvare la partita.";
    private static final String UNDO_OK_MESSAGE = "Ultima mossa annullata.";
    private static final String UNDO_UNAVAILABLE_MESSAGE = "Nessuna mossa da annullare.";
    private static final String CONFIRM_NOT_ALLOWED_MESSAGE = "Gioca tutte le mosse disponibili prima di confermare.";
    private static final String LOAD_FAIL_MESSAGE = "Nessuna partita salvata da riprendere.";
    private static final PlayerColor DEFAULT_STARTING_PLAYER = PlayerColor.WHITE;

    private final GameView view;
    private final Dice dice;
    private final GameSaveRepository saveRepository;

    private GameSession gameSession;
    private CheckerLocation selectedSource;

    /**
     * Crea il controller con dadi reali e repository JSON di default.
     *
     * @param view vista da aggiornare
     */
    public GameControllerImpl(final GameView view) {
        this(view, new Dice(), new JsonGameSaveRepository());
    }

    /**
     * Crea il controller con dadi espliciti, utile nei test.
     *
     * @param view vista da aggiornare
     * @param dice generatore dei lanci
     */
    public GameControllerImpl(final GameView view, final Dice dice) {
        this(view, dice, new JsonGameSaveRepository());
    }

    /**
     * Crea il controller con tutte le dipendenze esplicite.
     *
     * @param view vista da aggiornare
     * @param dice generatore dei lanci
     * @param saveRepository repository di salvataggio
     */
    public GameControllerImpl(final GameView view, final Dice dice, final GameSaveRepository saveRepository) {
        this.view = Objects.requireNonNull(view, "La vista non puo' essere nulla.");
        this.dice = Objects.requireNonNull(dice, "Il dado non puo' essere nullo.");
        this.saveRepository = Objects.requireNonNull(saveRepository, "Il repository non puo' essere nullo.");
    }

    @Override
    public void onStandardGameRequested() {
        startGame(GameMode.STANDARD, DEFAULT_STARTING_PLAYER);
    }

    @Override
    public void onTevlaGameRequested() {
        startGame(GameMode.TEVLA, DEFAULT_STARTING_PLAYER);
    }

    @Override
    public void onDiceRolled() {
        if (gameSession == null) {
            view.showMessage(NO_GAME_MESSAGE);
            return;
        }
        if (!GamePhase.WAITING_FOR_ROLL.equals(gameSession.getCurrentState().getPhase())) {
            view.showMessage(ROLL_NOT_ALLOWED_MESSAGE);
            return;
        }
        final Roll roll = dice.roll();
        gameSession.startTurn(roll);
        selectedSource = null;
        redrawGameState();
        if (gameSession.isTurnComplete()) {
            view.showMessage(NO_LEGAL_MOVE_MESSAGE);
            finishTurn();
        }
    }

    @Override
    public void onCheckerSelected(final int sourcePoint) {
        if (!hasActiveTurn()) {
            view.showMessage(ROLL_FIRST_MESSAGE);
            return;
        }
        if (!isValidPoint(sourcePoint)) {
            view.showMessage(INVALID_POINT_MESSAGE);
            return;
        }
        selectedSource = CheckerLocation.onPoint(sourcePoint);
        redrawGameState();
    }

    @Override
    public void onDestinationSelected(final int destinationPoint) {
        if (!hasActiveTurn()) {
            view.showMessage(ROLL_FIRST_MESSAGE);
            return;
        }
        if (selectedSource == null) {
            view.showMessage(SELECT_CHECKER_FIRST_MESSAGE);
            return;
        }
        if (!isValidPoint(destinationPoint)) {
            view.showMessage(INVALID_POINT_MESSAGE);
            return;
        }
        finalizeMoveAttempt(attemptMove(CheckerLocation.onPoint(destinationPoint), gameSession.getCurrentMoveDirection()));
    }

    @Override
    public void onExternalCheckerSelected() {
        if (!hasActiveTurn()) {
            view.showMessage(ROLL_FIRST_MESSAGE);
            return;
        }
        selectedSource = CheckerLocation.outsideBoard();
        redrawGameState();
    }

    @Override
    public void onDeclareBackwardDouble(final int dieValue) {
        if (!hasActiveTurn()) {
            view.showMessage(ROLL_FIRST_MESSAGE);
            return;
        }
        try {
            gameSession.declareBackwardDouble(dieValue);
            redrawGameState();
            if (gameSession.isTurnComplete()) {
                finishTurn();
            }
        } catch (IllegalArgumentException | IllegalStateException failure) {
            view.showMessage(failure.getMessage());
        }
    }

    @Override
    public void onBarCheckerSelected() {
        if (!hasActiveTurn()) {
            view.showMessage(ROLL_FIRST_MESSAGE);
            return;
        }
        selectedSource = CheckerLocation.onBar();
        redrawGameState();
    }

    @Override
    public void onBearingOffRequested() {
        if (!hasActiveTurn()) {
            view.showMessage(ROLL_FIRST_MESSAGE);
            return;
        }
        if (selectedSource == null) {
            view.showMessage(SELECT_CHECKER_FIRST_MESSAGE);
            return;
        }
        finalizeMoveAttempt(attemptMove(CheckerLocation.borneOff(), MoveDirection.FORWARD));
    }

    @Override
    public GameViewState getCurrentViewState() {
        if (gameSession == null) {
            return null;
        }
        return buildViewState(null);
    }

    @Override
    public void onSaveRequested() {
        if (gameSession == null) {
            view.showMessage(NO_GAME_MESSAGE);
            return;
        }
        view.showMessage(saveRepository.save(gameSession) ? SAVE_OK_MESSAGE : SAVE_FAIL_MESSAGE);
    }

    @Override
    public void onUndoRequested() {
        if (gameSession == null || !gameSession.canUndo()) {
            view.showMessage(UNDO_UNAVAILABLE_MESSAGE);
            return;
        }
        gameSession.undoLastAction();
        selectedSource = null;
        redrawGameState();
        view.showMessage(UNDO_OK_MESSAGE);
    }

    @Override
    public void onTurnConfirmed() {
        if (!hasActiveTurn()) {
            view.showMessage(ROLL_FIRST_MESSAGE);
            return;
        }
        if (!gameSession.canConfirmTurn()) {
            view.showMessage(CONFIRM_NOT_ALLOWED_MESSAGE);
            return;
        }
        finishTurn();
    }

    @Override
    public void onContinueRequested() {
        final Optional<GameSession> loadedSession = saveRepository.load();
        if (loadedSession.isEmpty()) {
            view.showMessage(LOAD_FAIL_MESSAGE);
            return;
        }
        gameSession = loadedSession.get();
        selectedSource = null;
        redrawGameState();
    }

    @Override
    public boolean hasSavedGame() {
        // Il pulsante "Continua" va abilitato solo se esiste un salvataggio davvero
        // ripristinabile: non basta che il file esista, deve anche essere caricabile
        // (stessa condizione che onContinueRequested richiede per avere successo).
        return saveRepository.load().isPresent();
    }

    GameState getCurrentState() {
        if (gameSession == null) {
            return null;
        }
        return gameSession.getCurrentState();
    }

    private void startGame(final GameMode mode, final PlayerColor startingPlayer) {
        gameSession = GameSession.newGame(mode, startingPlayer);
        selectedSource = null;
        redrawGameState();
    }

    private boolean attemptMove(final CheckerLocation destination, final MoveDirection direction) {
        if (selectedSource.equals(destination)) {
            return false;
        }
        final PlayerColor color = gameSession.getCurrentState().getCurrentPlayer();
        for (final int dieValue : gameSession.getAvailableDieValues()) {
            final Move candidate = new Move(color, selectedSource, destination, dieValue, direction);
            if (gameSession.tryMove(candidate)) {
                return true;
            }
        }
        return false;
    }

    private void finalizeMoveAttempt(final boolean applied) {
        selectedSource = null;
        if (!applied) {
            redrawGameState(ILLEGAL_MOVE_MESSAGE);
            view.showMessage(ILLEGAL_MOVE_MESSAGE);
            return;
        }
        redrawGameState();
    }

    private void finishTurn() {
        final GameState currentState = gameSession.confirmTurn();
        selectedSource = null;
        if (currentState.isGameOver()) {
            view.showGameOver(GameViewStateMapper.gameOver(currentState.getWinner()));
        } else {
            redrawGameState();
            view.showMessage("Turno di: " + currentState.getCurrentPlayer());
        }
    }

    private void redrawGameState() {
        redrawGameState(null);
    }

    private void redrawGameState(final String message) {
        view.showGameState(buildViewState(message));
    }

    private GameViewState buildViewState(final String message) {
        final boolean undoEnabled = gameSession != null && gameSession.canUndo();
        final boolean confirmEnabled = gameSession != null && gameSession.canConfirmTurn();
        return GameViewStateMapper.from(
            gameSession.getCurrentState(),
            gameSession.getMode(),
            selectedSource,
            message,
            undoEnabled,
            confirmEnabled,
            buildHintsViewState(),
            legalBackwardDoubleValues(),
            legalSourceLocations()
        );
    }

    private HintsViewState buildHintsViewState() {
        if (!hasActiveTurn() || selectedSource == null) {
            return HintsViewState.empty();
        }
        final Set<Integer> legalPointDestinations = new TreeSet<>();
        boolean bearOffLegal = false;
        for (final CheckerLocation destination : gameSession.getLegalDestinations(selectedSource)) {
            if (destination.isOnPoint()) {
                legalPointDestinations.add(destination.getPointIdentifier());
            } else if (CheckerLocation.Kind.BORNE_OFF.equals(destination.getKind())) {
                bearOffLegal = true;
            }
        }
        return HintsViewState.of(legalPointDestinations, bearOffLegal);
    }

    private List<Integer> legalBackwardDoubleValues() {
        if (!hasActiveTurn()) {
            return List.of();
        }
        return List.copyOf(new TreeSet<>(gameSession.getLegalBackwardDoubleValues()));
    }

    private Set<CheckerLocation> legalSourceLocations() {
        if (!hasActiveTurn() || selectedSource != null || !isMovePhase(gameSession.getCurrentState().getPhase())) {
            return Set.of();
        }
        return gameSession.getLegalSources();
    }

    private boolean hasActiveTurn() {
        return gameSession != null && gameSession.hasActiveTurn();
    }

    private static boolean isMovePhase(final GamePhase phase) {
        return GamePhase.PLAYING_REGULAR_MOVES.equals(phase)
            || GamePhase.PLAYING_BACKWARD_DOUBLE.equals(phase);
    }

    private static boolean isValidPoint(final int pointIdentifier) {
        return pointIdentifier >= Point.FIRST_IDENTIFIER && pointIdentifier <= Point.LAST_IDENTIFIER;
    }
}
