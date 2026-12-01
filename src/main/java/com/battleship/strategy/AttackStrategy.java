package com.battleship.strategy;

import com.battleship.model.AttackOutcome;
import com.battleship.model.Board;
import com.battleship.model.Coordinate;

import java.util.Set;

/**
 * Strategy interface for computer AI target selection on an opponent's board.
 */
public interface AttackStrategy {

    Coordinate selectTarget(Board opponentBoard, Set<Coordinate> attackHistory);

    void onAttackOutcome(Coordinate target, AttackOutcome outcome);

    void reset();

    String getStrategyName();
}
