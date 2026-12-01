package com.battleship.strategy;

import com.battleship.model.AttackOutcome;
import com.battleship.model.AttackResult;
import com.battleship.model.Board;
import com.battleship.model.Coordinate;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Medium AI strategy: uses Hunt-and-Target logic, queuing orthogonal neighbors
 * around confirmed hits until the targeted ship sinks.
 */
public class MediumAttackStrategy implements AttackStrategy {

    private static final int[][] CARDINAL_OFFSETS = {
            {-1, 0}, {1, 0}, {0, -1}, {0, 1}
    };

    private final Random random;
    private final Deque<Coordinate> targetQueue;
    private final Set<Coordinate> queuedCoordinates;
    private final List<Coordinate> unresolvedHits;

    public MediumAttackStrategy() {
        this(new Random());
    }

    public MediumAttackStrategy(Random random) {
        this.random = random;
        this.targetQueue = new ArrayDeque<>();
        this.queuedCoordinates = new HashSet<>();
        this.unresolvedHits = new ArrayList<>();
    }

    @Override
    public Coordinate selectTarget(Board opponentBoard, Set<Coordinate> attackHistory) {
        while (!targetQueue.isEmpty()) {
            Coordinate candidate = targetQueue.pollFirst();
            queuedCoordinates.remove(candidate);
            if (!attackHistory.contains(candidate) && !opponentBoard.getCell(candidate).isAttacked()) {
                return candidate;
            }
        }

        List<Coordinate> available = new ArrayList<>();
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                Coordinate candidate = new Coordinate(row, col);
                if (!attackHistory.contains(candidate) && !opponentBoard.getCell(candidate).isAttacked()) {
                    available.add(candidate);
                }
            }
        }
        if (available.isEmpty()) {
            throw new IllegalStateException("No remaining unattacked coordinates on board.");
        }
        return available.get(random.nextInt(available.size()));
    }

    @Override
    public void onAttackOutcome(Coordinate target, AttackOutcome outcome) {
        if (outcome.getResult() == AttackResult.HIT) {
            unresolvedHits.add(target);
            enqueueAdjacent(target);
        } else if (outcome.getResult() == AttackResult.SUNK) {
            if (outcome.getSunkShip() != null) {
                unresolvedHits.removeAll(outcome.getSunkShip().getCoordinates());
            } else {
                unresolvedHits.remove(target);
            }
            targetQueue.clear();
            queuedCoordinates.clear();
            for (Coordinate remainingHit : unresolvedHits) {
                enqueueAdjacent(remainingHit);
            }
        }
    }

    private void enqueueAdjacent(Coordinate center) {
        List<Coordinate> neighbors = new ArrayList<>(4);
        for (int[] offset : CARDINAL_OFFSETS) {
            int nextRow = center.getRow() + offset[0];
            int nextCol = center.getCol() + offset[1];
            if (Coordinate.isValid(nextRow, nextCol)) {
                neighbors.add(new Coordinate(nextRow, nextCol));
            }
        }
        Collections.shuffle(neighbors, random);
        for (Coordinate neighbor : neighbors) {
            if (!queuedCoordinates.contains(neighbor)) {
                targetQueue.addLast(neighbor);
                queuedCoordinates.add(neighbor);
            }
        }
    }

    @Override
    public void reset() {
        targetQueue.clear();
        queuedCoordinates.clear();
        unresolvedHits.clear();
    }

    @Override
    public String getStrategyName() {
        return "Medium (Hunt & Target)";
    }
}
