package com.battleship.ui;

import com.battleship.exception.InvalidPlacementException;
import com.battleship.game.Game;
import com.battleship.model.Board;
import com.battleship.model.Coordinate;
import com.battleship.model.Orientation;
import com.battleship.model.Ship;
import com.battleship.model.ShipType;
import com.battleship.network.NetworkMessage;
import com.battleship.util.ThemeConstants;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Fleet deployment screen supporting manual placement with live preview,
 * orientation toggle, ship re-selection, random placement, and battle launch.
 */
public class PlacementPanel extends JPanel {

    private final Game game;
    private final NavigableFrame navigator;

    private final GridPanel gridPanel;
    private final Map<ShipType, NavalButton> shipButtons = new EnumMap<>(ShipType.class);
    private final NavalButton orientationButton;
    private final NavalButton startBattleButton;
    private final JLabel statusLabel;
    private final JLabel selectedShipLabel;

    private ShipType selectedShipType = ShipType.CARRIER;
    private Orientation currentOrientation = Orientation.HORIZONTAL;
    private Coordinate lastHoveredCoord;

    public PlacementPanel(Game game, NavigableFrame navigator) {
        this.game = game;
        this.navigator = navigator;
        this.statusLabel = new JLabel("Select a ship and click your grid to deploy.", SwingConstants.CENTER);

        setLayout(new BorderLayout(16, 16));
        setBackground(ThemeConstants.DARK_NAVY_BG);
        setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        // Top header bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel title = new JLabel("FLEET DEPLOYMENT");
        title.setFont(ThemeConstants.HEADER_FONT);
        title.setForeground(ThemeConstants.WHITE_TEXT);

        JLabel subtitle = new JLabel("Position all 5 naval vessels on your 10x10 sector grid");
        subtitle.setFont(ThemeConstants.BODY_FONT);
        subtitle.setForeground(ThemeConstants.CYAN_DIM);

        JPanel titleStack = new JPanel();
        titleStack.setOpaque(false);
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));
        titleStack.add(title);
        titleStack.add(subtitle);
        topBar.add(titleStack, BorderLayout.WEST);

        NavalButton menuButton = new NavalButton(
                "MAIN MENU",
                ThemeConstants.CARD_NAVY_BG,
                ThemeConstants.GRID_LINE
        );
        menuButton.setPreferredSize(new Dimension(140, 38));
        menuButton.addActionListener(e -> navigator.showHomeScreen());
        topBar.add(menuButton, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);

        // Center content: Left Grid + Right Control Sidebar
        JPanel centerArea = new JPanel(new GridBagLayout());
        centerArea.setOpaque(false);

        JPanel gridCard = new JPanel(new BorderLayout(8, 8));
        gridCard.setBackground(ThemeConstants.PANEL_NAVY_BG);
        gridCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeConstants.GRID_LINE, 1),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)
        ));

        JLabel gridHeading = new JLabel("YOUR FLEET GRID (RIGHT-CLICK TO ROTATE)", SwingConstants.CENTER);
        gridHeading.setFont(ThemeConstants.SECTION_FONT);
        gridHeading.setForeground(ThemeConstants.CYAN_HIGHLIGHT);
        gridCard.add(gridHeading, BorderLayout.NORTH);

        gridPanel = new GridPanel(game.getHumanPlayer().getBoard(), true, true);
        gridPanel.setPreferredSize(new Dimension(440, 440));
        gridPanel.setOnCellHovered(this::handleGridHover);
        gridPanel.setOnCellClicked(this::handleGridClick);
        gridPanel.setOnRightClick(this::toggleOrientation);
        gridCard.add(gridPanel, BorderLayout.CENTER);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.65;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 0, 16);
        centerArea.add(gridCard, gbc);

        // Right Sidebar: Ship selection + controls
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(ThemeConstants.PANEL_NAVY_BG);
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeConstants.GRID_LINE, 1),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)
        ));
        sidebar.setPreferredSize(new Dimension(320, 460));

        JLabel shipsTitle = new JLabel("SELECT VESSEL TO DEPLOY");
        shipsTitle.setFont(ThemeConstants.SECTION_FONT);
        shipsTitle.setForeground(ThemeConstants.CYAN_HIGHLIGHT);
        shipsTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(shipsTitle);

        sidebar.add(Box.createVerticalStrut(4));

        selectedShipLabel = new JLabel();
        selectedShipLabel.setFont(ThemeConstants.BODY_FONT);
        selectedShipLabel.setForeground(ThemeConstants.MUTED_TEXT);
        selectedShipLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(selectedShipLabel);

        sidebar.add(Box.createVerticalStrut(12));

        for (ShipType type : ShipType.values()) {
            NavalButton shipBtn = new NavalButton("", ThemeConstants.OCEAN_BLUE, ThemeConstants.GRID_LINE);
            shipBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            shipBtn.setPreferredSize(new Dimension(280, 40));
            shipBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
            shipBtn.addActionListener(e -> onShipButtonClicked(type));
            shipButtons.put(type, shipBtn);
            sidebar.add(shipBtn);
            sidebar.add(Box.createVerticalStrut(8));
        }

        sidebar.add(Box.createVerticalStrut(8));

        orientationButton = new NavalButton(
                "ORIENTATION: HORIZONTAL",
                ThemeConstants.CARD_NAVY_BG,
                ThemeConstants.CYAN_DIM
        );
        orientationButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        orientationButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        orientationButton.addActionListener(e -> toggleOrientation());
        sidebar.add(orientationButton);

        sidebar.add(Box.createVerticalStrut(10));

        JPanel quickActionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        quickActionRow.setOpaque(false);
        quickActionRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        NavalButton randomBtn = new NavalButton(
                "RANDOM PLACE",
                new Color(22, 78, 99),
                ThemeConstants.CYAN_DIM
        );
        randomBtn.setPreferredSize(new Dimension(136, 40));
        randomBtn.addActionListener(e -> handleRandomPlacement());

        NavalButton resetBtn = new NavalButton(
                "RESET",
                new Color(88, 28, 38),
                ThemeConstants.HIT_RED
        );
        resetBtn.setPreferredSize(new Dimension(136, 40));
        resetBtn.addActionListener(e -> handleResetPlacement());

        quickActionRow.add(randomBtn);
        quickActionRow.add(resetBtn);
        sidebar.add(quickActionRow);

        sidebar.add(Box.createVerticalGlue());
        sidebar.add(Box.createVerticalStrut(14));

        startBattleButton = new NavalButton(
                "START BATTLE",
                new Color(21, 128, 61),
                ThemeConstants.PLACEMENT_GREEN
        );
        startBattleButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        startBattleButton.setPreferredSize(new Dimension(280, 48));
        startBattleButton.setFont(new Font("SansSerif", Font.BOLD, 16));
        startBattleButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        startBattleButton.addActionListener(e -> {
            if (!game.isPlayerFleetReady()) {
                statusLabel.setText("Deploy all 5 ships before starting battle!");
                statusLabel.setForeground(ThemeConstants.WARNING_AMBER);
                return;
            }

            if (game.isOnlineMode()) {
                startBattleButton.setEnabled(false);
                startBattleButton.setText("WAITING FOR OPPONENT...");
                statusLabel.setText("Fleet locked! Waiting for opponent to finish deployment...");
                statusLabel.setForeground(ThemeConstants.CYAN_HIGHLIGHT);

                game.markLocalFleetReady();
                ((BattleshipFrame) navigator).sendNetworkMessage(
                        new NetworkMessage(NetworkMessage.Type.FLEET_READY)
                );

                if (game.areBothFleetsReady()) {
                    game.startOnlineBattle();
                    navigator.showGameScreen();
                }
            } else {
                handleStartBattle();
            }
        });
        sidebar.add(startBattleButton);

        GridBagConstraints sideGbc = new GridBagConstraints();
        sideGbc.gridx = 1;
        sideGbc.gridy = 0;
        sideGbc.weightx = 0.35;
        sideGbc.weighty = 1.0;
        sideGbc.fill = GridBagConstraints.BOTH;
        centerArea.add(sidebar, sideGbc);

        add(centerArea, BorderLayout.CENTER);

        // Bottom Status Banner
        statusLabel.setFont(ThemeConstants.BODY_BOLD_FONT);
        statusLabel.setForeground(ThemeConstants.WHITE_TEXT);
        statusLabel.setOpaque(true);
        statusLabel.setBackground(ThemeConstants.PANEL_NAVY_BG);
        statusLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeConstants.GRID_LINE),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        add(statusLabel, BorderLayout.SOUTH);

        refreshUI();
    }

    public void refreshForEntry() {
        gridPanel.setBoard(game.getHumanPlayer().getBoard());
        selectedShipType = ShipType.CARRIER;
        currentOrientation = Orientation.HORIZONTAL;
        lastHoveredCoord = null;
        startBattleButton.setText("START BATTLE");
        gridPanel.clearPreview();
        refreshUI();
    }

    private void onShipButtonClicked(ShipType type) {
        Ship ship = game.getHumanPlayer().getFleet().getShip(type);
        if (ship.isPlaced()) {
            game.removePlayerShip(type);
            statusLabel.setText("Removed " + type.getDisplayName() + ". Click the grid to reposition it.");
            statusLabel.setForeground(ThemeConstants.CYAN_DIM);
        }
        selectedShipType = type;
        refreshUI();
    }

    private void toggleOrientation() {
        currentOrientation = currentOrientation.toggle();
        orientationButton.setText("ORIENTATION: " + currentOrientation.getDisplayName().toUpperCase());
        if (lastHoveredCoord != null) {
            handleGridHover(lastHoveredCoord);
        }
    }

    private void handleGridHover(Coordinate coord) {
        lastHoveredCoord = coord;
        if (coord == null || selectedShipType == null) {
            gridPanel.clearPreview();
            return;
        }
        Board board = game.getHumanPlayer().getBoard();
        if (board.getFleet().getShip(selectedShipType).isPlaced()) {
            gridPanel.clearPreview();
            return;
        }
        List<Coordinate> coords = board.computeCoordinates(selectedShipType, coord, currentOrientation);
        if (coords.isEmpty()) {
            gridPanel.setPreview(List.of(coord), false);
        } else {
            boolean valid = board.canPlaceShip(selectedShipType, coord, currentOrientation);
            gridPanel.setPreview(coords, valid);
        }
    }

    private void handleGridClick(Coordinate coord) {
        if (selectedShipType == null) {
            statusLabel.setText("All ships placed! Click Start Battle or click a ship in the list to move it.");
            statusLabel.setForeground(ThemeConstants.PLACEMENT_GREEN);
            return;
        }

        try {
            game.placePlayerShip(selectedShipType, coord, currentOrientation);
            statusLabel.setText(game.getStatusMessage());
            statusLabel.setForeground(ThemeConstants.PLACEMENT_GREEN);
            selectNextUnplacedShip();
            gridPanel.clearPreview();
            refreshUI();
        } catch (InvalidPlacementException ex) {
            statusLabel.setText("Invalid placement: " + ex.getMessage());
            statusLabel.setForeground(ThemeConstants.HIT_RED);
        }
    }

    private void handleRandomPlacement() {
        try {
            game.autoPlacePlayerFleet();
            selectedShipType = null;
            gridPanel.clearPreview();
            statusLabel.setText(game.getStatusMessage());
            statusLabel.setForeground(ThemeConstants.PLACEMENT_GREEN);
            refreshUI();
        } catch (InvalidPlacementException ex) {
            statusLabel.setText("Random placement failed: " + ex.getMessage());
            statusLabel.setForeground(ThemeConstants.HIT_RED);
        }
    }

    private void handleResetPlacement() {
        game.resetPlayerFleet();
        selectedShipType = ShipType.CARRIER;
        gridPanel.clearPreview();
        statusLabel.setText(game.getStatusMessage());
        statusLabel.setForeground(ThemeConstants.WHITE_TEXT);
        refreshUI();
    }

    private void handleStartBattle() {
        try {
            game.startBattle();
            navigator.showGameScreen();
        } catch (InvalidPlacementException ex) {
            statusLabel.setText(ex.getMessage());
            statusLabel.setForeground(ThemeConstants.HIT_RED);
        }
    }

    private void selectNextUnplacedShip() {
        selectedShipType = null;
        for (ShipType type : ShipType.values()) {
            if (!game.getHumanPlayer().getFleet().getShip(type).isPlaced()) {
                selectedShipType = type;
                break;
            }
        }
    }

    private void refreshUI() {
        for (ShipType type : ShipType.values()) {
            Ship ship = game.getHumanPlayer().getFleet().getShip(type);
            NavalButton btn = shipButtons.get(type);
            boolean placed = ship.isPlaced();
            boolean selected = type == selectedShipType;

            String suffix = placed ? " [PLACED - Click to Move]" : " (" + type.getSize() + " cells)";
            btn.setText(type.getDisplayName() + suffix);

            if (placed) {
                btn.setColors(new Color(20, 83, 45), ThemeConstants.PLACEMENT_GREEN);
            } else if (selected) {
                btn.setColors(new Color(14, 116, 144), ThemeConstants.CYAN_HIGHLIGHT);
            } else {
                btn.setColors(ThemeConstants.OCEAN_BLUE, ThemeConstants.GRID_LINE);
            }
        }

        orientationButton.setText("ORIENTATION: " + currentOrientation.getDisplayName().toUpperCase());

        if (selectedShipType != null) {
            selectedShipLabel.setText("Active: " + selectedShipType.getDisplayName()
                    + " (" + selectedShipType.getSize() + " cells)");
        } else {
            selectedShipLabel.setText("All 5 vessels deployed!");
        }

        boolean ready = game.isPlayerFleetReady();
        boolean waiting = "WAITING FOR OPPONENT...".equals(startBattleButton.getText());
        startBattleButton.setEnabled(ready && !waiting);
        gridPanel.repaint();
    }
}
