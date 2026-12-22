package it.unibo.tevla.view.javafx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Verifica la logica di decisione del drag &amp; drop ({@link BoardDragAndDrop}):
 * quali intenzioni vengono notificate all'ospite a fronte di un rilascio e la
 * validazione/formato del payload. Non esercita gli eventi JavaFX nativi (sono
 * collante del framework, difficile da simulare headless), ma copre il
 * comportamento che potrebbe regredire.
 */
class BoardDragAndDropTest {

    private static final int SOURCE_POINT = 5;
    private static final int DESTINATION_POINT = 8;

    /** Ospite di test che registra, in ordine, le notifiche ricevute. */
    private static final class RecordingHost implements BoardDragAndDrop.Host {
        private static final String ACTIVE_CHECKER_STYLE_CLASS = "checker-light";

        private final List<String> calls = new ArrayList<>();

        @Override
        public boolean isMoveInputEnabled() {
            return true;
        }

        @Override
        public boolean hasActiveState() {
            return true;
        }

        @Override
        public String activeCheckerStyleClass() {
            return ACTIVE_CHECKER_STYLE_CLASS;
        }

        @Override
        public void clearSelection() {
            calls.add("clear");
        }

        @Override
        public void notifySource(final int point) {
            calls.add("source:" + point);
        }

        @Override
        public void notifyDestination(final int point) {
            calls.add("dest:" + point);
        }

        @Override
        public void notifyBar() {
            calls.add("bar");
        }

        @Override
        public void notifyOutside() {
            calls.add("outside");
        }

        @Override
        public void notifyBearOff() {
            calls.add("bearoff");
        }
    }

    @Test
    void dropOnPointFromPointShouldNotifySourceThenDestination() {
        final RecordingHost host = new RecordingHost();
        final BoardDragAndDrop dnd = new BoardDragAndDrop(host);

        final boolean completed = dnd.dropOnPoint(DESTINATION_POINT, BoardDragAndDrop.pointPayload(SOURCE_POINT));

        assertTrue(completed);
        assertEquals(List.of("source:" + SOURCE_POINT, "dest:" + DESTINATION_POINT), host.calls);
    }

    @Test
    void dropOnSamePointShouldDoNothing() {
        final RecordingHost host = new RecordingHost();
        final BoardDragAndDrop dnd = new BoardDragAndDrop(host);

        final boolean completed = dnd.dropOnPoint(SOURCE_POINT, BoardDragAndDrop.pointPayload(SOURCE_POINT));

        assertFalse(completed);
        assertTrue(host.calls.isEmpty());
    }

    @Test
    void dropOnPointFromBarShouldNotifyBarThenDestination() {
        final RecordingHost host = new RecordingHost();
        final BoardDragAndDrop dnd = new BoardDragAndDrop(host);

        final boolean completed = dnd.dropOnPoint(DESTINATION_POINT, BoardDragAndDrop.BAR);

        assertTrue(completed);
        assertEquals(List.of("bar", "dest:" + DESTINATION_POINT), host.calls);
    }

    @Test
    void dropOnPointFromOutsideShouldNotifyOutsideThenDestination() {
        final RecordingHost host = new RecordingHost();
        final BoardDragAndDrop dnd = new BoardDragAndDrop(host);

        final boolean completed = dnd.dropOnPoint(DESTINATION_POINT, BoardDragAndDrop.OUTSIDE);

        assertTrue(completed);
        assertEquals(List.of("outside", "dest:" + DESTINATION_POINT), host.calls);
    }

    @Test
    void dropOnPointWithInvalidPayloadShouldDoNothing() {
        final RecordingHost host = new RecordingHost();
        final BoardDragAndDrop dnd = new BoardDragAndDrop(host);

        assertFalse(dnd.dropOnPoint(DESTINATION_POINT, null));
        assertFalse(dnd.dropOnPoint(DESTINATION_POINT, "SCONOSCIUTO"));
        assertTrue(host.calls.isEmpty());
    }

    @Test
    void dropOnBearOffFromPointShouldNotifySourceThenBearOff() {
        final RecordingHost host = new RecordingHost();
        final BoardDragAndDrop dnd = new BoardDragAndDrop(host);

        final boolean completed = dnd.dropOnBearOff(BoardDragAndDrop.pointPayload(SOURCE_POINT));

        assertTrue(completed);
        assertEquals(List.of("source:" + SOURCE_POINT, "bearoff"), host.calls);
    }

    @Test
    void dropOnBearOffWithNonPointPayloadShouldDoNothing() {
        final RecordingHost host = new RecordingHost();
        final BoardDragAndDrop dnd = new BoardDragAndDrop(host);

        assertFalse(dnd.dropOnBearOff(BoardDragAndDrop.BAR));
        assertFalse(dnd.dropOnBearOff(null));
        assertTrue(host.calls.isEmpty());
    }

    @Test
    void movePayloadShouldAcceptPointBarOutsideOnly() {
        assertTrue(BoardDragAndDrop.isMovePayload(BoardDragAndDrop.pointPayload(SOURCE_POINT)));
        assertTrue(BoardDragAndDrop.isMovePayload(BoardDragAndDrop.BAR));
        assertTrue(BoardDragAndDrop.isMovePayload(BoardDragAndDrop.OUTSIDE));
        assertFalse(BoardDragAndDrop.isMovePayload("SCONOSCIUTO"));
        assertFalse(BoardDragAndDrop.isMovePayload(null));
    }

    @Test
    void bearOffPayloadShouldAcceptOnlyPoints() {
        assertTrue(BoardDragAndDrop.isBearOffPayload(BoardDragAndDrop.pointPayload(SOURCE_POINT)));
        assertFalse(BoardDragAndDrop.isBearOffPayload(BoardDragAndDrop.BAR));
        assertFalse(BoardDragAndDrop.isBearOffPayload(BoardDragAndDrop.OUTSIDE));
        assertFalse(BoardDragAndDrop.isBearOffPayload(null));
    }

    @Test
    void pointPayloadShouldRoundTrip() {
        assertEquals(SOURCE_POINT, BoardDragAndDrop.parsePointPayload(BoardDragAndDrop.pointPayload(SOURCE_POINT)));
    }
}
