package com.battleship.ui;

import com.battleship.game.Game;
import com.battleship.model.Difficulty;
import com.battleship.util.ThemeConstants;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.RenderingHints;
import java.net.InetAddress;
import java.net.URL;
import java.util.EnumMap;
import java.util.Map;

/**
 * Welcome / Home screen featuring an animated naval radar sweep background,
 * difficulty selector, online multiplayer actions, and instructions modal.
 */
public class HomePanel extends JPanel {

    private final Game game;
    private final NavigableFrame navigator;
    private final Map<Difficulty, NavalButton> difficultyButtons = new EnumMap<>(Difficulty.class);
    private final JLabel difficultyDescriptionLabel;
    private final Timer radarTimer;
    private double radarAngleDegrees = 0.0;
    private Image emblemImage;

    public HomePanel(Game game, NavigableFrame navigator) {
        this.game = game;
        this.navigator = navigator;
        this.difficultyDescriptionLabel = new JLabel("", SwingConstants.CENTER);

        loadEmblemAsset();
        setLayout(new GridBagLayout());
        setBackground(ThemeConstants.DARK_NAVY_BG);

        JPanel centerCard = buildCenterCard();
        add(centerCard);

        radarTimer = new Timer(40, e -> {
            if (isShowing()) {
                radarAngleDegrees = (radarAngleDegrees + 1.8) % 360.0;
                repaint();
            }
        });
        radarTimer.start();
    }

    private void loadEmblemAsset() {
        URL resource = getClass().getResource("/assets/naval_emblem.png");
        if (resource != null) {
            ImageIcon icon = new ImageIcon(resource);
            emblemImage = icon.getImage().getScaledInstance(72, 72, Image.SCALE_SMOOTH);
        }
    }

    private JPanel buildCenterCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(new Color(11, 25, 49, 232));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeConstants.GRID_LINE, 2),
                BorderFactory.createEmptyBorder(34, 48, 34, 48)
        ));

        if (emblemImage != null) {
            JLabel emblemLabel = new JLabel(new ImageIcon(emblemImage));
            emblemLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            card.add(emblemLabel);
            card.add(Box.createVerticalStrut(10));
        }

        JLabel subtitleTop = new JLabel("NAVAL WARFARE");
        subtitleTop.setFont(ThemeConstants.SUBTITLE_FONT);
        subtitleTop.setForeground(ThemeConstants.CYAN_HIGHLIGHT);
        subtitleTop.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(subtitleTop);

        card.add(Box.createVerticalStrut(6));

        JLabel titleLabel = new JLabel("BATTLESHIP");
        titleLabel.setFont(ThemeConstants.TITLE_FONT);
        titleLabel.setForeground(ThemeConstants.WHITE_TEXT);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(titleLabel);

        JLabel editionLabel = new JLabel("DEEP STRIKE");
        editionLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        editionLabel.setForeground(ThemeConstants.MISS_LIGHT_BLUE);
        editionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(editionLabel);

        card.add(Box.createVerticalStrut(24));

        JLabel diffHeading = new JLabel("SELECT DIFFICULTY MODE");
        diffHeading.setFont(new Font("SansSerif", Font.BOLD, 12));
        diffHeading.setForeground(ThemeConstants.MUTED_TEXT);
        diffHeading.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(diffHeading);

        card.add(Box.createVerticalStrut(10));

        JPanel difficultyRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        difficultyRow.setOpaque(false);
        for (Difficulty diff : Difficulty.values()) {
            NavalButton btn = new NavalButton(
                    diff.getLabel(),
                    ThemeConstants.OCEAN_BLUE,
                    ThemeConstants.GRID_LINE
            );
            btn.setPreferredSize(new Dimension(112, 38));
            btn.addActionListener(e -> {
                game.setDifficulty(diff);
                refreshDifficultySelection();
            });
            difficultyButtons.put(diff, btn);
            difficultyRow.add(btn);
        }
        difficultyRow.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(difficultyRow);

        card.add(Box.createVerticalStrut(8));

        difficultyDescriptionLabel.setFont(ThemeConstants.BODY_FONT);
        difficultyDescriptionLabel.setForeground(ThemeConstants.CYAN_DIM);
        difficultyDescriptionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(difficultyDescriptionLabel);

        refreshDifficultySelection();

        card.add(Box.createVerticalStrut(26));

        NavalButton playButton = new NavalButton(
                "PLAY",
                new Color(14, 116, 144),
                ThemeConstants.CYAN_HIGHLIGHT
        );
        playButton.setPreferredSize(new Dimension(260, 48));
        playButton.setMaximumSize(new Dimension(260, 48));
        playButton.setFont(new Font("SansSerif", Font.BOLD, 16));
        playButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        playButton.addActionListener(e -> {
            game.disableOnlineMode();
            game.beginPlacementPhase();
            navigator.showPlacementScreen();
        });
        card.add(playButton);

        card.add(Box.createVerticalStrut(12));

        JPanel onlineRow = new JPanel(new GridLayout(1, 2, 10, 0));
        onlineRow.setOpaque(false);
        onlineRow.setPreferredSize(new Dimension(260, 42));
        onlineRow.setMaximumSize(new Dimension(260, 42));
        onlineRow.setAlignmentX(Component.CENTER_ALIGNMENT);

        NavalButton hostBtn = new NavalButton("HOST ONLINE", ThemeConstants.OCEAN_BLUE, ThemeConstants.CYAN_DIM);
        hostBtn.addActionListener(e -> {
            try {
                String ip = InetAddress.getLocalHost().getHostAddress();
                ((BattleshipFrame) navigator).hostOnlineGame();
                JOptionPane.showMessageDialog(this,
                        "Hosting on IP: " + ip + " (Port 5050)\nWaiting for opponent to join...",
                        "Host Online Match", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                ((BattleshipFrame) navigator).hostOnlineGame();
            }
        });

        NavalButton joinBtn = new NavalButton("JOIN ONLINE", ThemeConstants.OCEAN_BLUE, ThemeConstants.CYAN_DIM);
        joinBtn.addActionListener(e -> {
            String ip = JOptionPane.showInputDialog(this, "Enter Host IP Address:", "127.0.0.1");
            if (ip != null && !ip.isBlank()) {
                ((BattleshipFrame) navigator).joinOnlineGame(ip.trim());
            }
        });

        onlineRow.add(hostBtn);
        onlineRow.add(joinBtn);
        card.add(onlineRow);

        card.add(Box.createVerticalStrut(12));

        NavalButton instructionsButton = new NavalButton(
                "INSTRUCTIONS",
                ThemeConstants.CARD_NAVY_BG,
                ThemeConstants.GRID_LINE
        );
        instructionsButton.setPreferredSize(new Dimension(260, 42));
        instructionsButton.setMaximumSize(new Dimension(260, 42));
        instructionsButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        instructionsButton.addActionListener(e -> showInstructionsDialog());
        card.add(instructionsButton);

        card.add(Box.createVerticalStrut(12));

        NavalButton exitButton = new NavalButton(
                "EXIT",
                new Color(88, 28, 38),
                ThemeConstants.HIT_RED
        );
        exitButton.setPreferredSize(new Dimension(260, 42));
        exitButton.setMaximumSize(new Dimension(260, 42));
        exitButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        exitButton.addActionListener(e -> System.exit(0));
        card.add(exitButton);

        return card;
    }

    public void refreshDifficultySelection() {
        Difficulty selected = game.getDifficulty();
        for (Map.Entry<Difficulty, NavalButton> entry : difficultyButtons.entrySet()) {
            boolean isSelected = entry.getKey() == selected;
            entry.getValue().setColors(
                    isSelected ? new Color(14, 116, 144) : ThemeConstants.OCEAN_BLUE,
                    isSelected ? ThemeConstants.CYAN_HIGHLIGHT : ThemeConstants.GRID_LINE
            );
        }
        difficultyDescriptionLabel.setText(selected.getDescription());
    }

    private void showInstructionsDialog() {
        JDialog dialog = new JDialog(
                SwingUtilities.getWindowAncestor(this),
                "Naval Tactical Briefing — Instructions"
        );
        dialog.setModal(true);
        dialog.setSize(540, 440);
        dialog.setLocationRelativeTo(this);

        JPanel content = new JPanel(new BorderLayout(12, 12));
        content.setBackground(ThemeConstants.DARK_NAVY_BG);
        content.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        JLabel header = new JLabel("HOW TO PLAY BATTLESHIP: DEEP STRIKE");
        header.setFont(ThemeConstants.SECTION_FONT);
        header.setForeground(ThemeConstants.CYAN_HIGHLIGHT);
        content.add(header, BorderLayout.NORTH);

        JTextArea textArea = new JTextArea(
                """
                1. DEPLOY YOUR FLEET (10x10 GRID)
                   • Carrier (5 cells)   • Battleship (4 cells)
                   • Cruiser (3 cells)   • Submarine (3 cells)
                   • Destroyer (2 cells)

                2. MANUAL OR RANDOM PLACEMENT
                   • Select a ship, toggle Horizontal/Vertical (or right-click),
                     and click your grid to deploy it.
                   • Click an already-placed ship in the sidebar to reposition it,
                     or click Random Placement to deploy automatically.

                3. NAVAL COMBAT
                   • Click any sector on the Enemy Waters grid to fire.
                   • Red X marks a confirmed HIT; Light Blue marks a MISS.
                   • You cannot fire at the same sector twice.
                   • Sink all 5 enemy vessels before your fleet is destroyed!

                4. SOLO & ONLINE MODES
                   • Easy / Medium / Hard: Single-player tactical campaign.
                   • Host Online / Join Online: 2-player LAN/IP match on Port 5050.
                """
        );
        textArea.setEditable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setFont(ThemeConstants.BODY_FONT);
        textArea.setForeground(ThemeConstants.WHITE_TEXT);
        textArea.setBackground(ThemeConstants.PANEL_NAVY_BG);
        textArea.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(ThemeConstants.GRID_LINE));
        content.add(scrollPane, BorderLayout.CENTER);

        NavalButton closeBtn = new NavalButton(
                "ROGER THAT",
                new Color(14, 116, 144),
                ThemeConstants.CYAN_HIGHLIGHT
        );
        closeBtn.setPreferredSize(new Dimension(150, 38));
        closeBtn.addActionListener(e -> dialog.dispose());
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setOpaque(false);
        footer.add(closeBtn);
        content.add(footer, BorderLayout.SOUTH);

        dialog.setContentPane(content);
        dialog.setVisible(true);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        GradientPaint bgGrad = new GradientPaint(
                0, 0, new Color(5, 13, 28),
                0, h, new Color(12, 34, 66)
        );
        g2.setPaint(bgGrad);
        g2.fillRect(0, 0, w, h);

        g2.setColor(new Color(30, 74, 122, 42));
        for (int x = 0; x < w; x += 48) {
            g2.drawLine(x, 0, x, h);
        }
        for (int y = 0; y < h; y += 48) {
            g2.drawLine(0, y, w, y);
        }

        int cx = w / 2;
        int cy = h / 2;
        int maxRadius = Math.min(w, h) / 2 + 80;

        g2.setStroke(new BasicStroke(1.2f));
        for (int r = 110; r <= maxRadius; r += 110) {
            g2.setColor(new Color(0, 212, 255, 32));
            g2.drawOval(cx - r, cy - r, r * 2, r * 2);
        }

        double rad = Math.toRadians(radarAngleDegrees);
        int beamX = cx + (int) (Math.cos(rad) * maxRadius);
        int beamY = cy + (int) (Math.sin(rad) * maxRadius);
        g2.setColor(new Color(0, 212, 255, 70));
        g2.setStroke(new BasicStroke(2.4f));
        g2.drawLine(cx, cy, beamX, beamY);

        g2.setColor(new Color(0, 212, 255, 18));
        int arcStart = (int) Math.round(-radarAngleDegrees);
        g2.fillArc(cx - maxRadius, cy - maxRadius, maxRadius * 2, maxRadius * 2, arcStart, 28);

        g2.dispose();
    }
}