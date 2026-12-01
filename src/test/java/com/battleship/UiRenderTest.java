package com.battleship;

import com.battleship.exception.AlreadyAttackedException;
import com.battleship.exception.InvalidPlacementException;
import com.battleship.game.Game;
import com.battleship.model.Coordinate;
import com.battleship.model.Difficulty;
import com.battleship.ui.GameOverPanel;
import com.battleship.ui.GamePanel;
import com.battleship.ui.HomePanel;
import com.battleship.ui.NavigableFrame;
import com.battleship.ui.PlacementPanel;
import org.junit.jupiter.api.Test;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class UiRenderTest {

    @Test
    void allSwingPanelsLayoutAndPaintWithoutErrors()
            throws InvalidPlacementException, AlreadyAttackedException {
        Game game = new Game(Difficulty.HARD);
        NavigableFrame dummyNav = new NavigableFrame() {
            @Override
            public void showHomeScreen() {
            }

            @Override
            public void showPlacementScreen() {
            }

            @Override
            public void showGameScreen() {
            }

            @Override
            public void showGameOverScreen() {
            }
        };

        HomePanel homePanel = new HomePanel(game, dummyNav);
        PlacementPanel placementPanel = new PlacementPanel(game, dummyNav);
        GamePanel gamePanel = new GamePanel(game, dummyNav);
        GameOverPanel gameOverPanel = new GameOverPanel(game, dummyNav);

        game.beginPlacementPhase();
        placementPanel.refreshForEntry();
        game.autoPlacePlayerFleet();
        game.startBattle();
        gamePanel.refreshForBattleStart();
        game.performHumanAttack(new Coordinate(0, 0));
        game.performComputerAttack();
        gameOverPanel.refreshStatistics();

        BufferedImage canvas = new BufferedImage(1180, 780, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = canvas.createGraphics();

        assertDoesNotThrow(() -> {
            homePanel.setSize(1180, 780);
            homePanel.doLayout();
            homePanel.paint(g2);

            placementPanel.setSize(1180, 780);
            placementPanel.doLayout();
            placementPanel.paint(g2);

            gamePanel.setSize(1180, 780);
            gamePanel.doLayout();
            gamePanel.paint(g2);

            gameOverPanel.setSize(1180, 780);
            gameOverPanel.doLayout();
            gameOverPanel.paint(g2);
        });

        g2.dispose();
        gamePanel.stopTimers();
    }
}
