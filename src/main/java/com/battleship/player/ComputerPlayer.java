package com.battleship.player;

import com.battleship.exception.InvalidPlacementException;
import com.battleship.model.AttackOutcome;
import com.battleship.model.Board;
import com.battleship.model.Coordinate;
import com.battleship.model.Difficulty;
import com.battleship.strategy.AttackStrategy;
import com.battleship.strategy.EasyAttackStrategy;
import com.battleship.strategy.HardAttackStrategy;
import com.battleship.strategy.MediumAttackStrategy;
import com.battleship.strategy.RandomShipPlacementStrategy;
import com.battleship.strategy.ShipPlacementStrategy;

/**
 * AI-controlled computer opponent delegating placement and targeting to Strategy objects.
 */
public class ComputerPlayer extends Player {

    private Difficulty difficulty;
    private AttackStrategy attackStrategy;
    private final ShipPlacementStrategy placementStrategy;

    public ComputerPlayer(String name, Difficulty difficulty) {
        this(name, difficulty, createStrategyForDifficulty(difficulty), new RandomShipPlacementStrategy());
    }

    public ComputerPlayer(
            String name,
            Difficulty difficulty,
            AttackStrategy attackStrategy,
            ShipPlacementStrategy placementStrategy
    ) {
        super(name);
        this.difficulty = difficulty;
        this.attackStrategy = attackStrategy;
        this.placementStrategy = placementStrategy;
    }

    public static AttackStrategy createStrategyForDifficulty(Difficulty difficulty) {
        return switch (difficulty) {
            case EASY -> new EasyAttackStrategy();
            case MEDIUM -> new MediumAttackStrategy();
            case HARD -> new HardAttackStrategy();
        };
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
        this.attackStrategy = createStrategyForDifficulty(difficulty);
    }

    public AttackStrategy getAttackStrategy() {
        return attackStrategy;
    }

    public void deployFleetRandomly() throws InvalidPlacementException {
        placementStrategy.placeFleet(getBoard());
    }

    @Override
    public Coordinate decideAttack(Board opponentBoard) {
        return attackStrategy.selectTarget(opponentBoard, getAttackHistory());
    }

    @Override
    protected void onAttackResolved(Coordinate target, AttackOutcome outcome) {
        attackStrategy.onAttackOutcome(target, outcome);
    }

    @Override
    public void resetForNewGame() {
        super.resetForNewGame();
        attackStrategy.reset();
    }
}
