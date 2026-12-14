package com.lindentechlabs.matteovning.quiz;

import java.io.Serializable;
import java.util.Objects;

/** En uppgift. Validerar sig själv så att en ogiltig uppgift aldrig kan visas. */
public final class Question implements Serializable {
    private static final long serialVersionUID = 2L;
    /** Svaret måste gå att skriva in på sifferpanelen (högst 7 siffror). */
    public static final int MAX_ABS_ANSWER = 9_999_999;

    private final int left;
    private final int right;
    private final Operation operation;
    private final int answer;

    public Question(int left, int right, Operation operation) {
        this.operation = Objects.requireNonNull(operation, "operation");
        if (operation == Operation.DIVIDE && (right == 0 || left % right != 0)) {
            throw new IllegalArgumentException("Divisionen måste gå jämnt ut: " + left + " / " + right);
        }
        if (operation == Operation.POWER && right < 0) {
            throw new IllegalArgumentException("Exponenten får inte vara negativ: " + right);
        }
        int result;
        try {
            result = operation.apply(left, right);
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("Svaret blir för stort: " + left + " " + operation + " " + right, e);
        }
        if (Math.abs((long) result) > MAX_ABS_ANSWER) {
            throw new IllegalArgumentException("Svaret har för många siffror: " + result);
        }
        this.left = left;
        this.right = right;
        this.answer = result;
    }

    public int left() { return left; }

    public int right() { return right; }

    public Operation operation() { return operation; }

    public int answer() { return answer; }

    /** Textform, t.ex. "7 × 8 =" eller "3^4 =" (UI:t ritar potenser med upphöjd exponent). */
    public String text() {
        if (operation == Operation.POWER) return left + "^" + right + " =";
        return left + " " + operation.symbol() + " " + right + " =";
    }

    /** Stabil nyckel för att spara statistik per uppgift. */
    public String key() {
        return operation.name() + ":" + left + ":" + right;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Question)) return false;
        Question q = (Question) o;
        return left == q.left && right == q.right && operation == q.operation;
    }

    @Override
    public int hashCode() {
        return Objects.hash(left, right, operation);
    }

    @Override
    public String toString() {
        return text() + " " + answer;
    }
}
