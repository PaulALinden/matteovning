package com.lindentechlabs.matteovning.quiz;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.Random;
import org.junit.Test;

public class QuizSessionTest {
    private final QuizSettings settings =
            new QuizSettings(3, Difficulty.EASY, Collections.singletonList(Operation.ADD));

    private QuizSession fixedSession() {
        return new QuizSession(settings, Arrays.asList(
                new Question(2, 3, Operation.ADD),
                new Question(9, 4, Operation.SUBTRACT),
                new Question(6, 7, Operation.MULTIPLY)));
    }

    @Test
    public void scoresCorrectAndWrongAnswers() {
        QuizSession s = fixedSession();
        assertTrue(s.submit(5));
        s.advance();
        assertFalse(s.submit(6));
        s.advance();
        assertTrue(s.submit(42));
        assertFalse(s.hasNext());

        assertEquals(2, s.correctCount());
        assertEquals(67, s.percentCorrect());
        assertEquals(Collections.singletonList(1), s.mistakeIndices());
    }

    @Test(expected = IllegalStateException.class)
    public void cannotAnswerTwice() {
        QuizSession s = fixedSession();
        s.submit(5);
        s.submit(5);
    }

    @Test(expected = IllegalStateException.class)
    public void cannotAdvancePastLast() {
        QuizSession s = fixedSession();
        s.advance();
        s.advance();
        s.advance();
    }

    @Test
    public void createMakesRequestedNumberOfQuestions() {
        QuizSettings many = new QuizSettings(20, Difficulty.HARD,
                Arrays.asList(Operation.values()));
        QuizSession s = QuizSession.create(many, new QuestionGenerator(new Random(1)));
        assertEquals(20, s.size());
        assertEquals(0, s.answeredCount());
    }

    @Test
    public void createAvoidsDuplicatesWhenPossible() {
        QuizSettings s = new QuizSettings(30, Difficulty.MEDIUM, Arrays.asList(Operation.values()));
        QuizSession session = QuizSession.create(s, new QuestionGenerator(new Random(7)));
        long distinct = java.util.stream.IntStream.range(0, session.size())
                .mapToObj(session::question).distinct().count();
        assertEquals(30, distinct);
    }
}
