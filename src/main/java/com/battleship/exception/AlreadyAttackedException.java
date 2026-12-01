package com.battleship.exception;

/**
 * Thrown when a player attempts to attack a board coordinate
 * that has already been targeted in the current game.
 */
public class AlreadyAttackedException extends Exception {

    public AlreadyAttackedException(String message) {
        super(message);
    }

    public AlreadyAttackedException(String message, Throwable cause) {
        super(message, cause);
    }
}
