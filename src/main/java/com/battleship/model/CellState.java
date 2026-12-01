package com.battleship.model;

/**
 * State of an individual cell on a player's board.
 */
public enum CellState {
    EMPTY,
    SHIP,
    HIT,
    MISS
}
