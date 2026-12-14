package com.lindentechlabs.matteovning.quiz;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class QuizSettings implements Serializable {
    private static final long serialVersionUID = 2L;

    private final int questionCount;
    private final Difficulty difficulty;
    private final ArrayList<Operation> operations;
    /** Fast lista med uppgifter (t.ex. repetition av missar). Null = generera nya. */
    private final ArrayList<Question> fixedQuestions;

    public QuizSettings(int questionCount, Difficulty difficulty, List<Operation> operations) {
        this(questionCount, difficulty, operations, null);
    }

    private QuizSettings(int questionCount, Difficulty difficulty, List<Operation> operations,
                         List<Question> fixedQuestions) {
        if (questionCount < 1) throw new IllegalArgumentException("Antal uppgifter måste vara minst 1");
        if (difficulty == null) throw new IllegalArgumentException("Svårighetsgrad saknas");
        if (operations == null || operations.isEmpty()) throw new IllegalArgumentException("Minst ett räknesätt krävs");
        this.questionCount = questionCount;
        this.difficulty = difficulty;
        this.operations = new ArrayList<>(operations);
        this.fixedQuestions = fixedQuestions == null ? null : new ArrayList<>(fixedQuestions);
    }

    /** Ett repetitionspass med exakt de här uppgifterna. */
    public static QuizSettings review(List<Question> questions, Difficulty difficulty) {
        if (questions == null || questions.isEmpty()) throw new IllegalArgumentException("Inga uppgifter att repetera");
        List<Operation> ops = new ArrayList<>();
        for (Question q : questions) if (!ops.contains(q.operation())) ops.add(q.operation());
        return new QuizSettings(questions.size(), difficulty, ops, questions);
    }

    public int questionCount() { return questionCount; }

    public Difficulty difficulty() { return difficulty; }

    public List<Operation> operations() { return Collections.unmodifiableList(operations); }

    public boolean isReview() { return fixedQuestions != null; }

    public List<Question> fixedQuestions() {
        return fixedQuestions == null ? Collections.emptyList() : Collections.unmodifiableList(fixedQuestions);
    }
}
