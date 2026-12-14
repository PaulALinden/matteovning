package com.lindentechlabs.matteovning.quiz;

import java.util.List;
import java.util.Random;

/** Skapar slumpade uppgifter. Random injiceras så att generatorn går att testa deterministiskt. */
public final class QuestionGenerator {
    private final Random random;

    public QuestionGenerator(Random random) {
        this.random = random;
    }

    public Question next(Difficulty difficulty, List<Operation> operations) {
        if (difficulty == null) throw new IllegalArgumentException("Svårighetsgrad saknas");
        if (operations == null || operations.isEmpty()) {
            throw new IllegalArgumentException("Minst ett räknesätt krävs");
        }
        return next(difficulty, operations.get(random.nextInt(operations.size())));
    }

    public Question next(Difficulty d, Operation op) {
        switch (op) {
            case ADD: return addition(d);
            case SUBTRACT: return subtraction(d);
            case MULTIPLY: return multiplication(d);
            case DIVIDE: return division(d);
            case POWER: return power(d);
            default: throw new IllegalStateException("Okänt räknesätt: " + op);
        }
    }

    private Question addition(Difficulty d) {
        switch (d) {
            case EASY: return new Question(between(1, 10), between(1, 10), Operation.ADD);
            case MEDIUM: return new Question(between(10, 99), between(10, 99), Operation.ADD);
            default: return new Question(between(100, 999), between(100, 999), Operation.ADD);
        }
    }

    private Question subtraction(Difficulty d) {
        switch (d) {
            case EASY: {
                int a = between(1, 10);
                return new Question(a, between(0, a), Operation.SUBTRACT);
            }
            case MEDIUM: {
                int a = between(10, 99);
                return new Question(a, between(1, a), Operation.SUBTRACT);
            }
            default:
                // Svår: svaret kan bli negativt
                return new Question(between(100, 999), between(100, 999), Operation.SUBTRACT);
        }
    }

    private Question multiplication(Difficulty d) {
        switch (d) {
            case EASY: return new Question(between(1, 5), between(1, 10), Operation.MULTIPLY);
            case MEDIUM: return new Question(between(2, 12), between(2, 12), Operation.MULTIPLY);
            default: return new Question(between(11, 99), between(2, 19), Operation.MULTIPLY);
        }
    }

    private Question division(Difficulty d) {
        int divisor;
        int quotient;
        switch (d) {
            case EASY:
                divisor = between(1, 5);
                quotient = between(1, 10);
                break;
            case MEDIUM:
                divisor = between(2, 12);
                quotient = between(2, 12);
                break;
            default:
                divisor = between(3, 19);
                quotient = between(11, 50);
                break;
        }
        return new Question(divisor * quotient, divisor, Operation.DIVIDE);
    }

    private Question power(Difficulty d) {
        int roll = random.nextInt(100);
        switch (d) {
            case EASY:
                // Kvadrater 1²–10²
                return new Question(between(1, 10), 2, Operation.POWER);
            case MEDIUM:
                if (roll < 55) return new Question(between(2, 15), 2, Operation.POWER);   // kvadrater
                if (roll < 85) return new Question(between(2, 6), 3, Operation.POWER);    // kuber
                return new Question(between(2, 20), between(0, 1), Operation.POWER);       // x⁰ och x¹
            default:
                if (roll < 30) return new Question(between(11, 25), 2, Operation.POWER);  // större kvadrater
                if (roll < 50) return new Question(between(2, 10), 3, Operation.POWER);   // kuber
                if (roll < 70) return new Question(2, between(4, 12), Operation.POWER);   // tvåpotenser
                if (roll < 85) return new Question(10, between(0, 6), Operation.POWER);   // tiopotenser
                if (roll < 95) return new Question(3, between(3, 7), Operation.POWER);    // trepotenser
                return new Question(between(2, 99), between(0, 1), Operation.POWER);
        }
    }

    private int between(int min, int max) {
        return min + random.nextInt(max - min + 1);
    }
}
