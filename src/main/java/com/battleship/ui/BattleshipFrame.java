package com.battleship.ui;

import com.battleship.game.Game;
import com.battleship.model.Difficulty;
import com.battleship.util.ThemeConstants;

import javax.swing.ImageIcon;
import javax.swing.JFrame;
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
