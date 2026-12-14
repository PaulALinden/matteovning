package com.lindentechlabs.matteovning.quiz;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class AnswerInputTest {
    @Test
    public void buildsNumberFromDigits() {
        AnswerInput in = new AnswerInput();
        in.appendDigit(4);
        in.appendDigit(2);
        assertEquals(Integer.valueOf(42), in.value());
        assertEquals("42", in.display());
    }

    @Test
    public void emptyAndSignOnlyGiveNoValue() {
        AnswerInput in = new AnswerInput();
        assertNull(in.value());
        in.toggleSign();
        assertNull(in.value());
        assertEquals("−", in.display());
    }

    @Test
    public void negativeNumbers() {
        AnswerInput in = new AnswerInput();
        in.appendDigit(1);
        in.appendDigit(5);
        in.toggleSign();
        assertEquals(Integer.valueOf(-15), in.value());
        assertEquals("−15", in.display());
        in.toggleSign();
        assertEquals(Integer.valueOf(15), in.value());
    }

    @Test
    public void noLeadingZero() {
        AnswerInput in = new AnswerInput();
        in.appendDigit(0);
        in.appendDigit(0);
        in.appendDigit(7);
        assertEquals("7", in.display());
        AnswerInput zero = new AnswerInput();
        zero.appendDigit(0);
        assertEquals(Integer.valueOf(0), zero.value());
    }

    @Test
    public void lengthIsCapped() {
        AnswerInput in = new AnswerInput();
        for (int i = 0; i < 20; i++) in.appendDigit(9);
        assertEquals(AnswerInput.MAX_DIGITS, in.display().length());
        assertEquals(Integer.valueOf(9_999_999), in.value());
    }

    @Test
    public void backspaceRemovesDigitsThenSign() {
        AnswerInput in = new AnswerInput();
        in.toggleSign();
        in.appendDigit(3);
        in.backspace();
        assertEquals("−", in.display());
        in.backspace();
        assertEquals("", in.display());
        in.backspace(); // inget händer på tomt fält
        assertTrue(in.isEmpty());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsNonDigit() {
        new AnswerInput().appendDigit(10);
    }
}
