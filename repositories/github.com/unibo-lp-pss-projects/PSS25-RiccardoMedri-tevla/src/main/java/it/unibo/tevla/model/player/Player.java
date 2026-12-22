package it.unibo.tevla.model.player;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Rappresenta un giocatore e le posizioni di tutte le pedine che possiede.
 */
public final class Player {

    public static final int CHECKER_COUNT = 15;

    private static final String INVALID_CHECKER_COUNT_MESSAGE = "Un giocatore deve possedere esattamente 15 pedine.";
    private static final String MISSING_SOURCE_CHECKER_MESSAGE =
        "La pedina da spostare non e' presente nella posizione indicata.";

    private final PlayerColor color;
    private final List<CheckerLocation> checkerLocations;

    /**
     * Crea un giocatore con una rappresentazione esplicita delle posizioni delle pedine.
     *
     * @param color colore del giocatore
     * @param checkerLocations posizioni delle 15 pedine possedute
     * @throws IllegalArgumentException se il numero di posizioni delle pedine non e' 15
     * @throws NullPointerException se il colore, la lista o una posizione di pedina sono nulli
     */
    public Player(final PlayerColor color, final List<CheckerLocation> checkerLocations) {
        this.color = Objects.requireNonNull(color, "Il colore del giocatore non deve essere nullo.");
        this.checkerLocations = List.copyOf(validateCheckerLocations(checkerLocations));
    }

    /**
     * Crea un giocatore con tutte le pedine fuori dal tavoliere.
     *
     * @param color colore del giocatore
     * @return giocatore con quindici pedine fuori dal tavoliere
     * @throws NullPointerException se il colore e' nullo
     */
    public static Player withAllCheckersOutside(final PlayerColor color) {
        final List<CheckerLocation> locations = new ArrayList<>();
        for (int count = 0; count < CHECKER_COUNT; count++) {
            locations.add(CheckerLocation.outsideBoard());
        }
        return new Player(color, locations);
    }

    public PlayerColor getColor() {
        return color;
    }

    public int getMovementDirection() {
        return color.getMovementDirection();
    }

    public List<CheckerLocation> getCheckerLocations() {
        return List.copyOf(checkerLocations);
    }

    /**
     * Crea un nuovo giocatore spostando esattamente una pedina dalla sorgente alla destinazione.
     *
     * @param source posizione della pedina da spostare
     * @param destination nuova posizione della pedina
     * @return nuovo giocatore con una sola pedina spostata
     * @throws NullPointerException se sorgente o destinazione sono nulle
     * @throws IllegalStateException se nessuna pedina si trova nella sorgente indicata
     */
    public Player withCheckerMoved(final CheckerLocation source, final CheckerLocation destination) {
        final CheckerLocation checkedSource =
            Objects.requireNonNull(source, "La posizione sorgente non deve essere nulla.");
        final CheckerLocation checkedDestination =
            Objects.requireNonNull(destination, "La posizione destinazione non deve essere nulla.");
        final List<CheckerLocation> updatedLocations = new ArrayList<>(checkerLocations);
        for (int index = 0; index < updatedLocations.size(); index++) {
            if (checkedSource.equals(updatedLocations.get(index))) {
                updatedLocations.set(index, checkedDestination);
                return new Player(color, updatedLocations);
            }
        }
        throw new IllegalStateException(MISSING_SOURCE_CHECKER_MESSAGE);
    }

    public int countCheckersOnPoint(final int pointIdentifier) {
        final CheckerLocation expectedLocation = CheckerLocation.onPoint(pointIdentifier);
        int count = 0;
        for (final CheckerLocation location : checkerLocations) {
            if (expectedLocation.equals(location)) {
                count++;
            }
        }
        return count;
    }

    /**
     * Conta le pedine in una certa categoria di posizione.
     *
     * @param kind tipo di posizione da contare
     * @return numero di pedine in quella categoria
     * @throws NullPointerException se il tipo di posizione e' nullo
     */
    public int countCheckersByKind(final CheckerLocation.Kind kind) {
        Objects.requireNonNull(kind, "Il tipo di posizione della pedina non deve essere nullo.");
        int count = 0;
        for (final CheckerLocation location : checkerLocations) {
            if (kind.equals(location.getKind())) {
                count++;
            }
        }
        return count;
    }

    @Override
    public String toString() {
        return "Player{color=" + color + ", checkerLocations=" + checkerLocations + "}";
    }

    private static List<CheckerLocation> validateCheckerLocations(final List<CheckerLocation> checkerLocations) {
        final List<CheckerLocation> checkedLocations = List.copyOf(
            Objects.requireNonNull(checkerLocations, "Le posizioni delle pedine non devono essere nulle.")
        );
        if (checkedLocations.size() != CHECKER_COUNT) {
            throw new IllegalArgumentException(INVALID_CHECKER_COUNT_MESSAGE);
        }
        return checkedLocations;
    }
}
