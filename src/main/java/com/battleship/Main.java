package com.battleship;

import com.battleship.ui.BattleshipFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Application entry point for BATTLESHIP: DEEP STRIKE.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
                // Fallback to default Swing Look and Feel if unavailable.
            }
            BattleshipFrame frame = new BattleshipFrame();
            frame.setVisible(true);
        });
    }
}
