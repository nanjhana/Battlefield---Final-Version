package com.battleship.game;

import com.battleship.exception.AlreadyAttackedException;
import com.battleship.exception.InvalidPlacementException;
import com.battleship.model.AttackOutcome;
import com.battleship.model.Coordinate;
import com.battleship.model.Difficulty;
import com.battleship.model.Orientation;
import com.battleship.model.ShipType;
import com.battleship.player.ComputerPlayer;
import com.battleship.player.HumanPlayer;
import com.battleship.player.Player;
import com.battleship.strategy.RandomShipPlacementStrategy;
import com.battleship.strategy.ShipPlacementStrategy;

/**
 * Core Battleship game engine coordinating two Player instances, fleet setup,
 * turn transitions, win detection, and final score calculation.
 */
public class Game {

    private final Player humanPlayer;
    private final Player computerPlayer;
    private final ShipPlacementStrategy autoPlacementStrategy;

    private Difficulty difficulty;
    private GameState state;
    private boolean humanTurn;
    private Player winner;
    private String statusMessage;

    public Game() {
        this(Difficulty.MEDIUM);
    }

    public Game(Difficulty difficulty) {
        this.difficulty = difficulty;
        this.humanPlayer = new HumanPlayer("Admiral (You)");
        this.computerPlayer = new ComputerPlayer("Deep Strike AI", difficulty);
        this.autoPlacementStrategy = new RandomShipPlacementStrategy();
        this.state = GameState.HOME;
        this.humanTurn = true;
        this.winner = null;
        this.statusMessage = "Deploy your fleet to begin naval engagement.";
    }

    public Player getHumanPlayer() {
        return humanPlayer;
    }

    public HumanPlayer getHumanPlayerTyped() {
        return (HumanPlayer) humanPlayer;
    }

    public Player getComputerPlayer() {
        return computerPlayer;
    }

    public ComputerPlayer getComputerPlayerTyped() {
        return (ComputerPlayer) computerPlayer;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
        getComputerPlayerTyped().setDifficulty(difficulty);
    }

    public GameState getState() {
        return state;
    }

    public boolean isHumanTurn() {
        return humanTurn;
    }

    public Player getWinner() {
        return winner;
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    /**
     * Prepares a new match and moves to the fleet placement phase.
     */
    public void beginPlacementPhase() {
        humanPlayer.resetForNewGame();
        computerPlayer.resetForNewGame();
        winner = null;
        humanTurn = true;
        state = GameState.PLACEMENT;
        statusMessage = "Select a ship and click your grid to deploy your fleet.";
    }

    public void placePlayerShip(ShipType shipType, Coordinate origin, Orientation orientation)
            throws InvalidPlacementException {
        humanPlayer.getBoard().placeShip(shipType, origin, orientation);
        statusMessage = shipType.getDisplayName() + " deployed at " + origin.toNotation() + ".";
    }

    public void removePlayerShip(ShipType shipType) {
        humanPlayer.getBoard().removeShip(shipType);
        statusMessage = shipType.getDisplayName() + " removed from grid.";
    }

    public void autoPlacePlayerFleet() throws InvalidPlacementException {
        autoPlacementStrategy.placeFleet(humanPlayer.getBoard());
        statusMessage = "All 5 ships deployed automatically. Ready for battle!";
    }

    public void resetPlayerFleet() {
        humanPlayer.getBoard().reset();
        statusMessage = "Fleet cleared. Place your ships manually or choose Random.";
    }

    public boolean isPlayerFleetReady() {
        return humanPlayer.isFleetReady();
    }

    /**
     * Validates player fleet readiness, deploys computer ships, and starts combat.
     */
    public void startBattle() throws InvalidPlacementException {
        if (!humanPlayer.isFleetReady()) {
            throw new InvalidPlacementException("All 5 ships must be placed before starting the battle.");
        }
        getComputerPlayerTyped().deployFleetRandomly();
        winner = null;
        humanTurn = true;
        state = GameState.IN_PROGRESS;
        statusMessage = "Battle stations! Click any enemy grid sector to fire.";
    }

    /**
     * Executes the human player's shot via polymorphic Player reference.
     */
    public AttackOutcome performHumanAttack(Coordinate target) throws AlreadyAttackedException {
        ensureInProgressAndTurn(true);

        getHumanPlayerTyped().setPendingTarget(target);
        AttackOutcome outcome = humanPlayer.executeAttack(computerPlayer);

        if (outcome.isFleetDestroyed()) {
            winner = humanPlayer;
            state = GameState.GAME_OVER;
            statusMessage = "Direct hit! Enemy fleet annihilated — Victory is yours!";
        } else {
            humanTurn = false;
            statusMessage = formatOutcomeMessage("You fired at " + target.toNotation(), outcome);
        }
        return outcome;
    }

    /**
     * Executes the computer opponent's turn via polymorphic Player reference.
     */
    public AttackOutcome performComputerAttack() throws AlreadyAttackedException {
        ensureInProgressAndTurn(false);

        AttackOutcome outcome = computerPlayer.executeAttack(humanPlayer);

        if (outcome.isFleetDestroyed()) {
            winner = computerPlayer;
            state = GameState.GAME_OVER;
            statusMessage = "Our final vessel was sunk at " + outcome.getCoordinate().toNotation() + " — Defeat.";
        } else {
            humanTurn = true;
            statusMessage = formatOutcomeMessage(
                    "Enemy fired at " + outcome.getCoordinate().toNotation(), outcome
            );
        }
        return outcome;
    }

    private void ensureInProgressAndTurn(boolean expectedHumanTurn) {
        if (state != GameState.IN_PROGRESS) {
            throw new IllegalStateException("Cannot execute attack when game state is " + state);
        }
        if (humanTurn != expectedHumanTurn) {
            throw new IllegalStateException(
                    expectedHumanTurn ? "It is currently the computer's turn." : "It is currently the player's turn."
            );
        }
    }

    private String formatOutcomeMessage(String prefix, AttackOutcome outcome) {
        return switch (outcome.getResult()) {
            case MISS -> prefix + " — MISS! Splash in open water.";
            case HIT -> prefix + " — DIRECT HIT!";
            case SUNK -> prefix + " — SUNK " + outcome.getSunkShip().getName().toUpperCase() + "!";
        };
    }

    public int calculateScore() {
        int basePoints = humanPlayer.getHits() * 100;
        int accuracyBonus = (int) Math.round(humanPlayer.getAccuracyPercentage() * 10);
        int survivalBonus = humanPlayer.getFleet().getRemainingShipCount() * 250;
        int difficultyMultiplier = switch (difficulty) {
            case EASY -> 1;
            case MEDIUM -> 2;
            case HARD -> 3;
        };
        int victoryBonus = winner == humanPlayer ? 1000 * difficultyMultiplier : 0;
        int missPenalty = humanPlayer.getMisses() * 10;
        return Math.max(0, basePoints + accuracyBonus + survivalBonus + victoryBonus - missPenalty);
    }

    public GameStatistics getFinalStatistics() {
        boolean playerWon = winner == humanPlayer;
        String winnerName = winner != null ? winner.getName() : "Undecided";
        return new GameStatistics(
                playerWon,
                winnerName,
                difficulty,
                humanPlayer.getHits(),
                humanPlayer.getMisses(),
                humanPlayer.getAccuracyPercentage(),
                humanPlayer.getFleet().getRemainingShipCount(),
                computerPlayer.getHits(),
                computerPlayer.getMisses(),
                computerPlayer.getFleet().getRemainingShipCount(),
                calculateScore()
        );
    }
}
