package com.lindentechlabs.matteovning.quiz;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** Håller ett pågående övningspass: uppgifter, givna svar, svarstider och var man är. */
public final class QuizSession implements Serializable {
    private static final long serialVersionUID = 2L;
    private static final int MAX_DUPLICATE_RETRIES = 25;
    /** Andel av uppgifterna som hämtas från repetitionen när det finns något att repetera. */
    static final double REVIEW_SHARE = 0.4;

    private final QuizSettings settings;
    private final ArrayList<Question> questions;
    private final Integer[] answers;
    private final long[] millis;
    private int index;

    public QuizSession(QuizSettings settings, List<Question> questions) {
        if (settings == null) throw new IllegalArgumentException("Inställningar saknas");
        if (questions == null || questions.isEmpty()) throw new IllegalArgumentException("Inga uppgifter");
        this.settings = settings;
        this.questions = new ArrayList<>(questions);
        this.answers = new Integer[questions.size()];
        this.millis = new long[questions.size()];
    }

    public static QuizSession create(QuizSettings settings, QuestionGenerator generator) {
        return create(settings, generator, null, new Random(), 0);
    }

    /**
     * Skapar ett pass. Med progression blandas nya uppgifter med sådana man haft svårt för
     * eller som är dags att repetera. Dubbletter undviks så långt det går.
     */
    public static QuizSession create(QuizSettings settings, QuestionGenerator generator,
                                     Progress progress, Random random, long now) {
        if (settings.isReview()) {
            List<Question> list = new ArrayList<>(settings.fixedQuestions());
            Collections.shuffle(list, random);
            return new QuizSession(settings, list);
        }
        List<Question> list = new ArrayList<>();
        Set<Question> used = new HashSet<>();
        for (int i = 0; i < settings.questionCount(); i++) {
            Question q = null;
            if (progress != null && random.nextDouble() < REVIEW_SHARE) {
                q = progress.pickForReview(settings.difficulty(), settings.operations(), used, random, now);
            }
            if (q == null) {
                q = generator.next(settings.difficulty(), settings.operations());
                for (int tries = 0; used.contains(q) && tries < MAX_DUPLICATE_RETRIES; tries++) {
                    q = generator.next(settings.difficulty(), settings.operations());
                }
            }
            used.add(q);
            list.add(q);
        }
        return new QuizSession(settings, list);
    }

    public QuizSettings settings() { return settings; }

    public int size() { return questions.size(); }

    public int currentIndex() { return index; }

    public Question current() { return questions.get(index); }

    public Question question(int i) { return questions.get(i); }

    public Integer answerAt(int i) { return answers[i]; }

    public long millisAt(int i) { return millis[i]; }

    public boolean isAnswered(int i) { return answers[i] != null; }

    public boolean isCurrentAnswered() { return isAnswered(index); }

    public boolean submit(int value) {
        return submit(value, 0);
    }

    /** Registrerar svar och svarstid på aktuell uppgift och returnerar om det var rätt. */
    public boolean submit(int value, long elapsedMillis) {
        if (isCurrentAnswered()) throw new IllegalStateException("Uppgiften är redan besvarad");
        answers[index] = value;
        millis[index] = Math.max(0, elapsedMillis);
        return isCorrect(index);
    }

    public boolean isCorrect(int i) {
        return answers[i] != null && answers[i] == questions.get(i).answer();
    }

    public boolean hasNext() { return index < questions.size() - 1; }

    public void advance() {
        if (!hasNext()) throw new IllegalStateException("Inga fler uppgifter");
        index++;
    }

    public boolean isFinished() {
        return answeredCount() == questions.size();
    }

    public int answeredCount() {
        int n = 0;
        for (Integer a : answers) if (a != null) n++;
        return n;
    }

    public int correctCount() {
        int n = 0;
        for (int i = 0; i < answers.length; i++) if (isCorrect(i)) n++;
        return n;
    }

    public int percentCorrect() {
        return Math.round(100f * correctCount() / questions.size());
    }

    /** Pågående svit av rätt svar i rad. */
    public int currentStreak() {
        int n = 0;
        for (int i = answers.length - 1; i >= 0; i--) {
            if (answers[i] == null) continue;
            if (!isCorrect(i)) break;
            n++;
        }
        return n;
    }

    public int bestStreak() {
        int best = 0, run = 0;
        for (int i = 0; i < answers.length; i++) {
            if (answers[i] == null) continue;
            run = isCorrect(i) ? run + 1 : 0;
            best = Math.max(best, run);
        }
        return best;
    }

    /** Snittid för besvarade uppgifter, i millisekunder. */
    public long averageMillis() {
        long sum = 0;
        int n = 0;
        for (int i = 0; i < answers.length; i++) {
            if (answers[i] == null) continue;
            sum += Math.min(millis[i], FactStats.MAX_COUNTED_MILLIS);
            n++;
        }
        return n == 0 ? 0 : sum / n;
    }

    public List<Integer> mistakeIndices() {
        List<Integer> result = new ArrayList<>();
        for (int i = 0; i < answers.length; i++) {
            if (answers[i] != null && !isCorrect(i)) result.add(i);
        }
        return result;
    }

    public List<Question> mistakes() {
        List<Question> result = new ArrayList<>();
        for (int i : mistakeIndices()) result.add(questions.get(i));
        return result;
    }
}
