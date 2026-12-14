package com.lindentechlabs.matteovning.quiz;

public enum Difficulty {
    EASY("Lätt", "Tal 1–10, gångertabeller upp till 5"),
    MEDIUM("Medel", "Tvåsiffriga tal, gångertabeller upp till 12"),
    HARD("Svår", "Tresiffriga tal, negativa svar och större produkter");

    private final String label;
    private final String description;

    Difficulty(String label, String description) {
        this.label = label;
        this.description = description;
    }

    public String label() {
        return label;
    }

    public String description() {
        return description;
    }
}
