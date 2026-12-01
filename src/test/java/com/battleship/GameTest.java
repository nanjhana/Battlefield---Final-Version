package com.battleship;

import com.battleship.exception.AlreadyAttackedException;
import com.battleship.exception.InvalidPlacementException;
import com.battleship.game.Game;
import com.battleship.game.GameState;
import com.battleship.game.GameStatistics;
import com.battleship.model.AttackOutcome;
import com.battleship.model.Coordinate;
import com.battleship.model.Difficulty;
import com.battleship.model.Ship;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameTest {

    private Game game;

    @BeforeEach
    void setUp() {
        game = new Game(Difficulty.MEDIUM);
        game.beginPlacementPhase();
    }

    @Test
    void startBattleRequiresCompleteFleet() {
        assertFalse(game.isPlayerFleetReady());
        assertThrows(InvalidPlacementException.class, () -> game.startBattle());
    }

    @Test
    void repeatedHumanAttackThrowsAlreadyAttackedAndPreservesTurn()
            throws InvalidPlacementException, AlreadyAttackedException {
        game.autoPlacePlayerFleet();
        game.startBattle();

        Coordinate target = new Coordinate(0, 0);
        game.performHumanAttack(target);
        game.performComputerAttack();

        assertTrue(game.isHumanTurn());
        assertThrows(AlreadyAttackedException.class, () -> game.performHumanAttack(target));
        assertTrue(game.isHumanTurn());
    }

    @Test
    void winnerDeterminationWhenHumanSinksAllEnemyShips()
            throws InvalidPlacementException, AlreadyAttackedException {
        game.autoPlacePlayerFleet();
        game.startBattle();

        List<Coordinate> enemyShipCoords = new ArrayList<>();
        for (Ship ship : game.getComputerPlayer().getFleet().getShips()) {
            enemyShipCoords.addAll(ship.getCoordinates());
        }

        for (int i = 0; i < enemyShipCoords.size(); i++) {
            Coordinate target = enemyShipCoords.get(i);
            AttackOutcome outcome = game.performHumanAttack(target);

            if (i < enemyShipCoords.size() - 1) {
                assertFalse(outcome.isFleetDestroyed());
                assertEquals(GameState.IN_PROGRESS, game.getState());
                game.performComputerAttack();
                if (game.getState() == GameState.GAME_OVER) {
                    break;
                }
            } else {
                assertTrue(outcome.isFleetDestroyed());
            }
        }

        assertEquals(GameState.GAME_OVER, game.getState());
        assertEquals(game.getHumanPlayer(), game.getWinner());

        GameStatistics stats = game.getFinalStatistics();
        assertTrue(stats.isPlayerVictory());
        assertEquals(17, stats.getPlayerHits());
        assertEquals(0, stats.getPlayerMisses());
        assertTrue(stats.getFinalScore() > 0);
    }

    @Test
    void fullSimulatedGameDeterminesValidWinner()
            throws InvalidPlacementException, AlreadyAttackedException {
        game.setDifficulty(Difficulty.HARD);
        game.autoPlacePlayerFleet();
        game.startBattle();

        int row = 0;
        int col = 0;
        while (game.getState() == GameState.IN_PROGRESS) {
            if (game.isHumanTurn()) {
                Coordinate next = new Coordinate(row, col);
                col++;
                if (col >= 10) {
                    col = 0;
                    row++;
                }
                game.performHumanAttack(next);
            } else {
                game.performComputerAttack();
            }
        }

        assertEquals(GameState.GAME_OVER, game.getState());
        assertNotNull(game.getWinner());
        assertTrue(
                game.getHumanPlayer().hasLost() || game.getComputerPlayer().hasLost()
        );
    }
}
