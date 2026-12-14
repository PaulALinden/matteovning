package com.lindentechlabs.matteovning.quiz;

import java.io.Serializable;
import java.util.Objects;

public final class Question implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int left;
    private final int right;
    private final Operation operation;

    public Question(int left, int right, Operation operation) {
        if (operation == Operation.DIVIDE && (right == 0 || left % right != 0)) {
            throw new IllegalArgumentException("Divisionen måste gå jämnt ut: " + left + " / " + right);
        }
        this.left = left;
        this.right = right;
        this.operation = Objects.requireNonNull(operation);
    }

    public int left() { return left; }

    public int right() { return right; }

    public Operation operation() { return operation; }

    public int answer() {
        return operation.apply(left, right);
    }

    /** T.ex. "7 × 8 =" */
    public String text() {
        return left + " " + operation.symbol() + " " + right + " =";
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
        return text() + " " + answer();
    }
}
