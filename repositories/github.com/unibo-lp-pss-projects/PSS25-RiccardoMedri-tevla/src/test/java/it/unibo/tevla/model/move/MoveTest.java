package it.unibo.tevla.model.move;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import it.unibo.tevla.model.player.CheckerLocation;
import it.unibo.tevla.model.player.PlayerColor;
import org.junit.jupiter.api.Test;

class MoveTest {

    private static final int VALID_DIE_VALUE = 3;

    @Test
    void moveShouldExposeProvidedData() {
        final PlayerColor playerColor = PlayerColor.WHITE;
        final CheckerLocation source = CheckerLocation.onPoint(8);
        final CheckerLocation destination = CheckerLocation.onPoint(11);
        final Move move = new Move(playerColor, source, destination, VALID_DIE_VALUE, MoveDirection.FORWARD);

        final PlayerColor actualPlayerColor = move.getPlayerColor();
        final CheckerLocation actualSource = move.getSource();
        final CheckerLocation actualDestination = move.getDestination();
        final int actualDieValue = move.getDieValue();
        final MoveDirection actualDirection = move.getDirection();

        assertEquals(playerColor, actualPlayerColor);
        assertEquals(source, actualSource);
        assertEquals(destination, actualDestination);
        assertEquals(VALID_DIE_VALUE, actualDieValue);
        assertEquals(MoveDirection.FORWARD, actualDirection);
    }

    @Test
    void moveShouldAllowStructurallyValidSpecialLocations() {
        final Move outsideEntryMove = new Move(
            PlayerColor.WHITE,
            CheckerLocation.outsideBoard(),
            CheckerLocation.onPoint(3),
            VALID_DIE_VALUE,
            MoveDirection.FORWARD
        );
        final Move barEntryMove = new Move(
            PlayerColor.BLACK,
            CheckerLocation.onBar(),
            CheckerLocation.onPoint(22),
            VALID_DIE_VALUE,
            MoveDirection.FORWARD
        );
        final Move bearingOffMove = new Move(
            PlayerColor.WHITE,
            CheckerLocation.onPoint(24),
            CheckerLocation.borneOff(),
            1,
            MoveDirection.FORWARD
        );

        assertEquals(CheckerLocation.Kind.OUTSIDE_BOARD, outsideEntryMove.getSource().getKind());
        assertEquals(CheckerLocation.Kind.BAR, barEntryMove.getSource().getKind());
        assertEquals(CheckerLocation.Kind.BORNE_OFF, bearingOffMove.getDestination().getKind());
    }

    @Test
    void moveShouldRejectNullPlayerColor() {
        final CheckerLocation source = CheckerLocation.onPoint(8);
        final CheckerLocation destination = CheckerLocation.onPoint(11);

        final NullPointerException exception = assertThrows(
            NullPointerException.class,
            () -> new Move(null, source, destination, VALID_DIE_VALUE, MoveDirection.FORWARD)
        );

        assertEquals("Il colore del giocatore non deve essere nullo.", exception.getMessage());
    }

    @Test
    void moveShouldRejectNullSource() {
        final CheckerLocation destination = CheckerLocation.onPoint(11);

        final NullPointerException exception = assertThrows(
            NullPointerException.class,
            () -> new Move(PlayerColor.WHITE, null, destination, VALID_DIE_VALUE, MoveDirection.FORWARD)
        );

        assertEquals("La posizione di partenza non deve essere nulla.", exception.getMessage());
    }

    @Test
    void moveShouldRejectNullDestination() {
        final CheckerLocation source = CheckerLocation.onPoint(8);

        final NullPointerException exception = assertThrows(
            NullPointerException.class,
            () -> new Move(PlayerColor.WHITE, source, null, VALID_DIE_VALUE, MoveDirection.FORWARD)
        );

        assertEquals("La posizione di arrivo non deve essere nulla.", exception.getMessage());
    }

    @Test
    void moveShouldRejectNullDirection() {
        final CheckerLocation source = CheckerLocation.onPoint(8);
        final CheckerLocation destination = CheckerLocation.onPoint(11);

        final NullPointerException exception = assertThrows(
            NullPointerException.class,
            () -> new Move(PlayerColor.WHITE, source, destination, VALID_DIE_VALUE, null)
        );

        assertEquals("La direzione della mossa non deve essere nulla.", exception.getMessage());
    }

    @Test
    void moveShouldRejectDieValueBelowRange() {
        final CheckerLocation source = CheckerLocation.onPoint(8);
        final CheckerLocation destination = CheckerLocation.onPoint(11);

        final IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new Move(PlayerColor.WHITE, source, destination, 0, MoveDirection.FORWARD)
        );

        assertEquals("Il valore del dado deve essere compreso tra 1 e 6.", exception.getMessage());
    }

    @Test
    void moveShouldRejectDieValueAboveRange() {
        final CheckerLocation source = CheckerLocation.onPoint(8);
        final CheckerLocation destination = CheckerLocation.onPoint(11);

        final IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new Move(PlayerColor.WHITE, source, destination, 7, MoveDirection.FORWARD)
        );

        assertEquals("Il valore del dado deve essere compreso tra 1 e 6.", exception.getMessage());
    }

    @Test
    void moveShouldRejectBorneOffSource() {
        final CheckerLocation destination = CheckerLocation.onPoint(11);

        final IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new Move(
                PlayerColor.WHITE,
                CheckerLocation.borneOff(),
                destination,
                VALID_DIE_VALUE,
                MoveDirection.FORWARD
            )
        );

        assertEquals("La posizione di partenza non puo' essere BORNE_OFF.", exception.getMessage());
    }

    @Test
    void moveShouldRejectDestinationOutsideBoard() {
        final CheckerLocation source = CheckerLocation.onPoint(8);

        final IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new Move(
                PlayerColor.WHITE,
                source,
                CheckerLocation.outsideBoard(),
                VALID_DIE_VALUE,
                MoveDirection.FORWARD
            )
        );

        assertEquals("La posizione di arrivo deve essere un punto del tavoliere o BORNE_OFF.", exception.getMessage());
    }

    @Test
    void moveShouldRejectDestinationOnBar() {
        final CheckerLocation source = CheckerLocation.onPoint(8);

        final IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new Move(
                PlayerColor.WHITE,
                source,
                CheckerLocation.onBar(),
                VALID_DIE_VALUE,
                MoveDirection.FORWARD
            )
        );

        assertEquals("La posizione di arrivo deve essere un punto del tavoliere o BORNE_OFF.", exception.getMessage());
    }

    @Test
    void moveShouldRejectIdenticalSourceAndDestination() {
        final CheckerLocation point = CheckerLocation.onPoint(8);

        final IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new Move(PlayerColor.WHITE, point, point, VALID_DIE_VALUE, MoveDirection.FORWARD)
        );

        assertEquals("La posizione di partenza e quella di arrivo devono essere diverse.", exception.getMessage());
    }

    @Test
    void equalMovesShouldHaveSameHashCode() {
        final Move firstMove = new Move(
            PlayerColor.BLACK,
            CheckerLocation.onPoint(20),
            CheckerLocation.onPoint(17),
            VALID_DIE_VALUE,
            MoveDirection.BACKWARD
        );
        final Move sameMove = new Move(
            PlayerColor.BLACK,
            CheckerLocation.onPoint(20),
            CheckerLocation.onPoint(17),
            VALID_DIE_VALUE,
            MoveDirection.BACKWARD
        );

        final boolean equal = firstMove.equals(sameMove);
        final int firstHashCode = firstMove.hashCode();
        final int secondHashCode = sameMove.hashCode();

        assertEquals(true, equal);
        assertEquals(firstHashCode, secondHashCode);
    }
}
