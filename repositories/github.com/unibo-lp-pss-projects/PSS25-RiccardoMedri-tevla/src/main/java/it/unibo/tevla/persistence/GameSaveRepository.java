package it.unibo.tevla.persistence;

import it.unibo.tevla.model.game.GameSession;

import java.util.Optional;

/**
 * Porta di persistenza per salvare e caricare una sessione di gioco.
 */
public interface GameSaveRepository {

    /**
     * Salva la sessione corrente.
     *
     * @param session sessione da salvare
     * @return {@code true} se il salvataggio e' riuscito
     */
    boolean save(GameSession session);

    /**
     * Carica una sessione salvata.
     *
     * @return sessione caricata, oppure vuoto se il caricamento fallisce
     */
    Optional<GameSession> load();

    /**
     * Indica se esiste un file di salvataggio.
     *
     * @return {@code true} se il salvataggio e' presente
     */
    boolean savedGameExists();
}
