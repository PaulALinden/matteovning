package com.lindentechlabs.matteovning.quiz;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.junit.Test;

public class ProgressTest {
    private static final List<Operation> ALL = Arrays.asList(Operation.values());
    private final Question weak = new Question(7, 8, Operation.MULTIPLY);
    private final Question known = new Question(2, 2, Operation.ADD);

    private Progress withHistory() {
        Progress p = new Progress();
        p.record(weak, Difficulty.MEDIUM, false, 3000, 0);
        p.record(known, Difficulty.MEDIUM, true, 500, 0);
        return p;
    }

    @Test
    public void weakFactsArePickedMuchMoreOften() {
        Progress p = withHistory();
        Random r = new Random(1);
        int weakPicks = 0;
        long soon = 1000; // "known" är inte dags än
        for (int i = 0; i < 1000; i++) {
            Question q = p.pickForReview(Difficulty.MEDIUM, ALL, Collections.emptySet(), r, soon);
            if (weak.equals(q)) weakPicks++;
        }
        assertEquals(1000, weakPicks);
    }

    @Test
    public void respectsOperationsDifficultyAndExclusions() {
        Progress p = withHistory();
        Random r = new Random(1);
        assertNull(p.pickForReview(Difficulty.MEDIUM, Collections.singletonList(Operation.ADD),
                Collections.emptySet(), r, 1000));
        assertNull(p.pickForReview(Difficulty.EASY, ALL, Collections.emptySet(), r, 1000));
        Set<Question> used = new HashSet<>(Collections.singletonList(weak));
        assertNull(p.pickForReview(Difficulty.MEDIUM, ALL, used, r, 1000));
    }

    @Test
    public void emptyProgressGivesNothing() {
        assertNull(new Progress().pickForReview(Difficulty.EASY, ALL, Collections.emptySet(), new Random(), 0));
        assertTrue(new Progress().weakest(10).isEmpty());
    }

    @Test
    public void weakestOrdersByMistakes() {
        Progress p = new Progress();
        Question a = new Question(6, 7, Operation.MULTIPLY);
        Question b = new Question(8, 7, Operation.MULTIPLY);
        p.record(a, Difficulty.MEDIUM, false, 1000, 0);
        p.record(b, Difficulty.MEDIUM, false, 1000, 0);
        p.record(b, Difficulty.MEDIUM, false, 1000, 0);
        assertEquals(Arrays.asList(b, a), p.weakest(5));
        assertEquals(1, p.weakest(1).size());
    }

    @Test
    public void summaryCounts() {
        Progress.Summary s = withHistory().summary(LocalDate.of(2026, 12, 14));
        assertEquals(2, s.seen);
        assertEquals(1, s.needsPractice);
        assertEquals(50, s.accuracyPercent());
        assertEquals(0, new Progress().summary(LocalDate.now()).accuracyPercent());
    }

    @Test
    public void dayStreakGrowsBreaksAndIgnoresSameDay() {
        Progress p = new Progress();
        LocalDate d = LocalDate.of(2026, 12, 14);
        p.markPracticed(d);
        p.markPracticed(d);
        assertEquals(1, p.currentDayStreak(d));
        p.markPracticed(d.plusDays(1));
        assertEquals(2, p.currentDayStreak(d.plusDays(1)));
        assertEquals(2, p.currentDayStreak(d.plusDays(2))); // lever till dagen efter
        assertEquals(0, p.currentDayStreak(d.plusDays(3)));
        p.markPracticed(d.plusDays(5));
        assertEquals(1, p.currentDayStreak(d.plusDays(5)));
    }
}
