package it.unibo.tevla.persistence;

import it.unibo.tevla.model.board.Point;
import it.unibo.tevla.model.dice.Roll;
import it.unibo.tevla.model.game.GameMode;
import it.unibo.tevla.model.game.GameSession;
import it.unibo.tevla.model.game.GameState;
import it.unibo.tevla.model.move.Move;
import it.unibo.tevla.model.move.MoveDirection;
import it.unibo.tevla.model.player.CheckerLocation;
import it.unibo.tevla.model.player.Player;
import it.unibo.tevla.model.player.PlayerColor;
import it.unibo.tevla.model.turn.RecordedTurnAction;
import it.unibo.tevla.model.turn.RecordedTurnSnapshot;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Repository JSON minimale per salvare e ripristinare una {@link GameSession}.
 */
public final class JsonGameSaveRepository implements GameSaveRepository {

    private static final Path DEFAULT_SAVE_FILE =
        Paths.get(System.getProperty("user.home"), ".tevla", "savegame.json");

    private final Path saveFile;

    public JsonGameSaveRepository() {
        this(DEFAULT_SAVE_FILE);
    }

    public JsonGameSaveRepository(final Path saveFile) {
        this.saveFile = Objects.requireNonNull(saveFile, "Il percorso di salvataggio non puo' essere nullo.");
    }

    @Override
    public boolean save(final GameSession session) {
        final GameSession checkedSession =
            Objects.requireNonNull(session, "La sessione da salvare non puo' essere nulla.");
        final Map<String, Object> root = new LinkedHashMap<>();
        root.put("mode", checkedSession.getMode().name());
        final Optional<RecordedTurnSnapshot> activeTurn = checkedSession.getActiveTurnSnapshot();
        if (activeTurn.isPresent()) {
            root.put("activeTurn", writeRecordedTurn(activeTurn.get()));
            root.put("stableState", null);
        } else {
            root.put("activeTurn", null);
            root.put("stableState", writeState(checkedSession.getCurrentState()));
        }
        try {
            if (saveFile.getParent() != null) {
                Files.createDirectories(saveFile.getParent());
            }
            Files.writeString(saveFile, Json.write(root), StandardCharsets.UTF_8);
            return true;
        } catch (final IOException | RuntimeException failure) {
            return false;
        }
    }

    @Override
    public Optional<GameSession> load() {
        if (!savedGameExists()) {
            return Optional.empty();
        }
        try {
            final Map<?, ?> root = asMap(Json.parse(Files.readString(saveFile, StandardCharsets.UTF_8)));
            final GameMode mode = GameMode.valueOf((String) root.get("mode"));
            final Object activeTurn = root.get("activeTurn");
            final GameSession session = activeTurn == null
                ? GameSession.restoreStable(mode, readState(asMap(root.get("stableState"))))
                : GameSession.restoreActiveTurn(mode, readRecordedTurn(asMap(activeTurn)));
            validateBoardConsistency(session.getCurrentState());
            return Optional.of(session);
        } catch (final IOException | RuntimeException failure) {
            return Optional.empty();
        }
    }

    @Override
    public boolean savedGameExists() {
        return Files.isRegularFile(saveFile);
    }

    private static Map<String, Object> writeRecordedTurn(final RecordedTurnSnapshot snapshot) {
        final Map<String, Object> map = new LinkedHashMap<>();
        map.put("turnStartState", writeState(snapshot.getTurnStartState()));
        map.put("roll", writeRoll(snapshot.getRoll()));
        final List<Object> actions = new ArrayList<>();
        for (final RecordedTurnAction action : snapshot.getActions()) {
            actions.add(writeAction(action));
        }
        map.put("actions", actions);
        return map;
    }

    private static RecordedTurnSnapshot readRecordedTurn(final Map<?, ?> map) {
        final List<RecordedTurnAction> actions = new ArrayList<>();
        for (final Object action : (List<?>) map.get("actions")) {
            actions.add(readAction(asMap(action)));
        }
        return new RecordedTurnSnapshot(
            readState(asMap(map.get("turnStartState"))),
            readRoll((List<?>) map.get("roll")),
            actions
        );
    }

    private static Map<String, Object> writeAction(final RecordedTurnAction action) {
        final Map<String, Object> map = new LinkedHashMap<>();
        map.put("kind", action.getKind().name());
        if (RecordedTurnAction.Kind.MOVE.equals(action.getKind())) {
            map.put("move", writeMove(action.getMove()));
        } else {
            map.put("dieValue", action.getDieValue());
        }
        return map;
    }

    private static RecordedTurnAction readAction(final Map<?, ?> map) {
        final RecordedTurnAction.Kind kind = RecordedTurnAction.Kind.valueOf((String) map.get("kind"));
        return switch (kind) {
            case MOVE -> RecordedTurnAction.move(readMove(asMap(map.get("move"))));
            case DECLARE_BACKWARD_DOUBLE -> RecordedTurnAction.declareBackwardDouble(asInt(map.get("dieValue")));
        };
    }

    private static Map<String, Object> writeMove(final Move move) {
        final Map<String, Object> map = new LinkedHashMap<>();
        map.put("playerColor", move.getPlayerColor().name());
        map.put("source", writeLocation(move.getSource()));
        map.put("destination", writeLocation(move.getDestination()));
        map.put("dieValue", move.getDieValue());
        map.put("direction", move.getDirection().name());
        return map;
    }

    private static Move readMove(final Map<?, ?> map) {
        return new Move(
            PlayerColor.valueOf((String) map.get("playerColor")),
            readLocation((List<?>) map.get("source")),
            readLocation((List<?>) map.get("destination")),
            asInt(map.get("dieValue")),
            MoveDirection.valueOf((String) map.get("direction"))
        );
    }

    private static Map<String, Object> writeState(final GameState state) {
        final Map<String, Object> map = new LinkedHashMap<>();
        map.put("currentPlayer", state.getCurrentPlayer().name());
        map.put("phase", state.getPhase().name());
        map.put("movesRemaining", state.getMovesRemaining());
        map.put("roll", state.getCurrentRoll() == null ? null : writeRoll(state.getCurrentRoll()));
        map.put("winner", state.getWinner() == null ? null : state.getWinner().name());
        map.put("white", writeCheckers(state.getWhitePlayer()));
        map.put("black", writeCheckers(state.getBlackPlayer()));
        return map;
    }

    private static GameState readState(final Map<?, ?> map) {
        final Object roll = map.get("roll");
        final String winnerName = (String) map.get("winner");
        return new GameState(
            readPlayer(PlayerColor.WHITE, (List<?>) map.get("white")),
            readPlayer(PlayerColor.BLACK, (List<?>) map.get("black")),
            PlayerColor.valueOf((String) map.get("currentPlayer")),
            it.unibo.tevla.model.game.GamePhase.valueOf((String) map.get("phase")),
            roll == null ? null : readRoll((List<?>) roll),
            asInt(map.get("movesRemaining")),
            winnerName == null ? null : PlayerColor.valueOf(winnerName)
        );
    }

    private static List<Object> writeCheckers(final Player player) {
        final List<Object> checkers = new ArrayList<>();
        for (final CheckerLocation location : player.getCheckerLocations()) {
            checkers.add(writeLocation(location));
        }
        return checkers;
    }

    private static Player readPlayer(final PlayerColor color, final List<?> checkers) {
        final List<CheckerLocation> locations = new ArrayList<>();
        for (final Object checker : checkers) {
            locations.add(readLocation((List<?>) checker));
        }
        return new Player(color, locations);
    }

    private static List<Object> writeLocation(final CheckerLocation location) {
        final int point = location.isOnPoint() ? location.getPointIdentifier() : 0;
        return List.of(location.getKind().name(), point);
    }

    private static CheckerLocation readLocation(final List<?> location) {
        final CheckerLocation.Kind kind = CheckerLocation.Kind.valueOf((String) location.get(0));
        final int point = asInt(location.get(1));
        return switch (kind) {
            case POINT -> CheckerLocation.onPoint(point);
            case OUTSIDE_BOARD -> CheckerLocation.outsideBoard();
            case BAR -> CheckerLocation.onBar();
            case BORNE_OFF -> CheckerLocation.borneOff();
        };
    }

    private static List<Object> writeRoll(final Roll roll) {
        return List.of(roll.getFirstValue(), roll.getSecondValue());
    }

    private static Roll readRoll(final List<?> roll) {
        return new Roll(asInt(roll.get(0)), asInt(roll.get(1)));
    }

    private static void validateBoardConsistency(final GameState state) {
        for (int point = Point.FIRST_IDENTIFIER; point <= Point.LAST_IDENTIFIER; point++) {
            final boolean whitePresent = state.getWhitePlayer().countCheckersOnPoint(point) > 0;
            final boolean blackPresent = state.getBlackPlayer().countCheckersOnPoint(point) > 0;
            if (whitePresent && blackPresent) {
                throw new IllegalArgumentException("Un punto non puo' contenere pedine di entrambi i giocatori.");
            }
        }
    }

    private static int asInt(final Object value) {
        return ((Number) value).intValue();
    }

    private static Map<?, ?> asMap(final Object value) {
        return (Map<?, ?>) value;
    }

    /**
     * Codec JSON minimale per strutture composte da oggetti, array, stringhe, numeri e null.
     */
    private static final class Json {

        private final String source;
        private int position;

        private Json(final String source) {
            this.source = source;
        }

        static String write(final Object value) {
            final StringBuilder builder = new StringBuilder();
            writeValue(builder, value);
            return builder.toString();
        }

        static Object parse(final String text) {
            final Json reader = new Json(text);
            reader.skipWhitespace();
            final Object value = reader.readValue();
            reader.skipWhitespace();
            return value;
        }

        private static void writeValue(final StringBuilder builder, final Object value) {
            switch (value) {
                case null -> builder.append("null");
                case String text -> writeString(builder, text);
                case Boolean flag -> builder.append(flag);
                case Number number -> builder.append(number);
                case Map<?, ?> object -> writeObject(builder, object);
                case List<?> array -> writeArray(builder, array);
                default -> throw new IllegalArgumentException("Tipo JSON non supportato: " + value.getClass());
            }
        }

        private static void writeObject(final StringBuilder builder, final Map<?, ?> object) {
            builder.append('{');
            boolean first = true;
            for (final Map.Entry<?, ?> entry : object.entrySet()) {
                if (!first) {
                    builder.append(',');
                }
                first = false;
                writeString(builder, String.valueOf(entry.getKey()));
                builder.append(':');
                writeValue(builder, entry.getValue());
            }
            builder.append('}');
        }

        private static void writeArray(final StringBuilder builder, final List<?> array) {
            builder.append('[');
            for (int index = 0; index < array.size(); index++) {
                if (index > 0) {
                    builder.append(',');
                }
                writeValue(builder, array.get(index));
            }
            builder.append(']');
        }

        private static void writeString(final StringBuilder builder, final String text) {
            builder.append('"');
            for (int index = 0; index < text.length(); index++) {
                final char current = text.charAt(index);
                switch (current) {
                    case '"' -> builder.append("\\\"");
                    case '\\' -> builder.append("\\\\");
                    case '\n' -> builder.append("\\n");
                    case '\r' -> builder.append("\\r");
                    case '\t' -> builder.append("\\t");
                    default -> builder.append(current);
                }
            }
            builder.append('"');
        }

        private Object readValue() {
            return switch (peek()) {
                case '{' -> readObject();
                case '[' -> readArray();
                case '"' -> readString();
                case 't', 'f' -> readBoolean();
                case 'n' -> readNull();
                default -> readNumber();
            };
        }

        private Map<String, Object> readObject() {
            expect('{');
            final Map<String, Object> object = new LinkedHashMap<>();
            skipWhitespace();
            if (peek() == '}') {
                position++;
                return object;
            }
            while (true) {
                skipWhitespace();
                final String key = readString();
                skipWhitespace();
                expect(':');
                skipWhitespace();
                object.put(key, readValue());
                skipWhitespace();
                final char separator = next();
                if (separator == '}') {
                    return object;
                }
                if (separator != ',') {
                    throw error("Atteso ',' o '}'");
                }
            }
        }

        private List<Object> readArray() {
            expect('[');
            final List<Object> array = new ArrayList<>();
            skipWhitespace();
            if (peek() == ']') {
                position++;
                return array;
            }
            while (true) {
                skipWhitespace();
                array.add(readValue());
                skipWhitespace();
                final char separator = next();
                if (separator == ']') {
                    return array;
                }
                if (separator != ',') {
                    throw error("Atteso ',' o ']'");
                }
            }
        }

        private String readString() {
            expect('"');
            final StringBuilder builder = new StringBuilder();
            while (true) {
                final char current = next();
                if (current == '"') {
                    return builder.toString();
                }
                if (current == '\\') {
                    builder.append(readEscape());
                } else {
                    builder.append(current);
                }
            }
        }

        private char readEscape() {
            final char escaped = next();
            return switch (escaped) {
                case '"' -> '"';
                case '\\' -> '\\';
                case '/' -> '/';
                case 'n' -> '\n';
                case 'r' -> '\r';
                case 't' -> '\t';
                case 'b' -> '\b';
                case 'f' -> '\f';
                case 'u' -> readUnicodeEscape();
                default -> throw error("Sequenza di escape non valida");
            };
        }

        private char readUnicodeEscape() {
            final char value = (char) Integer.parseInt(source.substring(position, position + 4), 16);
            position += 4;
            return value;
        }

        private Boolean readBoolean() {
            if (source.startsWith("true", position)) {
                position += "true".length();
                return Boolean.TRUE;
            }
            if (source.startsWith("false", position)) {
                position += "false".length();
                return Boolean.FALSE;
            }
            throw error("Booleano non valido");
        }

        private Object readNull() {
            if (source.startsWith("null", position)) {
                position += "null".length();
                return null;
            }
            throw error("Letterale nullo non valido");
        }

        private Number readNumber() {
            final int start = position;
            while (position < source.length() && isNumberChar(source.charAt(position))) {
                position++;
            }
            final String literal = source.substring(start, position);
            if (literal.indexOf('.') >= 0 || literal.indexOf('e') >= 0 || literal.indexOf('E') >= 0) {
                return Double.parseDouble(literal);
            }
            return Long.parseLong(literal);
        }

        private static boolean isNumberChar(final char current) {
            return current == '-' || current == '+' || current == '.'
                || current == 'e' || current == 'E' || (current >= '0' && current <= '9');
        }

        private void skipWhitespace() {
            while (position < source.length() && Character.isWhitespace(source.charAt(position))) {
                position++;
            }
        }

        private char peek() {
            if (position >= source.length()) {
                throw error("Fine input inattesa");
            }
            return source.charAt(position);
        }

        private char next() {
            final char current = peek();
            position++;
            return current;
        }

        private void expect(final char expected) {
            if (next() != expected) {
                throw error("Atteso '" + expected + "'");
            }
        }

        private IllegalArgumentException error(final String message) {
            return new IllegalArgumentException("JSON non valido: " + message + " (posizione " + position + ")");
        }
    }
}
