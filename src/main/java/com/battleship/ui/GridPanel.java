package com.battleship.ui;

import com.battleship.model.Board;
import com.battleship.model.Cell;
import com.battleship.model.CellState;
import com.battleship.model.Coordinate;
import com.battleship.model.Ship;
import com.battleship.util.ThemeConstants;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Custom-painted 10x10 naval grid component supporting ship rendering,
 * placement previews, hit/miss markers, hover highlights, and click callbacks.
 */
public class GridPanel extends JPanel {

    private static final int HEADER_OFFSET = 28;

    private Board board;
    private boolean revealShips;
    private boolean interactive;

    private Coordinate hoveredCoordinate;
    private Set<Coordinate> previewCoordinates = Collections.emptySet();
    private boolean previewValid = true;

    private Consumer<Coordinate> onCellClicked;
    private Consumer<Coordinate> onCellHovered;
    private Runnable onRightClick;

    public GridPanel(Board board, boolean revealShips, boolean interactive) {
        this.board = board;
        this.revealShips = revealShips;
        this.interactive = interactive;

        setOpaque(false);
        setPreferredSize(new Dimension(380, 380));
        setMinimumSize(new Dimension(280, 280));
        updateCursor();

        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                if (!GridPanel.this.interactive) {
                    return;
                }
                Coordinate coord = pointToCoordinate(e.getX(), e.getY());
                if ((coord == null && hoveredCoordinate != null)
                        || (coord != null && !coord.equals(hoveredCoordinate))) {
                    hoveredCoordinate = coord;
                    if (onCellHovered != null) {
                        onCellHovered.accept(coord);
                    }
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (hoveredCoordinate != null) {
                    hoveredCoordinate = null;
                    if (onCellHovered != null) {
                        onCellHovered.accept(null);
                    }
                    repaint();
                }
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (!GridPanel.this.interactive) {
                    return;
                }
                if (SwingUtilities.isRightMouseButton(e)) {
                    if (onRightClick != null) {
                        onRightClick.run();
                    }
                    return;
                }
                Coordinate coord = pointToCoordinate(e.getX(), e.getY());
                if (coord != null && onCellClicked != null) {
                    onCellClicked.accept(coord);
                }
            }
        };

        addMouseMotionListener(mouseHandler);
        addMouseListener(mouseHandler);
    }

    public void setBoard(Board board) {
        this.board = board;
        repaint();
    }

    public void setInteractive(boolean interactive) {
        this.interactive = interactive;
        if (!interactive) {
            hoveredCoordinate = null;
        }
        updateCursor();
        repaint();
    }

    public void setPreview(List<Coordinate> coords, boolean valid) {
        if (coords == null || coords.isEmpty()) {
            this.previewCoordinates = Collections.emptySet();
        } else {
            this.previewCoordinates = new HashSet<>(coords);
        }
        this.previewValid = valid;
        repaint();
    }

    public void clearPreview() {
        this.previewCoordinates = Collections.emptySet();
        repaint();
    }

    public void setOnCellClicked(Consumer<Coordinate> onCellClicked) {
        this.onCellClicked = onCellClicked;
    }

    public void setOnCellHovered(Consumer<Coordinate> onCellHovered) {
        this.onCellHovered = onCellHovered;
    }

    public void setOnRightClick(Runnable onRightClick) {
        this.onRightClick = onRightClick;
    }

    private void updateCursor() {
        setCursor(interactive
                ? Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR)
                : Cursor.getDefaultCursor());
    }

    private GridGeometry computeGeometry() {
        int availableW = Math.max(120, getWidth() - HEADER_OFFSET - 8);
        int availableH = Math.max(120, getHeight() - HEADER_OFFSET - 8);
        int gridPixels = Math.min(availableW, availableH);
        int cellSize = Math.max(12, gridPixels / Board.SIZE);
        int totalGridSize = cellSize * Board.SIZE;
        int originX = (getWidth() - (HEADER_OFFSET + totalGridSize)) / 2 + HEADER_OFFSET;
        int originY = (getHeight() - (HEADER_OFFSET + totalGridSize)) / 2 + HEADER_OFFSET;
        return new GridGeometry(originX, originY, cellSize, totalGridSize);
    }

    private Coordinate pointToCoordinate(int px, int py) {
        GridGeometry geom = computeGeometry();
        int relX = px - geom.originX;
        int relY = py - geom.originY;
        if (relX < 0 || relY < 0 || relX >= geom.totalGridSize || relY >= geom.totalGridSize) {
            return null;
        }
        int col = relX / geom.cellSize;
        int row = relY / geom.cellSize;
        if (!Coordinate.isValid(row, col)) {
            return null;
        }
        return new Coordinate(row, col);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        GridGeometry geom = computeGeometry();
        drawHeaders(g2, geom);
        drawCells(g2, geom);
        drawGridBorder(g2, geom);

        g2.dispose();
    }

    private void drawHeaders(Graphics2D g2, GridGeometry geom) {
        g2.setFont(new Font("Monospaced", Font.BOLD, Math.max(11, geom.cellSize / 3)));
        g2.setColor(ThemeConstants.CYAN_DIM);
        FontMetrics fm = g2.getFontMetrics();

        for (int col = 0; col < Board.SIZE; col++) {
            String letter = String.valueOf((char) ('A' + col));
            int textW = fm.stringWidth(letter);
            int x = geom.originX + col * geom.cellSize + (geom.cellSize - textW) / 2;
            int y = geom.originY - 8;
            g2.drawString(letter, x, y);
        }

        for (int row = 0; row < Board.SIZE; row++) {
            String number = String.valueOf(row + 1);
            int textW = fm.stringWidth(number);
            int x = geom.originX - textW - 8;
            int y = geom.originY + row * geom.cellSize + (geom.cellSize + fm.getAscent()) / 2 - 2;
            g2.drawString(number, x, y);
        }
    }

    private void drawCells(Graphics2D g2, GridGeometry geom) {
        if (board == null) {
            return;
        }

        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                int x = geom.originX + col * geom.cellSize;
                int y = geom.originY + row * geom.cellSize;
                int s = geom.cellSize;

                Cell cell = board.getCell(row, col);
                Coordinate coord = cell.getCoordinate();

                // Base ocean cell fill with subtle checkerboard wave variation
                g2.setColor((row + col) % 2 == 0 ? ThemeConstants.OCEAN_BLUE : ThemeConstants.OCEAN_BLUE_ALT);
                g2.fillRect(x, y, s, s);

                // Ship hull rendering (shown for own fleet or when an enemy ship is completely sunk)
                boolean showSunkEnemyShip = !revealShips && cell.hasShip() && cell.getShip().isSunk();
                if ((revealShips && cell.hasShip()) || showSunkEnemyShip) {
                    drawShipCell(g2, x, y, s, cell.getShip());
                }

                // Placement hover preview
                if (previewCoordinates.contains(coord)) {
                    g2.setColor(previewValid
                            ? ThemeConstants.PLACEMENT_GREEN_FILL
                            : ThemeConstants.INVALID_RED_FILL);
                    g2.fillRect(x + 1, y + 1, s - 2, s - 2);
                    g2.setColor(previewValid ? ThemeConstants.PLACEMENT_GREEN : ThemeConstants.HIT_RED);
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawRect(x + 2, y + 2, s - 4, s - 4);
                    g2.setStroke(new BasicStroke(1f));
                }

                // Attack markers
                if (cell.getState() == CellState.HIT) {
                    drawHitMarker(g2, x, y, s);
                } else if (cell.getState() == CellState.MISS) {
                    drawMissMarker(g2, x, y, s);
                }

                // Interactive hover highlight
                if (interactive && coord.equals(hoveredCoordinate) && previewCoordinates.isEmpty()) {
                    g2.setColor(new Color(0, 212, 255, 60));
                    g2.fillRect(x + 1, y + 1, s - 2, s - 2);
                    g2.setColor(ThemeConstants.CYAN_HIGHLIGHT);
                    g2.setStroke(new BasicStroke(1.8f));
                    g2.drawRect(x + 1, y + 1, s - 3, s - 3);
                    g2.setStroke(new BasicStroke(1f));
                }

                // Crisp gridlines
                g2.setColor(ThemeConstants.GRID_LINE);
                g2.drawRect(x, y, s, s);
            }
        }
    }

    private void drawShipCell(Graphics2D g2, int x, int y, int s, Ship ship) {
        int pad = Math.max(2, s / 10);
        Color hullColor = ship.isSunk() ? ThemeConstants.SUNK_SHIP_HULL : ThemeConstants.SHIP_HULL;
        Color borderColor = ship.isSunk() ? ThemeConstants.HIT_RED : ThemeConstants.SHIP_HULL_BORDER;

        g2.setColor(hullColor);
        g2.fillRoundRect(x + pad, y + pad, s - pad * 2, s - pad * 2, 6, 6);
        g2.setColor(borderColor);
        g2.drawRoundRect(x + pad, y + pad, s - pad * 2, s - pad * 2, 6, 6);
    }

    private void drawHitMarker(Graphics2D g2, int x, int y, int s) {
        int pad = Math.max(5, s / 5);
        g2.setColor(new Color(239, 68, 68, 85));
        g2.fillRect(x + 1, y + 1, s - 2, s - 2);

        g2.setColor(ThemeConstants.HIT_RED);
        g2.setStroke(new BasicStroke(Math.max(2.2f, s / 12f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(x + pad, y + pad, x + s - pad, y + s - pad);
        g2.drawLine(x + s - pad, y + pad, x + pad, y + s - pad);

        int dotSize = Math.max(4, s / 5);
        g2.setColor(Color.WHITE);
        g2.fillOval(x + (s - dotSize) / 2, y + (s - dotSize) / 2, dotSize, dotSize);
        g2.setStroke(new BasicStroke(1f));
    }

    private void drawMissMarker(Graphics2D g2, int x, int y, int s) {
        int diameter = Math.max(8, s / 3);
        int cx = x + (s - diameter) / 2;
        int cy = y + (s - diameter) / 2;

        g2.setColor(new Color(125, 211, 252, 45));
        g2.fillRect(x + 1, y + 1, s - 2, s - 2);

        g2.setColor(ThemeConstants.MISS_LIGHT_BLUE);
        g2.fillOval(cx, cy, diameter, diameter);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawOval(cx - 3, cy - 3, diameter + 6, diameter + 6);
        g2.setStroke(new BasicStroke(1f));
    }

    private void drawGridBorder(Graphics2D g2, GridGeometry geom) {
        g2.setColor(ThemeConstants.CYAN_DIM);
        g2.setStroke(new BasicStroke(2f));
        g2.drawRect(geom.originX, geom.originY, geom.totalGridSize, geom.totalGridSize);
    }

    private record GridGeometry(int originX, int originY, int cellSize, int totalGridSize) {
    }
}
