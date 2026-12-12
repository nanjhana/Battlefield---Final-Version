package com.battleship.ui;

import com.battleship.exception.AlreadyAttackedException;
import com.battleship.game.Game;
import com.battleship.game.GameState;
import com.battleship.model.AttackOutcome;
import com.battleship.model.Coordinate;
import com.battleship.model.Ship;
import com.battleship.model.ShipType;
import com.battleship.player.Player;
import com.battleship.util.ThemeConstants;
import com.battleship.model.AttackResult;
import com.battleship.network.NetworkMessage;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.EnumMap;
import java.util.Map;

/**
 * Main naval combat screen displaying Player and Enemy 10x10 grids,
 * live fleet status, turn indicator, hit/miss telemetry, and action controls.
 */
public class GamePanel extends JPanel {

    private final Game game;
    private final NavigableFrame navigator;

    private final GridPanel playerGridPanel;
    private final GridPanel enemyGridPanel;

    private final JLabel turnIndicatorLabel;
    private final JLabel difficultyBadgeLabel;
    private final JLabel statusMessageLabel;

    private final JLabel playerStatsLabel;
    private final JLabel enemyStatsLabel;

    private final Map<ShipType, JLabel> playerShipStatusLabels = new EnumMap<>(ShipType.class);
    private final Map<ShipType, JLabel> enemyShipStatusLabels = new EnumMap<>(ShipType.class);

    private Timer aiTurnTimer;
    private Timer gameOverTimer;
    private boolean inputLocked = false;

    public GamePanel(Game game, NavigableFrame navigator) {
        this.game = game;
        this.navigator = navigator;

        setLayout(new BorderLayout(12, 12));
        setBackground(ThemeConstants.DARK_NAVY_BG);
        setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        // Top HUD Header
        JPanel topHud = new JPanel(new BorderLayout(12, 8));
        topHud.setBackground(ThemeConstants.PANEL_NAVY_BG);
        topHud.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeConstants.GRID_LINE),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)
        ));

        JPanel leftTitleBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        leftTitleBox.setOpaque(false);
        JLabel titleLabel = new JLabel("BATTLESHIP: DEEP STRIKE");
        titleLabel.setFont(ThemeConstants.HEADER_FONT);
        titleLabel.setForeground(ThemeConstants.WHITE_TEXT);

        difficultyBadgeLabel = new JLabel();
        difficultyBadgeLabel.setFont(ThemeConstants.MONO_FONT);
        difficultyBadgeLabel.setForeground(ThemeConstants.CYAN_HIGHLIGHT);
        difficultyBadgeLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeConstants.CYAN_DIM),
                BorderFactory.createEmptyBorder(3, 8, 3, 8)
        ));

        leftTitleBox.add(titleLabel);
        leftTitleBox.add(difficultyBadgeLabel);
        topHud.add(leftTitleBox, BorderLayout.WEST);

        turnIndicatorLabel = new JLabel("YOUR TURN", SwingConstants.CENTER);
        turnIndicatorLabel.setFont(ThemeConstants.SECTION_FONT);
        turnIndicatorLabel.setForeground(ThemeConstants.CYAN_HIGHLIGHT);
        topHud.add(turnIndicatorLabel, BorderLayout.CENTER);

        JPanel buttonBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonBox.setOpaque(false);

        NavalButton restartButton = new NavalButton(
                "RESTART",
                new Color(22, 78, 99),
                ThemeConstants.CYAN_DIM
        );
        restartButton.setPreferredSize(new Dimension(115, 36));
        restartButton.addActionListener(e -> {
            stopTimers();
            game.beginPlacementPhase();
            navigator.showPlacementScreen();
        });

        NavalButton menuButton = new NavalButton(
                "MAIN MENU",
                ThemeConstants.CARD_NAVY_BG,
                ThemeConstants.GRID_LINE
        );
        menuButton.setPreferredSize(new Dimension(120, 36));
        menuButton.addActionListener(e -> {
            stopTimers();
            navigator.showHomeScreen();
        });

        buttonBox.add(restartButton);
        buttonBox.add(menuButton);
        topHud.add(buttonBox, BorderLayout.EAST);

        add(topHud, BorderLayout.NORTH);

        // Center Area: Left Player Board | Right Enemy Board | Bottom Fleet Tracker
        JPanel centerPanel = new JPanel(new BorderLayout(12, 12));
        centerPanel.setOpaque(false);

        JPanel boardsRow = new JPanel(new GridLayout(1, 2, 16, 0));
        boardsRow.setOpaque(false);

        playerGridPanel = new GridPanel(game.getHumanPlayer().getBoard(), true, false);
        enemyGridPanel = new GridPanel(game.getComputerPlayer().getBoard(), false, true);
        enemyGridPanel.setOnCellClicked(this::handleEnemyCellClick);

        playerStatsLabel = new JLabel("", SwingConstants.CENTER);
        enemyStatsLabel = new JLabel("", SwingConstants.CENTER);

        boardsRow.add(buildBoardCard("YOUR FLEET", playerGridPanel, playerStatsLabel, ThemeConstants.PLACEMENT_GREEN));
        boardsRow.add(buildBoardCard("ENEMY WATERS (CLICK TO FIRE)", enemyGridPanel, enemyStatsLabel, ThemeConstants.CYAN_HIGHLIGHT));

        centerPanel.add(boardsRow, BorderLayout.CENTER);
        centerPanel.add(buildRemainingShipsPanel(), BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);

        // Bottom Tactical Status Banner
        statusMessageLabel = new JLabel("Select a sector on Enemy Waters to launch your first strike.", SwingConstants.CENTER);
        statusMessageLabel.setFont(ThemeConstants.BODY_BOLD_FONT);
        statusMessageLabel.setForeground(ThemeConstants.WHITE_TEXT);
        statusMessageLabel.setOpaque(true);
        statusMessageLabel.setBackground(ThemeConstants.PANEL_NAVY_BG);
        statusMessageLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeConstants.GRID_LINE),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        add(statusMessageLabel, BorderLayout.SOUTH);
    }

    private JPanel buildBoardCard(String heading, GridPanel grid, JLabel statsLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(8, 8));
        card.setBackground(ThemeConstants.PANEL_NAVY_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeConstants.GRID_LINE),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JLabel title = new JLabel(heading, SwingConstants.CENTER);
        title.setFont(ThemeConstants.SECTION_FONT);
        title.setForeground(accent);
        card.add(title, BorderLayout.NORTH);

        card.add(grid, BorderLayout.CENTER);

        statsLabel.setFont(ThemeConstants.MONO_FONT);
        statsLabel.setForeground(ThemeConstants.WHITE_TEXT);
        card.add(statsLabel, BorderLayout.SOUTH);

        return card;
    }

    private JPanel buildRemainingShipsPanel() {
        JPanel container = new JPanel(new GridLayout(1, 2, 16, 0));
        container.setOpaque(false);

        container.add(buildFleetStatusCard("YOUR REMAINING SHIPS", playerShipStatusLabels));
        container.add(buildFleetStatusCard("ENEMY REMAINING SHIPS", enemyShipStatusLabels));
        return container;
    }

    private JPanel buildFleetStatusCard(String titleText, Map<ShipType, JLabel> labelMap) {
        JPanel card = new JPanel(new BorderLayout(6, 6));
        card.setBackground(ThemeConstants.PANEL_NAVY_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeConstants.GRID_LINE),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        JLabel title = new JLabel(titleText);
        title.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 12));
        title.setForeground(ThemeConstants.MUTED_TEXT);
        card.add(title, BorderLayout.NORTH);

        JPanel chipsRow = new JPanel(new GridBagLayout());
        chipsRow.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 3, 0, 3);

        int idx = 0;
        for (ShipType type : ShipType.values()) {
            JLabel chip = new JLabel("", SwingConstants.CENTER);
            chip.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 11));
            chip.setOpaque(true);
            chip.setBorder(BorderFactory.createEmptyBorder(5, 4, 5, 4));
            labelMap.put(type, chip);
            gbc.gridx = idx++;
            chipsRow.add(chip, gbc);
        }

        card.add(chipsRow, BorderLayout.CENTER);
        return card;
    }

    public void refreshForBattleStart() {
        stopTimers();
        inputLocked = game.isOnlineMode() && !game.isHumanTurn();
        playerGridPanel.setBoard(game.getHumanPlayer().getBoard());
        enemyGridPanel.setBoard(game.getComputerPlayer().getBoard());
        enemyGridPanel.setInteractive(!inputLocked);
        refreshHUD();
    }

    private void handleEnemyCellClick(Coordinate target) {
        if (inputLocked || game.getState() != GameState.IN_PROGRESS || !game.isHumanTurn()) {
            return;
        }

        if (game.isOnlineMode()) {
            if (game.getHumanPlayer().getAttackHistory().contains(target)) {
                statusMessageLabel.setText("Sector " + target.toNotation() + " already targeted!");
                statusMessageLabel.setForeground(ThemeConstants.WARNING_AMBER);
                return;
            }
            inputLocked = true;
            enemyGridPanel.setInteractive(false);
            turnIndicatorLabel.setText("FIRING AT " + target.toNotation() + "...");
            ((BattleshipFrame) navigator).sendNetworkMessage(
                    new NetworkMessage(NetworkMessage.Type.FIRE, target)
            );
            return;
        }
        try {
            AttackOutcome outcome = game.performHumanAttack(target);
            statusMessageLabel.setText(game.getStatusMessage());
            statusMessageLabel.setForeground(outcome.isHit()
                    ? ThemeConstants.HIT_RED
                    : ThemeConstants.MISS_LIGHT_BLUE);
            refreshHUD();

            if (game.getState() == GameState.GAME_OVER) {
                triggerGameOverTransition();
            } else {
                scheduleComputerTurn();
            }
        } catch (AlreadyAttackedException ex) {
            statusMessageLabel.setText(ex.getMessage() + " Choose another target.");
            statusMessageLabel.setForeground(ThemeConstants.WARNING_AMBER);
        }
    }

    private void scheduleComputerTurn() {
        inputLocked = true;
        enemyGridPanel.setInteractive(false);
        turnIndicatorLabel.setText("ENEMY TURN — TARGETING...");
        turnIndicatorLabel.setForeground(ThemeConstants.WARNING_AMBER);

        aiTurnTimer = new Timer(450, e -> {
            try {
                AttackOutcome aiOutcome = game.performComputerAttack();
                statusMessageLabel.setText(game.getStatusMessage());
                statusMessageLabel.setForeground(aiOutcome.isHit()
                        ? ThemeConstants.HIT_RED
                        : ThemeConstants.MISS_LIGHT_BLUE);
                refreshHUD();

                if (game.getState() == GameState.GAME_OVER) {
                    triggerGameOverTransition();
                } else {
                    inputLocked = false;
                    enemyGridPanel.setInteractive(true);
                    refreshHUD();
                }
            } catch (AlreadyAttackedException ex) {
                inputLocked = false;
                enemyGridPanel.setInteractive(true);
            }
        });
        aiTurnTimer.setRepeats(false);
        aiTurnTimer.start();
    }

    private void triggerGameOverTransition() {
        inputLocked = true;
        enemyGridPanel.setInteractive(false);
        gameOverTimer = new Timer(750, e -> navigator.showGameOverScreen());
        gameOverTimer.setRepeats(false);
        gameOverTimer.start();
    }

    public void stopTimers() {
        if (aiTurnTimer != null && aiTurnTimer.isRunning()) {
            aiTurnTimer.stop();
        }
        if (gameOverTimer != null && gameOverTimer.isRunning()) {
            gameOverTimer.stop();
        }
    }

    private void refreshHUD() {
        Player human = game.getHumanPlayer();
        Player computer = game.getComputerPlayer();

        if (game.isOnlineMode()) {
            difficultyBadgeLabel.setText("ONLINE: 2P");
        } else {
            difficultyBadgeLabel.setText("MODE: " + game.getDifficulty().getLabel().toUpperCase());
}

        if (game.getState() == GameState.GAME_OVER) {
            boolean humanWon = game.getWinner() == human;
            turnIndicatorLabel.setText(humanWon ? "VICTORY ACHIEVED" : "FLEET DESTROYED");
            turnIndicatorLabel.setForeground(humanWon
                    ? ThemeConstants.PLACEMENT_GREEN
                    : ThemeConstants.HIT_RED);
        } else if (game.isHumanTurn()) {
            turnIndicatorLabel.setText("YOUR TURN — SELECT TARGET");
            turnIndicatorLabel.setForeground(ThemeConstants.CYAN_HIGHLIGHT);
        } else {
            turnIndicatorLabel.setText("ENEMY TURN — INCOMING FIRE");
            turnIndicatorLabel.setForeground(ThemeConstants.WARNING_AMBER);
        }

        playerStatsLabel.setText(String.format(
                "Enemy Hits on You: %d   |   Enemy Misses: %d   |   Ships Left: %d",
                computer.getHits(),
                computer.getMisses(),
                human.getFleet().getRemainingShipCount()
        ));

        enemyStatsLabel.setText(String.format(
                "Your Hits: %d   |   Your Misses: %d   |   Accuracy: %.0f%%   |   Enemy Ships Left: %d",
                human.getHits(),
                human.getMisses(),
                human.getAccuracyPercentage(),
                computer.getFleet().getRemainingShipCount()
        ));

        updateFleetChips(human, playerShipStatusLabels);
        updateFleetChips(computer, enemyShipStatusLabels);

        statusMessageLabel.setText(game.getStatusMessage());
        playerGridPanel.repaint();
        enemyGridPanel.repaint();
    }

    private void updateFleetChips(Player player, Map<ShipType, JLabel> labels) {
        for (ShipType type : ShipType.values()) {
            Ship ship = player.getFleet().getShip(type);
            JLabel chip = labels.get(type);
            if (ship.isSunk()) {
                chip.setText(type.getDisplayName() + " [SUNK]");
                chip.setBackground(ThemeConstants.SUNK_SHIP_HULL);
                chip.setForeground(ThemeConstants.HIT_RED);
                chip.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ThemeConstants.HIT_RED),
                        BorderFactory.createEmptyBorder(4, 4, 4, 4)
                ));
            } else {
                chip.setText(type.getDisplayName() + " (" + type.getSize() + ")");
                chip.setBackground(ThemeConstants.CARD_NAVY_BG);
                chip.setForeground(ThemeConstants.WHITE_TEXT);
                chip.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ThemeConstants.GRID_LINE),
                        BorderFactory.createEmptyBorder(4, 4, 4, 4)
                ));
            }
        }
    }
    public void onRemoteFireReceived(Coordinate target) {
        try {
            AttackOutcome outcome = game.receiveRemoteAttack(target);
            ShipType sunkType = outcome.getSunkShip() != null ? outcome.getSunkShip().getType() : null;

            ((BattleshipFrame) navigator).sendNetworkMessage(new NetworkMessage(
                    NetworkMessage.Type.ATTACK_RESULT,
                    target,
                    outcome.getResult(),
                    sunkType,
                    outcome.isFleetDestroyed()
            ));

            refreshHUD();
            if (game.getState() == GameState.GAME_OVER) {
                triggerGameOverTransition();
            } else {
                inputLocked = false;
                enemyGridPanel.setInteractive(true);
            }
        } catch (AlreadyAttackedException ignored) {
        }
    }

    public void onRemoteAttackResultReceived(Coordinate target, AttackResult result,
                                             ShipType sunkType, boolean allSunk) {
        game.applyRemoteAttackResult(target, result, sunkType, allSunk);
        refreshHUD();
        if (game.getState() == GameState.GAME_OVER) {
            triggerGameOverTransition();
        }
    }
}
