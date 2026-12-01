package com.battleship;

import com.battleship.exception.AlreadyAttackedException;
import com.battleship.exception.InvalidPlacementException;
import com.battleship.model.AttackOutcome;
import com.battleship.model.Board;
import com.battleship.model.Coordinate;
import com.battleship.model.Difficulty;
import com.battleship.model.Orientation;
import com.battleship.model.Ship;
import com.battleship.model.ShipType;
import com.battleship.player.ComputerPlayer;
import com.battleship.strategy.AttackStrategy;
import com.battleship.strategy.EasyAttackStrategy;
import com.battleship.strategy.HardAttackStrategy;
import com.battleship.strategy.MediumAttackStrategy;
import com.battleship.strategy.RandomShipPlacementStrategy;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StrategyTest {

    @Test
    void randomShipPlacementPlacesAllFiveShipsWithoutOverlap() throws InvalidPlacementException {
        Board board = new Board();
        RandomShipPlacementStrategy strategy = new RandomShipPlacementStrategy(new Random(42L));

        strategy.placeFleet(board);

        assertTrue(board.isFleetReady());
        Set<Coordinate> occupied = new HashSet<>();
        for (Ship ship : board.getFleet().getShips()) {
            assertTrue(ship.isPlaced());
            for (Coordinate coord : ship.getCoordinates()) {
                assertTrue(occupied.add(coord), "Duplicate coordinate found across ships: " + coord);
            }
        }
        assertEquals(17, occupied.size());
    }

    @Test
    void allAiDifficultiesAttackValidCellsAndNeverRepeat()
            throws InvalidPlacementException, AlreadyAttackedException {
        for (Difficulty difficulty : Difficulty.values()) {
            Board targetBoard = new Board();
            new RandomShipPlacementStrategy(new Random(99L)).placeFleet(targetBoard);

            ComputerPlayer ai = new ComputerPlayer("Test AI", difficulty);
            Set<Coordinate> seenTargets = new HashSet<>();

            for (int turn = 0; turn < 100; turn++) {
                AttackOutcome outcome = ai.executeAttack(targetBoard == null ? null : wrapBoardPlayer(targetBoard));
                Coordinate fired = outcome.getCoordinate();
                assertTrue(Coordinate.isValid(fired.getRow(), fired.getCol()));
                assertTrue(seenTargets.add(fired), "AI repeated coordinate on " + difficulty + ": " + fired);
                if (outcome.isFleetDestroyed()) {
                    break;
                }
            }
        }
    }

    @Test
    void mediumAiTargetsAdjacentCellAfterConfirmedHit()
            throws InvalidPlacementException, AlreadyAttackedException {
        Board board = new Board();
        board.placeShip(ShipType.BATTLESHIP, new Coordinate(4, 4), Orientation.HORIZONTAL);

        AttackStrategy strategy = new MediumAttackStrategy(new Random(7L));
        Set<Coordinate> history = new HashSet<>();

        Coordinate hitCoord = new Coordinate(4, 5);
        AttackOutcome outcome = board.attack(hitCoord);
        history.add(hitCoord);
        strategy.onAttackOutcome(hitCoord, outcome);

        Coordinate nextTarget = strategy.selectTarget(board, history);
        int manhattanDistance = Math.abs(nextTarget.getRow() - hitCoord.getRow())
                + Math.abs(nextTarget.getCol() - hitCoord.getCol());
        assertEquals(1, manhattanDistance, "Medium AI should explore an orthogonal neighbor after a hit.");
    }

    @Test
    void hardAiLocksOntoShipAxisAfterTwoAdjacentHits()
            throws InvalidPlacementException, AlreadyAttackedException {
        Board board = new Board();
        board.placeShip(ShipType.CARRIER, new Coordinate(5, 3), Orientation.HORIZONTAL);

        AttackStrategy strategy = new HardAttackStrategy(new Random(11L));
        Set<Coordinate> history = new HashSet<>();

        Coordinate firstHit = new Coordinate(5, 4);
        AttackOutcome o1 = board.attack(firstHit);
        history.add(firstHit);
        strategy.onAttackOutcome(firstHit, o1);

        Coordinate secondHit = new Coordinate(5, 5);
        AttackOutcome o2 = board.attack(secondHit);
        history.add(secondHit);
        strategy.onAttackOutcome(secondHit, o2);

        Coordinate nextTarget = strategy.selectTarget(board, history);
        assertTrue(
                nextTarget.equals(new Coordinate(5, 3)) || nextTarget.equals(new Coordinate(5, 6)),
                "Hard AI should extend along row 5 after two horizontal hits, got: " + nextTarget
        );
    }

    @Test
    void easyAiCoversEntireBoardWithoutRepeats() throws AlreadyAttackedException {
        Board board = new Board();
        EasyAttackStrategy strategy = new EasyAttackStrategy(new Random(123L));
        Set<Coordinate> history = new HashSet<>();

        for (int i = 0; i < 100; i++) {
            Coordinate target = strategy.selectTarget(board, history);
            board.attack(target);
            assertTrue(history.add(target));
        }
        assertEquals(100, history.size());
    }

    private com.battleship.player.Player wrapBoardPlayer(Board board) {
        return new com.battleship.player.Player("TargetDummy") {
            @Override
            public Board getBoard() {
                return board;
            }

            @Override
            public Coordinate decideAttack(Board opponentBoard) {
                return new Coordinate(0, 0);
            }
        };
    }
}
