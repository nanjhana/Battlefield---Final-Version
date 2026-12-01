package com.battleship.model;

/**
 * Ship placement orientation on the 10x10 grid.
 */
public enum Orientation {
    HORIZONTAL("Horizontal"),
    VERTICAL("Vertical");

    private final String displayName;

    Orientation(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Orientation toggle() {
        return this == HORIZONTAL ? VERTICAL : HORIZONTAL;
    }
}
