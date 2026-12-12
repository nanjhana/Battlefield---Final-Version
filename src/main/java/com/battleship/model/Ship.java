package com.battleship.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Represents a naval vessel occupying a contiguous sequence of coordinates.
 */
public class Ship {

    private final ShipType type;
    private final List<Coordinate> coordinates;
    private final Set<Coordinate> hitCoordinates;
    private Orientation orientation;

    public Ship(ShipType type) {
        this.type = type;
        this.coordinates = new ArrayList<>();
        this.hitCoordinates = new HashSet<>();
        this.orientation = Orientation.HORIZONTAL;
    }

    private boolean forceSunk = false;

    public ShipType getType() {
        return type;
    }

    public String getName() {
        return type.getDisplayName();
    }

    public int getSize() {
        return type.getSize();
    }

    public Orientation getOrientation() {
        return orientation;
    }

    public void place(List<Coordinate> assignedCoordinates, Orientation orientation) {
        if (assignedCoordinates == null || assignedCoordinates.size() != type.getSize()) {
            throw new IllegalArgumentException(
                    "Ship " + type.getDisplayName() + " requires exactly " + type.getSize() + " coordinates."
            );
        }
        this.coordinates.clear();
        this.coordinates.addAll(assignedCoordinates);
        this.hitCoordinates.clear();
        this.orientation = orientation;
    }

    public boolean isPlaced() {
        return coordinates.size() == type.getSize();
    }

    public List<Coordinate> getCoordinates() {
        return Collections.unmodifiableList(coordinates);
    }

    public boolean occupies(Coordinate coordinate) {
        return coordinates.contains(coordinate);
    }

    /**
     * Records a hit if the coordinate belongs to this ship.
     */
    public boolean recordHit(Coordinate coordinate) {
        if (!occupies(coordinate)) {
            return false;
        }
        hitCoordinates.add(coordinate);
        return true;
    }

    public boolean isHitAt(Coordinate coordinate) {
        return hitCoordinates.contains(coordinate);
    }

    public int getHitCount() {
        return hitCoordinates.size();
    }

    public int getRemainingHealth() {
        return Math.max(0, type.getSize() - hitCoordinates.size());
    }

    public void markAsSunk() {
        this.forceSunk = true;
    }

    public boolean isSunk() {
        return forceSunk || (isPlaced() && hitCoordinates.size() >= type.getSize());
    }

    public void reset() {
        coordinates.clear();
        hitCoordinates.clear();
        forceSunk = false;
    }
}
