package com.lindentechlabs.matteovning.quiz;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class FactStatsTest {
    private static final long DAY = 24L * 60 * 60 * 1000;
    private final Question q = new Question(7, 8, Operation.MULTIPLY);
    private final long fast = Difficulty.MEDIUM.fastMillis(Operation.MULTIPLY) - 1;
    private final long slow = Difficulty.MEDIUM.fastMillis(Operation.MULTIPLY) + 1;

    private FactStats fresh() {
        return new FactStats(q, Difficulty.MEDIUM);
    }

    @Test
    public void fastCorrectMovesUp() {
        FactStats s = fresh();
        s.record(true, fast, 0);
        s.record(true, fast, 0);
        assertEquals(2, s.box());
        assertFalse(s.needsPractice());
    }

    @Test
    public void slowCorrectStaysAndNeedsPractice() {
        FactStats s = fresh();
        s.record(true, slow, 0);
        assertEquals(0, s.box());
        assertTrue(s.needsPractice());
    }

    @Test
    public void wrongResetsToZero() {
        FactStats s = fresh();
        for (int i = 0; i < 4; i++) s.record(true, fast, 0);
        assertTrue(s.isMastered());
        s.record(false, fast, 0);
        assertEquals(0, s.box());
        assertEquals(1, s.wrong());
    }

    @Test
    public void boxIsCapped() {
        FactStats s = fresh();
        for (int i = 0; i < 20; i++) s.record(true, fast, 0);
        assertEquals(FactStats.MAX_BOX, s.box());
    }

    @Test
    public void learnedFactsBecomeDueAfterInterval() {
        FactStats s = fresh();
        s.record(true, fast, 0); // box 1, intervall 1 dag
        assertFalse(s.isDue(DAY / 2));
        assertEquals(0, s.reviewWeight(DAY / 2));
        assertTrue(s.isDue(DAY));
        assertTrue(s.reviewWeight(DAY) > 0);
    }

    @Test
    public void weakFactsWeighMoreThanDueOnes() {
        FactStats weak = fresh();
        weak.record(false, fast, 0);
        FactStats learned = fresh();
        learned.record(true, fast, 0);
        assertTrue(weak.reviewWeight(10 * DAY) > learned.reviewWeight(10 * DAY));
    }

    @Test
    public void absurdlyLongTimeDoesNotWreckAverage() {
        FactStats s = fresh();
        s.record(true, 10 * 60_000, 0);
        assertEquals(FactStats.MAX_COUNTED_MILLIS, s.averageMillis());
    }

    @Test(expected = IllegalArgumentException.class)
    public void restoreRejectsMoreCorrectThanAttempts() {
        FactStats.restore(q, Difficulty.EASY, 1, 2, 0, 0, 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void restoreRejectsInvalidBox() {
        FactStats.restore(q, Difficulty.EASY, 1, 1, 9, 0, 0);
    }
}
