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
        if (operations == null || operations.isEmpty()) {
            throw new IllegalArgumentException("Minst ett räknesätt krävs");
        }
        Operation op = operations.get(random.nextInt(operations.size()));
        switch (op) {
            case ADD: return addition(difficulty);
            case SUBTRACT: return subtraction(difficulty);
            case MULTIPLY: return multiplication(difficulty);
            case DIVIDE: return division(difficulty);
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

    private int between(int min, int max) {
        return min + random.nextInt(max - min + 1);
    }
}
