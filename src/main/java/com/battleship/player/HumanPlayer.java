package com.battleship.player;

import com.battleship.model.Board;
import com.battleship.model.Coordinate;

/**
 * Human player whose attack coordinate is supplied by GUI interaction.
 */
public class HumanPlayer extends Player {

    private Coordinate pendingTarget;

    public HumanPlayer(String name) {
        super(name);
    }

    public void setPendingTarget(Coordinate pendingTarget) {
        this.pendingTarget = pendingTarget;
    }

    public Coordinate getPendingTarget() {
        return pendingTarget;
    }

    @Override
    public Coordinate decideAttack(Board opponentBoard) {
        if (pendingTarget == null) {
            throw new IllegalStateException("No target coordinate selected by human player.");
        }
        Coordinate selected = pendingTarget;
        pendingTarget = null;
        return selected;
    }

    @Override
    public void resetForNewGame() {
        super.resetForNewGame();
        pendingTarget = null;
    }
}
