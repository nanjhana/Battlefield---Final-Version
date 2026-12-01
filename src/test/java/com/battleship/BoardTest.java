package com.battleship;

import com.battleship.exception.AlreadyAttackedException;
import com.battleship.exception.InvalidPlacementException;
import com.battleship.model.AttackOutcome;
import com.battleship.model.AttackResult;
import com.battleship.model.Board;
import com.battleship.model.CellState;
import com.battleship.model.Coordinate;
import com.battleship.model.Orientation;
import com.battleship.model.Ship;
import com.battleship.model.ShipType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardTest {

    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }

    @Test
    void validShipPlacementAssignsCellsCorrectly() throws InvalidPlacementException {
        board.placeShip(ShipType.CARRIER, new Coordinate(0, 0), Orientation.HORIZONTAL);
        board.placeShip(ShipType.DESTROYER, new Coordinate(2, 5), Orientation.VERTICAL);

        Ship carrier = board.getFleet().getShip(ShipType.CARRIER);
        assertTrue(carrier.isPlaced());
        assertEquals(5, carrier.getCoordinates().size());
        for (int col = 0; col < 5; col++) {
            assertEquals(CellState.SHIP, board.getCell(0, col).getState());
            assertEquals(carrier, board.getCell(0, col).getShip());
        }

        assertEquals(CellState.SHIP, board.getCell(2, 5).getState());
        assertEquals(CellState.SHIP, board.getCell(3, 5).getState());
    }

    @Test
    void invalidOutOfBoundsPlacementThrowsException() {
        assertThrows(
                InvalidPlacementException.class,
                () -> board.placeShip(ShipType.CARRIER, new Coordinate(0, 7), Orientation.HORIZONTAL)
        );
        assertThrows(
                InvalidPlacementException.class,
                () -> board.placeShip(ShipType.BATTLESHIP, new Coordinate(8, 2), Orientation.VERTICAL)
        );
    }

    @Test
    void overlappingShipPlacementThrowsException() throws InvalidPlacementException {
        board.placeShip(ShipType.BATTLESHIP, new Coordinate(3, 2), Orientation.HORIZONTAL);

        assertThrows(
                InvalidPlacementException.class,
                () -> board.placeShip(ShipType.CRUISER, new Coordinate(1, 4), Orientation.VERTICAL)
        );
    }

    @Test
    void duplicateShipPlacementThrowsException() throws InvalidPlacementException {
        board.placeShip(ShipType.DESTROYER, new Coordinate(0, 0), Orientation.HORIZONTAL);

        assertThrows(
                InvalidPlacementException.class,
                () -> board.placeShip(ShipType.DESTROYER, new Coordinate(4, 4), Orientation.VERTICAL)
        );
    }

    @Test
    void hitAndMissDetectionWorkAccurately() throws InvalidPlacementException, AlreadyAttackedException {
        board.placeShip(ShipType.CRUISER, new Coordinate(5, 5), Orientation.HORIZONTAL);

        AttackOutcome missOutcome = board.attack(new Coordinate(0, 0));
        assertEquals(AttackResult.MISS, missOutcome.getResult());
        assertFalse(missOutcome.isHit());
        assertEquals(CellState.MISS, board.getCell(0, 0).getState());

        AttackOutcome hitOutcome = board.attack(new Coordinate(5, 6));
        assertEquals(AttackResult.HIT, hitOutcome.getResult());
        assertTrue(hitOutcome.isHit());
        assertFalse(hitOutcome.isSunk());
        assertEquals(CellState.HIT, board.getCell(5, 6).getState());
    }

    @Test
    void repeatedAttackThrowsAlreadyAttackedException()
            throws InvalidPlacementException, AlreadyAttackedException {
        board.placeShip(ShipType.DESTROYER, new Coordinate(1, 1), Orientation.HORIZONTAL);
        Coordinate target = new Coordinate(1, 1);

        board.attack(target);
        assertThrows(AlreadyAttackedException.class, () -> board.attack(target));

        Coordinate emptyTarget = new Coordinate(9, 9);
        board.attack(emptyTarget);
        assertThrows(AlreadyAttackedException.class, () -> board.attack(emptyTarget));
    }

    @Test
    void shipSinkingUpdatesShipAndOutcome() throws InvalidPlacementException, AlreadyAttackedException {
        board.placeShip(ShipType.DESTROYER, new Coordinate(2, 2), Orientation.VERTICAL);

        AttackOutcome firstHit = board.attack(new Coordinate(2, 2));
        assertEquals(AttackResult.HIT, firstHit.getResult());
        assertFalse(board.getFleet().getShip(ShipType.DESTROYER).isSunk());

        AttackOutcome sinkHit = board.attack(new Coordinate(3, 2));
        assertEquals(AttackResult.SUNK, sinkHit.getResult());
        assertTrue(sinkHit.isSunk());
        assertNotNull(sinkHit.getSunkShip());
        assertEquals(ShipType.DESTROYER, sinkHit.getSunkShip().getType());
        assertTrue(board.getFleet().getShip(ShipType.DESTROYER).isSunk());
    }

    @Test
    void fleetDestructionDetectedOnlyWhenAllFiveShipsAreSunk()
            throws InvalidPlacementException, AlreadyAttackedException {
        board.placeShip(ShipType.CARRIER, new Coordinate(0, 0), Orientation.HORIZONTAL);
        board.placeShip(ShipType.BATTLESHIP, new Coordinate(1, 0), Orientation.HORIZONTAL);
        board.placeShip(ShipType.CRUISER, new Coordinate(2, 0), Orientation.HORIZONTAL);
        board.placeShip(ShipType.SUBMARINE, new Coordinate(3, 0), Orientation.HORIZONTAL);
        board.placeShip(ShipType.DESTROYER, new Coordinate(4, 0), Orientation.HORIZONTAL);

        assertTrue(board.isFleetReady());
        assertFalse(board.isAllShipsSunk());

        AttackOutcome lastOutcome = null;
        for (int row = 0; row < ShipType.values().length; row++) {
            int size = ShipType.values()[row].getSize();
            for (int col = 0; col < size; col++) {
                lastOutcome = board.attack(new Coordinate(row, col));
            }
        }

        assertNotNull(lastOutcome);
        assertTrue(lastOutcome.isFleetDestroyed());
        assertTrue(board.isAllShipsSunk());
        assertEquals(0, board.getFleet().getRemainingShipCount());
    }
}
