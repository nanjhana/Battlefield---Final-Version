package com.battleship.strategy;

import com.battleship.model.AttackOutcome;
import com.battleship.model.Board;
import com.battleship.model.Coordinate;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Easy AI strategy: selects uniformly at random among all unattacked cells.
 */
public class EasyAttackStrategy implements AttackStrategy {

    private final Random random;

    public EasyAttackStrategy() {
        this(new Random());
    }

    public EasyAttackStrategy(Random random) {
        this.random = random;
    }

    @Override
    public Coordinate selectTarget(Board opponentBoard, Set<Coordinate> attackHistory) {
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
        // Easy AI does not adapt based on previous outcomes.
    }

    @Override
    public void reset() {
        // Stateless strategy.
    }

    @Override
    public String getStrategyName() {
        return "Easy (Random Strike)";
    }
}
