package com.lindentechlabs.matteovning.quiz;

public enum Difficulty {
    EASY("Lätt", "Tal upp till 10, små tabeller och kvadrater"),
    MEDIUM("Medel", "Tvåsiffriga tal, tabeller upp till 12, kuber"),
    HARD("Svår", "Tresiffriga tal, negativa svar och stora potenser");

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

    /**
     * Gräns för ett "snabbt" svar. Rätt svar under gränsen räknas som att man kan uppgiften;
     * rätt men långsamt gör att den fortsätter dyka upp.
     */
    public long fastMillis(Operation op) {
        switch (this) {
            case EASY:
                return op == Operation.ADD || op == Operation.SUBTRACT ? 4_000 : 5_000;
            case MEDIUM:
                switch (op) {
                    case ADD: case SUBTRACT: return 8_000;
                    case POWER: return 7_000;
                    default: return 6_000;
                }
            default:
                switch (op) {
                    case MULTIPLY: return 20_000;
                    case POWER: return 12_000;
                    default: return 15_000;
                }
        }
    }
}
