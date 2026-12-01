package com.battleship.strategy;

import com.battleship.exception.InvalidPlacementException;
import com.battleship.model.Board;

/**
 * Strategy interface for placing a fleet of ships onto a 10x10 board.
 */
public interface ShipPlacementStrategy {

    void placeFleet(Board board) throws InvalidPlacementException;
}
