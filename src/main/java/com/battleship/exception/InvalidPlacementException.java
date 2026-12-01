package com.battleship.exception;

/**
 * Thrown when a ship cannot be placed at the requested board coordinates
 * due to out-of-bounds placement, overlapping ships, or duplicate ship types.
 */
public class InvalidPlacementException extends Exception {

    public InvalidPlacementException(String message) {
        super(message);
    }

    public InvalidPlacementException(String message, Throwable cause) {
        super(message, cause);
    }
}
