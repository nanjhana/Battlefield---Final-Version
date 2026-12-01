package com.battleship.ui;

import com.battleship.game.Game;
import com.battleship.game.GameStatistics;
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
import java.awt.GridBagLayout;
import java.awt.GridLayout;

/**
 * Game Over screen displaying victory/defeat banner, final score,
 * battle statistics, and Play Again / Main Menu actions.
 */
public class GameOverPanel extends JPanel {

    private final Game game;
    private final NavigableFrame navigator;

    private final JLabel outcomeBadgeLabel;
    private final JLabel titleLabel;
    private final JLabel subtitleLabel;
    private final JLabel scoreValueLabel;

    private final JLabel hitsValueLabel;
    private final JLabel missesValueLabel;
    private final JLabel accuracyValueLabel;
    private final JLabel shipsLeftValueLabel;
    private final JLabel aiHitsValueLabel;
    private final JLabel aiMissesValueLabel;

    public GameOverPanel(Game game, NavigableFrame navigator) {
        this.game = game;
        this.navigator = navigator;

        setLayout(new GridBagLayout());
        setBackground(ThemeConstants.DARK_NAVY_BG);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(ThemeConstants.PANEL_NAVY_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeConstants.GRID_LINE, 2),
                BorderFactory.createEmptyBorder(30, 44, 30, 44)
        ));

        outcomeBadgeLabel = new JLabel("BATTLE REPORT", SwingConstants.CENTER);
        outcomeBadgeLabel.setFont(ThemeConstants.MONO_FONT);
        outcomeBadgeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(outcomeBadgeLabel);

        card.add(Box.createVerticalStrut(8));

        titleLabel = new JLabel("VICTORY", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 44));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(titleLabel);

        subtitleLabel = new JLabel("", SwingConstants.CENTER);
        subtitleLabel.setFont(ThemeConstants.BODY_FONT);
        subtitleLabel.setForeground(ThemeConstants.MUTED_TEXT);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(subtitleLabel);

        card.add(Box.createVerticalStrut(20));

        // Final score hero panel
        JPanel scoreCard = new JPanel(new BorderLayout(4, 4));
        scoreCard.setBackground(ThemeConstants.CARD_NAVY_BG);
        scoreCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeConstants.CYAN_DIM),
                BorderFactory.createEmptyBorder(14, 24, 14, 24)
        ));
        scoreCard.setMaximumSize(new Dimension(480, 90));
        scoreCard.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel scoreTitle = new JLabel("FINAL SCORE", SwingConstants.CENTER);
        scoreTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
        scoreTitle.setForeground(ThemeConstants.CYAN_HIGHLIGHT);

        scoreValueLabel = new JLabel("0", SwingConstants.CENTER);
        scoreValueLabel.setFont(new Font("SansSerif", Font.BOLD, 34));
        scoreValueLabel.setForeground(ThemeConstants.WHITE_TEXT);

        scoreCard.add(scoreTitle, BorderLayout.NORTH);
        scoreCard.add(scoreValueLabel, BorderLayout.CENTER);
        card.add(scoreCard);

        card.add(Box.createVerticalStrut(18));

        // 2x3 Stats Grid
        JPanel statsGrid = new JPanel(new GridLayout(2, 3, 12, 12));
        statsGrid.setOpaque(false);
        statsGrid.setMaximumSize(new Dimension(520, 175));
        statsGrid.setAlignmentX(Component.CENTER_ALIGNMENT);

        hitsValueLabel = new JLabel("0", SwingConstants.CENTER);
        missesValueLabel = new JLabel("0", SwingConstants.CENTER);
        accuracyValueLabel = new JLabel("0%", SwingConstants.CENTER);
        shipsLeftValueLabel = new JLabel("0/5", SwingConstants.CENTER);
        aiHitsValueLabel = new JLabel("0", SwingConstants.CENTER);
        aiMissesValueLabel = new JLabel("0", SwingConstants.CENTER);

        statsGrid.add(createStatTile("YOUR HITS", hitsValueLabel, ThemeConstants.PLACEMENT_GREEN));
        statsGrid.add(createStatTile("YOUR MISSES", missesValueLabel, ThemeConstants.MISS_LIGHT_BLUE));
        statsGrid.add(createStatTile("ACCURACY", accuracyValueLabel, ThemeConstants.CYAN_HIGHLIGHT));
        statsGrid.add(createStatTile("SHIPS INTACT", shipsLeftValueLabel, ThemeConstants.WHITE_TEXT));
        statsGrid.add(createStatTile("ENEMY HITS", aiHitsValueLabel, ThemeConstants.HIT_RED));
        statsGrid.add(createStatTile("ENEMY MISSES", aiMissesValueLabel, ThemeConstants.MUTED_TEXT));

        card.add(statsGrid);

        card.add(Box.createVerticalStrut(24));

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        buttonRow.setOpaque(false);
        buttonRow.setAlignmentX(Component.CENTER_ALIGNMENT);

        NavalButton playAgainBtn = new NavalButton(
                "PLAY AGAIN",
                new Color(14, 116, 144),
                ThemeConstants.CYAN_HIGHLIGHT
        );
        playAgainBtn.setPreferredSize(new Dimension(190, 44));
        playAgainBtn.addActionListener(e -> {
            game.beginPlacementPhase();
            navigator.showPlacementScreen();
        });

        NavalButton menuBtn = new NavalButton(
                "MAIN MENU",
                ThemeConstants.CARD_NAVY_BG,
                ThemeConstants.GRID_LINE
        );
        menuBtn.setPreferredSize(new Dimension(190, 44));
        menuBtn.addActionListener(e -> navigator.showHomeScreen());

        buttonRow.add(playAgainBtn);
        buttonRow.add(menuBtn);
        card.add(buttonRow);

        add(card);
    }

    private JPanel createStatTile(String label, JLabel valueLabel, Color valueColor) {
        JPanel tile = new JPanel(new BorderLayout(4, 4));
        tile.setBackground(ThemeConstants.CARD_NAVY_BG);
        tile.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeConstants.GRID_LINE),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        JLabel title = new JLabel(label, SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 11));
        title.setForeground(ThemeConstants.MUTED_TEXT);

        valueLabel.setFont(ThemeConstants.STAT_VALUE_FONT);
        valueLabel.setForeground(valueColor);

        tile.add(title, BorderLayout.NORTH);
        tile.add(valueLabel, BorderLayout.CENTER);
        return tile;
    }

    public void refreshStatistics() {
        GameStatistics stats = game.getFinalStatistics();

        if (stats.isPlayerVictory()) {
            outcomeBadgeLabel.setText("MISSION ACCOMPLISHED — " + stats.getDifficulty().getLabel().toUpperCase() + " MODE");
            outcomeBadgeLabel.setForeground(ThemeConstants.CYAN_HIGHLIGHT);
            titleLabel.setText("VICTORY");
            titleLabel.setForeground(ThemeConstants.PLACEMENT_GREEN);
            subtitleLabel.setText("Enemy fleet neutralized. Waters secured, Admiral.");
        } else {
            outcomeBadgeLabel.setText("FLEET LOST — " + stats.getDifficulty().getLabel().toUpperCase() + " MODE");
            outcomeBadgeLabel.setForeground(ThemeConstants.WARNING_AMBER);
            titleLabel.setText("DEFEAT");
            titleLabel.setForeground(ThemeConstants.HIT_RED);
            subtitleLabel.setText(stats.getWinnerName() + " sank your remaining vessels.");
        }

        scoreValueLabel.setText(String.format("%,d", stats.getFinalScore()));
        hitsValueLabel.setText(String.valueOf(stats.getPlayerHits()));
        missesValueLabel.setText(String.valueOf(stats.getPlayerMisses()));
        accuracyValueLabel.setText(String.format("%.1f%%", stats.getPlayerAccuracy()));
        shipsLeftValueLabel.setText(stats.getPlayerShipsRemaining() + " / 5");
        aiHitsValueLabel.setText(String.valueOf(stats.getComputerHits()));
        aiMissesValueLabel.setText(String.valueOf(stats.getComputerMisses()));
    }
}
