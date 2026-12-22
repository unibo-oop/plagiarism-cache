package it.unibo.tevla.model.board;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Collezione immutabile dei 24 punti che compongono il tavoliere.
 */
public final class Board {

    public static final int POINT_COUNT = 24;

    private final List<Point> points;

    public Board() {
        final List<Point> createdPoints = new ArrayList<>();
        for (int identifier = Point.FIRST_IDENTIFIER; identifier <= Point.LAST_IDENTIFIER; identifier++) {
            createdPoints.add(new Point(identifier));
        }
        points = List.copyOf(createdPoints);
    }

    public List<Point> getPoints() {
        return Collections.unmodifiableList(new ArrayList<>(points));
    }

    /**
     * Recupera un punto del tavoliere tramite identificativo.
     *
     * @param identifier numero del punto, da 1 a 24
     * @return il punto corrispondente
     * @throws IllegalArgumentException se l'identificativo non appartiene al tavoliere
     */
    public Point getPoint(final int identifier) {
        Point.validateIdentifier(identifier);
        final int pointIndex = identifier - Point.FIRST_IDENTIFIER;
        return points.get(pointIndex);
    }

    @Override
    public String toString() {
        return "Board{points=" + points + "}";
    }
}
