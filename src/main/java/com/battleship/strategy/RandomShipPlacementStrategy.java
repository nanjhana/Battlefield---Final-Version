package com.battleship.strategy;

import com.battleship.exception.InvalidPlacementException;
import com.battleship.model.Board;
import com.battleship.model.Coordinate;
import com.battleship.model.Orientation;
import com.battleship.model.ShipType;

import java.util.Random;

/**
 * Randomly places all five ships onto a board without overlaps or boundary violations.
 */
public class RandomShipPlacementStrategy implements ShipPlacementStrategy {

    private static final int MAX_ATTEMPTS_PER_SHIP = 500;
    private final Random random;

    public RandomShipPlacementStrategy() {
        this(new Random());
    }

    public RandomShipPlacementStrategy(Random random) {
        this.random = random;
    }

    @Override
    public void placeFleet(Board board) throws InvalidPlacementException {
        board.reset();
        for (ShipType shipType : ShipType.values()) {
            boolean placed = false;
            for (int attempt = 0; attempt < MAX_ATTEMPTS_PER_SHIP; attempt++) {
                Orientation orientation = random.nextBoolean()
                        ? Orientation.HORIZONTAL
                        : Orientation.VERTICAL;
                int row = random.nextInt(Board.SIZE);
                int col = random.nextInt(Board.SIZE);
                Coordinate origin = new Coordinate(row, col);

                if (board.canPlaceShip(shipType, origin, orientation)) {
                    board.placeShip(shipType, origin, orientation);
                    placed = true;
                    break;
                }
            }

            if (!placed) {
                placed = placeDeterministicallyFallback(board, shipType);
            }

            if (!placed) {
                throw new InvalidPlacementException(
                        "Unable to find a valid random placement for " + shipType.getDisplayName()
                );
            }
        }
    }

    private boolean placeDeterministicallyFallback(Board board, ShipType shipType)
            throws InvalidPlacementException {
        for (Orientation orientation : Orientation.values()) {
            for (int row = 0; row < Board.SIZE; row++) {
                for (int col = 0; col < Board.SIZE; col++) {
                    Coordinate origin = new Coordinate(row, col);
                    if (board.canPlaceShip(shipType, origin, orientation)) {
                        board.placeShip(shipType, origin, orientation);
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
