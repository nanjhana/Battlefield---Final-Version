package com.battleship.strategy;

import com.battleship.model.AttackOutcome;
import com.battleship.model.AttackResult;
import com.battleship.model.Board;
import com.battleship.model.Coordinate;
import com.battleship.model.ShipType;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Hard AI strategy: combines a dynamic probability density heatmap over remaining
 * enemy ships with parity hunting and axis-locked target pursuit.
 */
public class HardAttackStrategy implements AttackStrategy {

    private static final int[][] CARDINAL_OFFSETS = {
            {-1, 0}, {1, 0}, {0, -1}, {0, 1}
    };

    private final Random random;
    private final Set<Coordinate> unresolvedHits;
    private final Set<Coordinate> blockedCells;
    private final Set<ShipType> remainingShipTypes;

    public HardAttackStrategy() {
        this(new Random());
    }

    public HardAttackStrategy(Random random) {
        this.random = random;
        this.unresolvedHits = new HashSet<>();
        this.blockedCells = new HashSet<>();
        this.remainingShipTypes = EnumSet.allOf(ShipType.class);
    }

    @Override
    public Coordinate selectTarget(Board opponentBoard, Set<Coordinate> attackHistory) {
        int[][] scores = new int[Board.SIZE][Board.SIZE];

        if (!unresolvedHits.isEmpty()) {
            computeTargetModeScores(scores, opponentBoard, attackHistory);
        } else {
            computeHuntHeatmapScores(scores, opponentBoard, attackHistory);
        }

        int bestScore = Integer.MIN_VALUE;
        List<Coordinate> bestCandidates = new ArrayList<>();

        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                Coordinate candidate = new Coordinate(row, col);
                if (attackHistory.contains(candidate) || opponentBoard.getCell(candidate).isAttacked()) {
                    continue;
                }
                int score = scores[row][col];
                if (score > bestScore) {
                    bestScore = score;
                    bestCandidates.clear();
                    bestCandidates.add(candidate);
                } else if (score == bestScore) {
                    bestCandidates.add(candidate);
                }
            }
        }

        if (bestCandidates.isEmpty()) {
            throw new IllegalStateException("No remaining unattacked coordinates on board.");
        }
        return bestCandidates.get(random.nextInt(bestCandidates.size()));
    }

    private void computeTargetModeScores(int[][] scores, Board opponentBoard, Set<Coordinate> attackHistory) {
        // Score valid placements of remaining ships that pass through unresolved hits.
        for (ShipType type : remainingShipTypes) {
            int length = type.getSize();
            scorePlacementsOverHits(scores, length, true, opponentBoard, attackHistory);
            scorePlacementsOverHits(scores, length, false, opponentBoard, attackHistory);
        }

        // Strongly prioritize cells directly adjacent to unresolved hits and aligned extensions.
        for (Coordinate hit : unresolvedHits) {
            for (int[] offset : CARDINAL_OFFSETS) {
                int nr = hit.getRow() + offset[0];
                int nc = hit.getCol() + offset[1];
                if (!Coordinate.isValid(nr, nc)) {
                    continue;
                }
                Coordinate neighbor = new Coordinate(nr, nc);
                if (attackHistory.contains(neighbor) || opponentBoard.getCell(neighbor).isAttacked()) {
                    continue;
                }
                scores[nr][nc] += 25;

                // Axis alignment bonus if the opposite cell is also an unresolved hit.
                int oppositeRow = hit.getRow() - offset[0];
                int oppositeCol = hit.getCol() - offset[1];
                if (Coordinate.isValid(oppositeRow, oppositeCol)
                        && unresolvedHits.contains(new Coordinate(oppositeRow, oppositeCol))) {
                    scores[nr][nc] += 120;
                }
            }
        }
    }

    private void scorePlacementsOverHits(
            int[][] scores,
            int length,
            boolean horizontal,
            Board opponentBoard,
            Set<Coordinate> attackHistory
    ) {
        int maxRow = horizontal ? Board.SIZE : Board.SIZE - length + 1;
        int maxCol = horizontal ? Board.SIZE - length + 1 : Board.SIZE;

        for (int r = 0; r < maxRow; r++) {
            for (int c = 0; c < maxCol; c++) {
                int hitsCovered = 0;
                boolean valid = true;
                for (int i = 0; i < length; i++) {
                    int row = horizontal ? r : r + i;
                    int col = horizontal ? c + i : c;
                    Coordinate coord = new Coordinate(row, col);

                    if (blockedCells.contains(coord)) {
                        valid = false;
                        break;
                    }
                    boolean alreadyAttacked = attackHistory.contains(coord)
                            || opponentBoard.getCell(coord).isAttacked();
                    if (alreadyAttacked && !unresolvedHits.contains(coord)) {
                        valid = false;
                        break;
                    }
                    if (unresolvedHits.contains(coord)) {
                        hitsCovered++;
                    }
                }

                if (valid && hitsCovered > 0) {
                    int weight = hitsCovered * hitsCovered * 30;
                    for (int i = 0; i < length; i++) {
                        int row = horizontal ? r : r + i;
                        int col = horizontal ? c + i : c;
                        Coordinate coord = new Coordinate(row, col);
                        if (!attackHistory.contains(coord) && !opponentBoard.getCell(coord).isAttacked()) {
                            scores[row][col] += weight;
                        }
                    }
                }
            }
        }
    }

    private void computeHuntHeatmapScores(int[][] scores, Board opponentBoard, Set<Coordinate> attackHistory) {
        for (ShipType type : remainingShipTypes) {
            int length = type.getSize();
            accumulateHuntPlacements(scores, length, true, opponentBoard, attackHistory);
            accumulateHuntPlacements(scores, length, false, opponentBoard, attackHistory);
        }

        // Apply subtle checkerboard parity bias for efficient sweeping.
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                if ((row + col) % 2 == 0) {
                    scores[row][col] += 2;
                }
            }
        }
    }

    private void accumulateHuntPlacements(
            int[][] scores,
            int length,
            boolean horizontal,
            Board opponentBoard,
            Set<Coordinate> attackHistory
    ) {
        int maxRow = horizontal ? Board.SIZE : Board.SIZE - length + 1;
        int maxCol = horizontal ? Board.SIZE - length + 1 : Board.SIZE;

        for (int r = 0; r < maxRow; r++) {
            for (int c = 0; c < maxCol; c++) {
                boolean valid = true;
                for (int i = 0; i < length; i++) {
                    int row = horizontal ? r : r + i;
                    int col = horizontal ? c + i : c;
                    Coordinate coord = new Coordinate(row, col);
                    if (attackHistory.contains(coord) || opponentBoard.getCell(coord).isAttacked()) {
                        valid = false;
                        break;
                    }
                }
                if (valid) {
                    for (int i = 0; i < length; i++) {
                        int row = horizontal ? r : r + i;
                        int col = horizontal ? c + i : c;
                        scores[row][col] += 4;
                    }
                }
            }
        }
    }

    @Override
    public void onAttackOutcome(Coordinate target, AttackOutcome outcome) {
        if (outcome.getResult() == AttackResult.MISS) {
            blockedCells.add(target);
        } else if (outcome.getResult() == AttackResult.HIT) {
            unresolvedHits.add(target);
        } else if (outcome.getResult() == AttackResult.SUNK) {
            if (outcome.getSunkShip() != null) {
                remainingShipTypes.remove(outcome.getSunkShip().getType());
                List<Coordinate> sunkCoords = outcome.getSunkShip().getCoordinates();
                unresolvedHits.removeAll(sunkCoords);
                blockedCells.addAll(sunkCoords);
            } else {
                unresolvedHits.remove(target);
                blockedCells.add(target);
            }
        }
    }

    @Override
    public void reset() {
        unresolvedHits.clear();
        blockedCells.clear();
        remainingShipTypes.clear();
        remainingShipTypes.addAll(EnumSet.allOf(ShipType.class));
    }

    @Override
    public String getStrategyName() {
        return "Hard (Probability Heatmap)";
    }
}
