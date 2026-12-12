package com.battleship.player;

import com.battleship.model.Board;
import com.battleship.model.Coordinate;

/**
 * Remote human opponent whose attack coordinates arrive over a network socket.
 */
public class NetworkPlayer extends Player {

    private Coordinate incomingTarget;
    private boolean fleetReady;
    private boolean allShipsSunk;

    public NetworkPlayer(String name) {
        super(name);
        this.fleetReady = false;
        this.allShipsSunk = false;
    }

    public void setIncomingTarget(Coordinate incomingTarget) {
        this.incomingTarget = incomingTarget;
    }

    public void setRemoteFleetReady(boolean fleetReady) {
        this.fleetReady = fleetReady;
    }

    @Override
    public boolean isFleetReady() {
        return fleetReady;
    }

    public void setAllShipsSunk(boolean allShipsSunk) {
        this.allShipsSunk = allShipsSunk;
    }

    @Override
    public boolean hasLost() {
        return allShipsSunk;
    }

    @Override
    public Coordinate decideAttack(Board opponentBoard) {
        if (incomingTarget == null) {
            throw new IllegalStateException("No incoming target received from network opponent.");
        }
        Coordinate selected = incomingTarget;
        incomingTarget = null;
        return selected;
    }

    @Override
    public void resetForNewGame() {
        super.resetForNewGame();
        incomingTarget = null;
        fleetReady = false;
        allShipsSunk = false;
    }
}