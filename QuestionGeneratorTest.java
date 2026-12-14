package com.lindentechlabs.matteovning.quiz;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Collections;
import java.util.Random;
import org.junit.Test;

public class QuestionGeneratorTest {
    private static final int SAMPLES = 2000;
    private final QuestionGenerator generator = new QuestionGenerator(new Random(42));

    @Test
    public void divisionAlwaysExact() {
        for (Difficulty d : Difficulty.values()) {
            for (int i = 0; i < SAMPLES; i++) {
                Question q = generator.next(d, Collections.singletonList(Operation.DIVIDE));
                assertEquals(0, q.left() % q.right());
                assertEquals(q.left(), q.answer() * q.right());
            }
        }
    }

    @Test
    public void subtractionNonNegativeOnEasyAndMedium() {
        for (Difficulty d : new Difficulty[]{Difficulty.EASY, Difficulty.MEDIUM}) {
            for (int i = 0; i < SAMPLES; i++) {
                Question q = generator.next(d, Collections.singletonList(Operation.SUBTRACT));
                assertTrue(q + " gav negativt svar", q.answer() >= 0);
            }
        }
    }

    @Test
    public void easyAdditionStaysWithinTen() {
        for (int i = 0; i < SAMPLES; i++) {
            Question q = generator.next(Difficulty.EASY, Collections.singletonList(Operation.ADD));
            assertTrue(q.left() >= 1 && q.left() <= 10);
            assertTrue(q.right() >= 1 && q.right() <= 10);
        }
    }

    @Test
    public void onlyChosenOperationIsUsed() {
        for (int i = 0; i < SAMPLES; i++) {
            Question q = generator.next(Difficulty.MEDIUM, Collections.singletonList(Operation.MULTIPLY));
            assertEquals(Operation.MULTIPLY, q.operation());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void emptyOperationListIsRejected() {
        generator.next(Difficulty.EASY, Collections.emptyList());
    }
}
