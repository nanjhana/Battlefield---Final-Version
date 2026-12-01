package com.battleship.game;

import com.battleship.model.Difficulty;

/**
 * Immutable summary of final battle metrics for the Game Over screen.
 */
public final class GameStatistics {

    private final boolean playerVictory;
    private final String winnerName;
    private final Difficulty difficulty;
    private final int playerHits;
    private final int playerMisses;
    private final double playerAccuracy;
    private final int playerShipsRemaining;
    private final int computerHits;
    private final int computerMisses;
    private final int computerShipsRemaining;
    private final int finalScore;

    public GameStatistics(
            boolean playerVictory,
            String winnerName,
            Difficulty difficulty,
            int playerHits,
            int playerMisses,
            double playerAccuracy,
            int playerShipsRemaining,
            int computerHits,
            int computerMisses,
            int computerShipsRemaining,
            int finalScore
    ) {
        this.playerVictory = playerVictory;
        this.winnerName = winnerName;
        this.difficulty = difficulty;
        this.playerHits = playerHits;
        this.playerMisses = playerMisses;
        this.playerAccuracy = playerAccuracy;
        this.playerShipsRemaining = playerShipsRemaining;
        this.computerHits = computerHits;
        this.computerMisses = computerMisses;
        this.computerShipsRemaining = computerShipsRemaining;
        this.finalScore = finalScore;
    }

    public boolean isPlayerVictory() {
        return playerVictory;
    }

    public String getWinnerName() {
        return winnerName;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public int getPlayerHits() {
        return playerHits;
    }

    public int getPlayerMisses() {
        return playerMisses;
    }

    public double getPlayerAccuracy() {
        return playerAccuracy;
    }

    public int getPlayerShipsRemaining() {
        return playerShipsRemaining;
    }

    public int getComputerHits() {
        return computerHits;
    }

    public int getComputerMisses() {
        return computerMisses;
    }

    public int getComputerShipsRemaining() {
        return computerShipsRemaining;
    }

    public int getFinalScore() {
        return finalScore;
    }
}
