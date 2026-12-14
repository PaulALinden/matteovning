package com.lindentechlabs.matteovning.quiz;

public enum Operation {
    ADD("+"),
    SUBTRACT("−"),
    MULTIPLY("×"),
    DIVIDE("÷"),
    /** left = bas, right = exponent */
    POWER("^");

    private final String symbol;

    Operation(String symbol) {
        this.symbol = symbol;
    }

    public String symbol() {
        return symbol;
    }

    /** Beräknar svaret. Kastar ArithmeticException om resultatet inte ryms i en int. */
    public int apply(int a, int b) {
        switch (this) {
            case ADD: return Math.addExact(a, b);
            case SUBTRACT: return Math.subtractExact(a, b);
            case MULTIPLY: return Math.multiplyExact(a, b);
            case DIVIDE: return a / b;
            case POWER: return pow(a, b);
            default: throw new IllegalStateException("Okänt räknesätt: " + this);
        }
    }

    private static int pow(int base, int exponent) {
        if (exponent < 0) throw new ArithmeticException("Negativ exponent");
        int result = 1;
        for (int i = 0; i < exponent; i++) result = Math.multiplyExact(result, base);
        return result;
    }
}
