package com.battleship.player;

import com.battleship.exception.AlreadyAttackedException;
import com.battleship.model.AttackOutcome;
import com.battleship.model.Board;
import com.battleship.model.Coordinate;
import com.battleship.model.Fleet;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Abstract base class representing a Battleship player.
 * Demonstrates abstraction, encapsulation, inheritance, and composition.
 */
public abstract class Player {

    private final String name;
    private final Board board;
    private final Fleet fleet;
    private final Set<Coordinate> attackHistory;
    private int hits;
    private int misses;

    protected Player(String name) {
        this.name = name;
        this.board = new Board();
        this.fleet = this.board.getFleet();
        this.attackHistory = new HashSet<>();
        this.hits = 0;
        this.misses = 0;
    }

    public String getName() {
        return name;
    }

    public void recordRemoteShotResult(Coordinate target, boolean isHit) {
    attackHistory.add(target);
    if (isHit) {
        hits++;
    } else {
        misses++;
    }
    }
    public Board getBoard() {
        return board;
    }

    public Fleet getFleet() {
        return fleet;
    }

    public Set<Coordinate> getAttackHistory() {
        return Collections.unmodifiableSet(attackHistory);
    }

    public int getHits() {
        return hits;
    }

    public int getMisses() {
        return misses;
    }

    public int getTotalShots() {
        return hits + misses;
    }

    public double getAccuracyPercentage() {
        int total = getTotalShots();
        if (total == 0) {
            return 0.0;
        }
        return (hits * 100.0) / total;
    }

    public boolean hasLost() {
        return fleet.isAllSunk();
    }

    public boolean isFleetReady() {
        return fleet.isAllPlaced();
    }

    /**
     * Polymorphic decision method implemented differently by human and AI players.
     */
    public abstract Coordinate decideAttack(Board opponentBoard);

    /**
     * Executes an attack against the opponent using polymorphic target selection
     * or an explicit coordinate, updating statistics and attack history.
     */
    public AttackOutcome executeAttack(Player opponent) throws AlreadyAttackedException {
        Coordinate target = decideAttack(opponent.getBoard());
        return executeAttackAt(opponent, target);
    }

    public AttackOutcome executeAttackAt(Player opponent, Coordinate target)
            throws AlreadyAttackedException {
        if (attackHistory.contains(target)) {
            throw new AlreadyAttackedException(
                    name + " has already attacked coordinate " + target.toNotation() + "."
            );
        }

        AttackOutcome outcome = opponent.getBoard().attack(target);
        attackHistory.add(target);
        if (outcome.isHit()) {
            hits++;
        } else {
            misses++;
        }
        onAttackResolved(target, outcome);
        return outcome;
    }

    /**
     * Hook for subclasses to react after an attack outcome is resolved.
     */
    protected void onAttackResolved(Coordinate target, AttackOutcome outcome) {
        // Default no-op for human players.
    }

    public void resetForNewGame() {
        board.reset();
        attackHistory.clear();
        hits = 0;
        misses = 0;
    }
}
