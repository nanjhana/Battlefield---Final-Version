package com.battleship.model;

import com.battleship.exception.AlreadyAttackedException;

/**
 * Represents a single cell on the 10x10 naval board.
 */
public class Cell {

    private final Coordinate coordinate;
    private CellState state;
    private Ship ship;

    public Cell(Coordinate coordinate) {
        this.coordinate = coordinate;
        this.state = CellState.EMPTY;
        this.ship = null;
    }

    public void setState(CellState state) {
    this.state = state;
    }
    
    public Coordinate getCoordinate() {
        return coordinate;
    }

    public CellState getState() {
        return state;
    }

    public Ship getShip() {
        return ship;
    }

    public boolean hasShip() {
        return ship != null;
    }

    public boolean isAttacked() {
        return state == CellState.HIT || state == CellState.MISS;
    }

    public void assignShip(Ship ship) {
        this.ship = ship;
        this.state = CellState.SHIP;
    }

    public void clearShip() {
        this.ship = null;
        this.state = CellState.EMPTY;
    }

    /**
     * Applies an attack to this cell, updating its state and ship hit tracking.
     */
    public AttackResult receiveAttack() throws AlreadyAttackedException {
        if (isAttacked()) {
            throw new AlreadyAttackedException(
                    "Coordinate " + coordinate.toNotation() + " has already been attacked."
            );
        }
        if (hasShip()) {
            state = CellState.HIT;
            ship.recordHit(coordinate);
            return ship.isSunk() ? AttackResult.SUNK : AttackResult.HIT;
        }
        state = CellState.MISS;
        return AttackResult.MISS;
    }
}
