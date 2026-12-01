package com.battleship.model;

/**
 * Supported AI difficulty levels.
 */
public enum Difficulty {
    EASY("Easy", "Random naval strikes across open waters"),
    MEDIUM("Medium", "Hunt-and-target around confirmed hits"),
    HARD("Hard", "Probability heatmap with axis-locked pursuit");

    private final String label;
    private final String description;

    Difficulty(String label, String description) {
        this.label = label;
        this.description = description;
    }

    public String getLabel() {
        return label;
    }

    public String getDescription() {
        return description;
    }
}
