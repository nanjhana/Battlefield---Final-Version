package com.battleship.util;

import java.awt.Color;
import java.awt.Font;

/**
 * Centralized color palette and typography constants for the naval warfare Swing UI.
 */
public final class ThemeConstants {

    public static final Color DARK_NAVY_BG = new Color(8, 19, 38);
    public static final Color PANEL_NAVY_BG = new Color(13, 30, 58);
    public static final Color CARD_NAVY_BG = new Color(17, 39, 74);
    public static final Color OCEAN_BLUE = new Color(15, 48, 87);
    public static final Color OCEAN_BLUE_ALT = new Color(19, 57, 102);
    public static final Color GRID_LINE = new Color(41, 96, 156);

    public static final Color CYAN_HIGHLIGHT = new Color(0, 212, 255);
    public static final Color CYAN_DIM = new Color(56, 189, 248);
    public static final Color WHITE_TEXT = new Color(244, 248, 255);
    public static final Color MUTED_TEXT = new Color(148, 179, 214);

    public static final Color HIT_RED = new Color(239, 68, 68);
    public static final Color HIT_RED_DARK = new Color(153, 27, 27);
    public static final Color MISS_LIGHT_BLUE = new Color(125, 211, 252);
    public static final Color PLACEMENT_GREEN = new Color(34, 197, 94);
    public static final Color PLACEMENT_GREEN_FILL = new Color(34, 197, 94, 110);
    public static final Color INVALID_RED_FILL = new Color(239, 68, 68, 110);

    public static final Color SHIP_HULL = new Color(100, 126, 158);
    public static final Color SHIP_HULL_BORDER = new Color(191, 219, 254);
    public static final Color SUNK_SHIP_HULL = new Color(92, 29, 36);
    public static final Color WARNING_AMBER = new Color(245, 158, 11);

    public static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 54);
    public static final Font SUBTITLE_FONT = new Font("SansSerif", Font.BOLD, 16);
    public static final Font HEADER_FONT = new Font("SansSerif", Font.BOLD, 24);
    public static final Font SECTION_FONT = new Font("SansSerif", Font.BOLD, 15);
    public static final Font BODY_FONT = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font BODY_BOLD_FONT = new Font("SansSerif", Font.BOLD, 14);
    public static final Font MONO_FONT = new Font("Monospaced", Font.BOLD, 13);
    public static final Font STAT_VALUE_FONT = new Font("SansSerif", Font.BOLD, 26);

    private ThemeConstants() {
    }
}
