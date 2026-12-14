package com.lindentechlabs.matteovning.quiz;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import org.junit.Test;

public class QuestionGeneratorTest {
    private static final int SAMPLES = 3000;
    private final QuestionGenerator generator = new QuestionGenerator(new Random(42));

    @Test
    public void everyCombinationGivesAnswerThatFitsTheKeypad() {
        for (Difficulty d : Difficulty.values()) {
            for (Operation op : Operation.values()) {
                for (int i = 0; i < SAMPLES; i++) {
                    Question q = generator.next(d, op);
                    assertEquals(op, q.operation());
                    assertTrue(q.toString(), Math.abs(q.answer()) <= Question.MAX_ABS_ANSWER);
                }
            }
        }
    }

    @Test
    public void divisionAlwaysExact() {
        for (Difficulty d : Difficulty.values()) {
            for (int i = 0; i < SAMPLES; i++) {
                Question q = generator.next(d, Operation.DIVIDE);
                assertEquals(0, q.left() % q.right());
                assertEquals(q.left(), q.answer() * q.right());
            }
        }
    }

    @Test
    public void subtractionNonNegativeOnEasyAndMedium() {
        for (Difficulty d : new Difficulty[]{Difficulty.EASY, Difficulty.MEDIUM}) {
            for (int i = 0; i < SAMPLES; i++) {
                Question q = generator.next(d, Operation.SUBTRACT);
                assertTrue(q + " gav negativt svar", q.answer() >= 0);
            }
        }
    }

    @Test
    public void easyPowersAreSquaresUpToTen() {
        for (int i = 0; i < SAMPLES; i++) {
            Question q = generator.next(Difficulty.EASY, Operation.POWER);
            assertEquals(2, q.right());
            assertTrue(q.left() >= 1 && q.left() <= 10);
        }
    }

    @Test
    public void hardPowersCoverSeveralKinds() {
        Set<Integer> exponents = new HashSet<>();
        for (int i = 0; i < SAMPLES; i++) {
            Question q = generator.next(Difficulty.HARD, Operation.POWER);
            assertTrue(q.right() >= 0);
            exponents.add(q.right());
        }
        assertTrue("förväntade x⁰, x¹, kvadrater och större exponenter: " + exponents,
                exponents.containsAll(Arrays.asList(0, 1, 2, 3, 6)));
    }

    @Test
    public void easyAdditionStaysWithinTen() {
        for (int i = 0; i < SAMPLES; i++) {
            Question q = generator.next(Difficulty.EASY, Operation.ADD);
            assertTrue(q.left() >= 1 && q.left() <= 10);
            assertTrue(q.right() >= 1 && q.right() <= 10);
        }
    }

    @Test
    public void onlyChosenOperationsAreUsed() {
        for (int i = 0; i < SAMPLES; i++) {
            Question q = generator.next(Difficulty.MEDIUM, Arrays.asList(Operation.MULTIPLY, Operation.POWER));
            assertTrue(q.operation() == Operation.MULTIPLY || q.operation() == Operation.POWER);
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void emptyOperationListIsRejected() {
        generator.next(Difficulty.EASY, Collections.emptyList());
    }

    @Test(expected = IllegalArgumentException.class)
    public void nullDifficultyIsRejected() {
        generator.next(null, Collections.singletonList(Operation.ADD));
    }
}
