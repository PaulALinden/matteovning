package com.lindentechlabs.matteovning.quiz;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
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
        assertTrue(s.submit(5, 1000));
        s.advance();
        assertFalse(s.submit(6, 3000));
        s.advance();
        assertTrue(s.submit(42, 2000));
        assertFalse(s.hasNext());
        assertTrue(s.isFinished());

        assertEquals(2, s.correctCount());
        assertEquals(67, s.percentCorrect());
        assertEquals(Collections.singletonList(1), s.mistakeIndices());
        assertEquals(Collections.singletonList(new Question(9, 4, Operation.SUBTRACT)), s.mistakes());
        assertEquals(2000, s.averageMillis());
        assertEquals(1, s.bestStreak());
        assertEquals(1, s.currentStreak());
    }

    @Test
    public void streaks() {
        QuizSession s = fixedSession();
        s.submit(5, 0);
        s.advance();
        s.submit(5, 0);
        assertEquals(2, s.currentStreak());
        s.advance();
        s.submit(0, 0);
        assertEquals(0, s.currentStreak());
        assertEquals(2, s.bestStreak());
    }

    @Test
    public void negativeTimeIsClamped() {
        QuizSession s = fixedSession();
        s.submit(5, -50);
        assertEquals(0, s.millisAt(0));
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
    public void createMakesRequestedNumberOfDistinctQuestions() {
        QuizSettings many = new QuizSettings(30, Difficulty.MEDIUM, Arrays.asList(Operation.values()));
        QuizSession s = QuizSession.create(many, new QuestionGenerator(new Random(7)));
        assertEquals(30, s.size());
        assertEquals(0, s.answeredCount());
        HashSet<Question> distinct = new HashSet<>();
        for (int i = 0; i < s.size(); i++) distinct.add(s.question(i));
        assertEquals(30, distinct.size());
    }

    @Test
    public void weakFactsShowUpInNewSessions() {
        Progress p = new Progress();
        Question weak = new Question(7, 8, Operation.MULTIPLY);
        p.record(weak, Difficulty.MEDIUM, false, 9000, 0);
        QuizSettings s = new QuizSettings(10, Difficulty.MEDIUM, Collections.singletonList(Operation.MULTIPLY));
        Random r = new Random(3);
        int sessionsWithWeak = 0;
        for (int i = 0; i < 100; i++) {
            QuizSession session = QuizSession.create(s, new QuestionGenerator(r), p, r, 1000);
            int count = 0;
            for (int j = 0; j < session.size(); j++) if (session.question(j).equals(weak)) count++;
            assertTrue("dubblett av svag uppgift", count <= 1);
            if (count == 1) sessionsWithWeak++;
        }
        assertTrue("svag uppgift kom bara med i " + sessionsWithWeak + " av 100 pass", sessionsWithWeak > 95);
    }

    @Test
    public void reviewSessionUsesExactlyGivenQuestions() {
        List<Question> list = Arrays.asList(new Question(7, 8, Operation.MULTIPLY), new Question(3, 3, Operation.POWER));
        QuizSettings review = QuizSettings.review(list, Difficulty.MEDIUM);
        assertTrue(review.isReview());
        assertEquals(2, review.operations().size());
        QuizSession s = QuizSession.create(review, new QuestionGenerator(new Random()), new Progress(), new Random(1), 0);
        assertEquals(new HashSet<>(list), new HashSet<>(Arrays.asList(s.question(0), s.question(1))));
    }

    @Test(expected = IllegalArgumentException.class)
    public void emptyReviewRejected() {
        QuizSettings.review(Collections.emptyList(), Difficulty.EASY);
    }

    @Test(expected = IllegalArgumentException.class)
    public void zeroQuestionsRejected() {
        new QuizSettings(0, Difficulty.EASY, Collections.singletonList(Operation.ADD));
    }
}
