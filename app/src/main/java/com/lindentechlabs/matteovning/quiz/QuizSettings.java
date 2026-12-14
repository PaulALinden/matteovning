package com.lindentechlabs.matteovning.quiz;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class QuizSettings implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int questionCount;
    private final Difficulty difficulty;
    private final ArrayList<Operation> operations;

    public QuizSettings(int questionCount, Difficulty difficulty, List<Operation> operations) {
        if (questionCount < 1) throw new IllegalArgumentException("Antal uppgifter måste vara minst 1");
        if (difficulty == null) throw new IllegalArgumentException("Svårighetsgrad saknas");
        if (operations == null || operations.isEmpty()) throw new IllegalArgumentException("Minst ett räknesätt krävs");
        this.questionCount = questionCount;
        this.difficulty = difficulty;
        this.operations = new ArrayList<>(operations);
    }

    public int questionCount() { return questionCount; }

    public Difficulty difficulty() { return difficulty; }

    public List<Operation> operations() { return Collections.unmodifiableList(operations); }
}
