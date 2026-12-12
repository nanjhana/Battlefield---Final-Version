package com.battleship.model;

import com.battleship.exception.AlreadyAttackedException;
import com.battleship.exception.InvalidPlacementException;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a 10x10 Battleship game board composed of Cells and a Fleet.
 */
public class Board {

    public static final int SIZE = Coordinate.GRID_SIZE;

    private final Cell[][] grid;
    private final Fleet fleet;

    public Board() {
        this.grid = new Cell[SIZE][SIZE];
        this.fleet = new Fleet();
        initializeGrid();
    }

    private void initializeGrid() {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                grid[row][col] = new Cell(new Coordinate(row, col));
            }
        }
    }

    public void recordRemoteAttackOutcome(Coordinate target, AttackResult result, ShipType sunkShipType) {
    Cell cell = getCell(target); // or grid[target.getRow()][target.getCol()]
    if (result == AttackResult.MISS) {
        cell.setState(CellState.MISS);
    } else {
        // Both HIT and SUNK mark the cell as HIT
        cell.setState(CellState.HIT);
        if (result == AttackResult.SUNK && sunkShipType != null) {
            fleet.getShip(sunkShipType).markAsSunk();
            }
        }
    }

    public Cell getCell(int row, int col) {
        if (!Coordinate.isValid(row, col)) {
            throw new IllegalArgumentException("Invalid cell position: (" + row + ", " + col + ")");
        }
        return grid[row][col];
    }

    public Cell getCell(Coordinate coordinate) {
        return getCell(coordinate.getRow(), coordinate.getCol());
    }

    public Fleet getFleet() {
        return fleet;
    }

    /**
     * Computes the coordinates a ship would occupy starting at origin with given orientation.
     * Returns an empty list if any coordinate extends outside the 10x10 grid.
     */
    public List<Coordinate> computeCoordinates(ShipType shipType, Coordinate origin, Orientation orientation) {
        List<Coordinate> coords = new ArrayList<>(shipType.getSize());
        for (int i = 0; i < shipType.getSize(); i++) {
            int row = orientation == Orientation.VERTICAL ? origin.getRow() + i : origin.getRow();
            int col = orientation == Orientation.HORIZONTAL ? origin.getCol() + i : origin.getCol();
            if (!Coordinate.isValid(row, col)) {
                return List.of();
            }
            coords.add(new Coordinate(row, col));
        }
        return coords;
    }

    /**
     * Checks whether a ship of the specified type can be placed without going out of bounds or overlapping.
     */
    public boolean canPlaceShip(ShipType shipType, Coordinate origin, Orientation orientation) {
        Ship ship = fleet.getShip(shipType);
        if (ship == null) {
            return false;
        }
        List<Coordinate> targetCoords = computeCoordinates(shipType, origin, orientation);
        if (targetCoords.size() != shipType.getSize()) {
            return false;
        }
        for (Coordinate coord : targetCoords) {
            Cell cell = getCell(coord);
            if (cell.hasShip() && cell.getShip() != ship) {
                return false;
            }
        }
        return true;
    }

    /**
     * Places a ship onto the board after validating bounds, overlap, and duplicate placement.
     */
    public void placeShip(ShipType shipType, Coordinate origin, Orientation orientation)
            throws InvalidPlacementException {
        if (shipType == null || origin == null || orientation == null) {
            throw new InvalidPlacementException("Ship type, origin coordinate, and orientation must not be null.");
        }

        Ship ship = fleet.getShip(shipType);
        if (ship.isPlaced()) {
            throw new InvalidPlacementException(
                    shipType.getDisplayName() + " has already been placed on the board."
            );
        }

        List<Coordinate> targetCoords = computeCoordinates(shipType, origin, orientation);
        if (targetCoords.isEmpty()) {
            throw new InvalidPlacementException(
                    shipType.getDisplayName() + " extends outside the 10x10 grid from " + origin.toNotation() + "."
            );
        }

        for (Coordinate coord : targetCoords) {
            if (getCell(coord).hasShip()) {
                throw new InvalidPlacementException(
                        shipType.getDisplayName() + " overlaps with another ship at " + coord.toNotation() + "."
                );
            }
        }

        ship.place(targetCoords, orientation);
        for (Coordinate coord : targetCoords) {
            getCell(coord).assignShip(ship);
        }
    }

    /**
     * Removes a previously placed ship from the board, freeing its cells.
     */
    public void removeShip(ShipType shipType) {
        Ship ship = fleet.getShip(shipType);
        if (ship == null || !ship.isPlaced()) {
            return;
        }
        for (Coordinate coord : ship.getCoordinates()) {
            getCell(coord).clearShip();
        }
        ship.reset();
    }

    /**
     * Executes an attack at the target coordinate.
     */
    public AttackOutcome attack(Coordinate coordinate) throws AlreadyAttackedException {
        if (coordinate == null) {
            throw new IllegalArgumentException("Attack coordinate must not be null.");
        }
        Cell targetCell = getCell(coordinate);
        AttackResult result = targetCell.receiveAttack();
        Ship sunkShip = result == AttackResult.SUNK ? targetCell.getShip() : null;
        boolean fleetDestroyed = fleet.isAllSunk();
        return new AttackOutcome(coordinate, result, sunkShip, fleetDestroyed);
    }

    public boolean isFleetReady() {
        return fleet.isAllPlaced();
    }

    public boolean isAllShipsSunk() {
        return fleet.isAllSunk();
    }

    public void reset() {
        fleet.reset();
        initializeGrid();
    }
}
