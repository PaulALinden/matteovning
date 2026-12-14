package com.lindentechlabs.matteovning.quiz;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import org.junit.Test;

public class QuestionTest {
    @Test
    public void computesAnswers() {
        assertEquals(12, new Question(7, 5, Operation.ADD).answer());
        assertEquals(-3, new Question(2, 5, Operation.SUBTRACT).answer());
        assertEquals(56, new Question(7, 8, Operation.MULTIPLY).answer());
        assertEquals(9, new Question(72, 8, Operation.DIVIDE).answer());
        assertEquals(81, new Question(3, 4, Operation.POWER).answer());
        assertEquals(1, new Question(57, 0, Operation.POWER).answer());
        assertEquals(1_000_000, new Question(10, 6, Operation.POWER).answer());
    }

    @Test
    public void textAndKey() {
        assertEquals("7 × 8 =", new Question(7, 8, Operation.MULTIPLY).text());
        assertEquals("3^4 =", new Question(3, 4, Operation.POWER).text());
        assertEquals("POWER:3:4", new Question(3, 4, Operation.POWER).key());
        assertNotEquals(new Question(3, 4, Operation.POWER).key(), new Question(4, 3, Operation.POWER).key());
    }

    @Test
    public void equalityIgnoresInstance() {
        assertEquals(new Question(2, 3, Operation.ADD), new Question(2, 3, Operation.ADD));
        assertNotEquals(new Question(2, 3, Operation.ADD), new Question(2, 3, Operation.MULTIPLY));
    }

    @Test(expected = IllegalArgumentException.class)
    public void unevenDivisionRejected() {
        new Question(7, 2, Operation.DIVIDE);
    }

    @Test(expected = IllegalArgumentException.class)
    public void divisionByZeroRejected() {
        new Question(7, 0, Operation.DIVIDE);
    }

    @Test(expected = IllegalArgumentException.class)
    public void negativeExponentRejected() {
        new Question(2, -1, Operation.POWER);
    }

    @Test(expected = IllegalArgumentException.class)
    public void overflowRejected() {
        new Question(10, 12, Operation.POWER);
    }

    @Test(expected = IllegalArgumentException.class)
    public void answerTooLongForKeypadRejected() {
        new Question(5_000_000, 5_000_000, Operation.ADD);
    }

    @Test(expected = NullPointerException.class)
    public void nullOperationRejected() {
        new Question(1, 1, null);
    }
}
