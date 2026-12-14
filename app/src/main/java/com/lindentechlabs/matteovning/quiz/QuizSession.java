package com.lindentechlabs.matteovning.quiz;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Håller ett pågående övningspass: uppgifter, givna svar och var man är. */
public final class QuizSession implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final int MAX_DUPLICATE_RETRIES = 25;

    private final QuizSettings settings;
    private final ArrayList<Question> questions;
    private final Integer[] answers;
    private int index;

    public QuizSession(QuizSettings settings, List<Question> questions) {
        if (questions.isEmpty()) throw new IllegalArgumentException("Inga uppgifter");
        this.settings = settings;
        this.questions = new ArrayList<>(questions);
        this.answers = new Integer[questions.size()];
    }

    /** Skapar ett pass och undviker dubbletter så långt det går. */
    public static QuizSession create(QuizSettings settings, QuestionGenerator generator) {
        List<Question> list = new ArrayList<>();
        Set<Question> seen = new HashSet<>();
        for (int i = 0; i < settings.questionCount(); i++) {
            Question q = generator.next(settings.difficulty(), settings.operations());
            for (int tries = 0; seen.contains(q) && tries < MAX_DUPLICATE_RETRIES; tries++) {
                q = generator.next(settings.difficulty(), settings.operations());
            }
            seen.add(q);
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

    public boolean isAnswered(int i) { return answers[i] != null; }

    public boolean isCurrentAnswered() { return isAnswered(index); }

    /** Registrerar svar på aktuell uppgift och returnerar om det var rätt. */
    public boolean submit(int value) {
        if (isCurrentAnswered()) throw new IllegalStateException("Uppgiften är redan besvarad");
        answers[index] = value;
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

    public List<Integer> mistakeIndices() {
        List<Integer> result = new ArrayList<>();
        for (int i = 0; i < answers.length; i++) {
            if (answers[i] != null && !isCorrect(i)) result.add(i);
        }
        return result;
    }
}
