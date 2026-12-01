package com.battleship.ui;

/**
 * Navigation contract for switching between Battleship screens.
 */
public interface NavigableFrame {

    void showHomeScreen();

    void showPlacementScreen();

    void showGameScreen();

    void showGameOverScreen();
}
