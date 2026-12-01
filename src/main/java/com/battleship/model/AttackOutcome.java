package com.battleship.model;

/**
 * Immutable result object returned after executing an attack on a board.
 */
public final class AttackOutcome {

    private final Coordinate coordinate;
    private final AttackResult result;
    private final Ship sunkShip;
    private final boolean fleetDestroyed;

    public AttackOutcome(Coordinate coordinate, AttackResult result, Ship sunkShip, boolean fleetDestroyed) {
        this.coordinate = coordinate;
        this.result = result;
        this.sunkShip = sunkShip;
        this.fleetDestroyed = fleetDestroyed;
    }

    public Coordinate getCoordinate() {
        return coordinate;
    }

    public AttackResult getResult() {
        return result;
    }

    public boolean isHit() {
        return result == AttackResult.HIT || result == AttackResult.SUNK;
    }

    public boolean isSunk() {
        return result == AttackResult.SUNK;
    }

    public Ship getSunkShip() {
        return sunkShip;
    }

    public boolean isFleetDestroyed() {
        return fleetDestroyed;
    }
}
