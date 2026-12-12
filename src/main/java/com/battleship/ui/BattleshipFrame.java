package com.battleship.ui;

import com.battleship.game.Game;
import com.battleship.model.Difficulty;
import com.battleship.network.NetworkManager;
import com.battleship.network.NetworkMessage;
import com.battleship.util.ThemeConstants;

import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.net.URL;

/**
 * Primary Swing application window managing screen transitions via CardLayout.
 */
public class BattleshipFrame extends JFrame implements NavigableFrame {

    private static final String CARD_HOME = "HOME";
    private static final String CARD_PLACEMENT = "PLACEMENT";
    private static final String CARD_GAME = "GAME";
    private static final String CARD_GAME_OVER = "GAME_OVER";

    private final Game game;
    private final CardLayout cardLayout;
    private final JPanel rootContainer;

    private final HomePanel homePanel;
    private final PlacementPanel placementPanel;
    private final GamePanel gamePanel;
    private final GameOverPanel gameOverPanel;

    private NetworkManager networkManager;

    public BattleshipFrame() {
        super("BATTLESHIP: DEEP STRIKE — Naval Warfare");
        this.game = new Game(Difficulty.MEDIUM);
        this.cardLayout = new CardLayout();
        this.rootContainer = new JPanel(cardLayout);
        this.rootContainer.setBackground(ThemeConstants.DARK_NAVY_BG);

        this.homePanel = new HomePanel(game, this);
        this.placementPanel = new PlacementPanel(game, this);
        this.gamePanel = new GamePanel(game, this);
        this.gameOverPanel = new GameOverPanel(game, this);

        rootContainer.add(homePanel, CARD_HOME);
        rootContainer.add(placementPanel, CARD_PLACEMENT);
        rootContainer.add(gamePanel, CARD_GAME);
        rootContainer.add(gameOverPanel, CARD_GAME_OVER);

        setContentPane(rootContainer);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(960, 680));
        setPreferredSize(new Dimension(1180, 780));

        URL iconUrl = getClass().getResource("/assets/naval_emblem.png");
        if (iconUrl != null) {
            setIconImage(new ImageIcon(iconUrl).getImage());
        }

        pack();
        setLocationRelativeTo(null);
        showHomeScreen();
    }

    public void hostOnlineGame() {
        initNetworkManager(true);
        networkManager.startHost(5050);
    }

    public void joinOnlineGame(String hostIp) {
        initNetworkManager(false);
        networkManager.connectToHost(hostIp, 5050);
    }

    public void sendNetworkMessage(NetworkMessage msg) {
        if (networkManager != null) {
            networkManager.send(msg);
        }
    }

    private void initNetworkManager(boolean isHost) {
        if (networkManager != null) {
            networkManager.close();
        }
        networkManager = new NetworkManager(
                this::handleNetworkMessage,
                () -> {
                    game.enableOnlineMode(isHost);
                    showPlacementScreen();
                },
                error -> JOptionPane.showMessageDialog(
                        this, error, "Network Error", JOptionPane.ERROR_MESSAGE
                )
        );
    }

    private void handleNetworkMessage(NetworkMessage msg) {
        switch (msg.getType()) {
            case FLEET_READY -> {
                game.markRemoteFleetReady();
                if (game.areBothFleetsReady()) {
                    game.startOnlineBattle();
                    showGameScreen();
                }
            }
            case FIRE -> gamePanel.onRemoteFireReceived(msg.getCoordinate());
            case ATTACK_RESULT -> gamePanel.onRemoteAttackResultReceived(
                    msg.getCoordinate(), msg.getOutcome(), msg.getSunkShipType(), msg.isAllShipsSunk()
            );
            case DISCONNECT -> {
                JOptionPane.showMessageDialog(this, "Opponent disconnected.");
                game.disableOnlineMode();
                showHomeScreen();
            }
        }
    }

    @Override
    public void showHomeScreen() {
        gamePanel.stopTimers();
        homePanel.refreshDifficultySelection();
        cardLayout.show(rootContainer, CARD_HOME);
    }

    @Override
    public void showPlacementScreen() {
        gamePanel.stopTimers();
        placementPanel.refreshForEntry();
        cardLayout.show(rootContainer, CARD_PLACEMENT);
    }

    @Override
    public void showGameScreen() {
        gamePanel.refreshForBattleStart();
        cardLayout.show(rootContainer, CARD_GAME);
    }

    @Override
    public void showGameOverScreen() {
        gamePanel.stopTimers();
        gameOverPanel.refreshStatistics();
        cardLayout.show(rootContainer, CARD_GAME_OVER);
    }
}