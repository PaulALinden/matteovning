package com.lindentechlabs.matteovning.quiz;

import java.io.Serializable;

/** Inmatningen från sifferpanelen. Kan aldrig hamna i ett ogiltigt läge. */
public final class AnswerInput implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final int MAX_DIGITS = 7;

    private final StringBuilder digits = new StringBuilder();
    private boolean negative;

    public void appendDigit(int digit) {
        if (digit < 0 || digit > 9) throw new IllegalArgumentException("Inte en siffra: " + digit);
        if (digits.length() == 1 && digits.charAt(0) == '0') digits.setLength(0); // ingen inledande nolla
        if (digits.length() >= MAX_DIGITS) return;
        digits.append((char) ('0' + digit));
    }

    public void toggleSign() {
        negative = !negative;
    }

    public void backspace() {
        if (digits.length() > 0) {
            digits.setLength(digits.length() - 1);
        } else {
            negative = false;
        }
    }

    public void clear() {
        digits.setLength(0);
        negative = false;
    }

    public boolean isEmpty() {
        return digits.length() == 0;
    }

    /** Talet, eller null om inget är inskrivet. */
    public Integer value() {
        if (isEmpty()) return null;
        int v = Integer.parseInt(digits.toString());
        return negative ? -v : v;
    }

    /** Det som visas på skärmen, med riktigt minustecken. */
    public String display() {
        return (negative ? "−" : "") + digits;
    }
}
