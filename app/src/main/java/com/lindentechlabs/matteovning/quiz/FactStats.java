package com.lindentechlabs.matteovning.quiz;

/**
 * Statistik för en enskild uppgift, enligt Leitner-principen:
 * box 0 = behöver övas, box 1–5 = sitter allt bättre. Rätt och snabbt flyttar upp en box,
 * fel skickar tillbaka till box 0, rätt men långsamt ligger kvar.
 */
public final class FactStats {
    public static final int MAX_BOX = 5;
    public static final int MASTERED_BOX = 3;
    private static final long DAY = 24L * 60 * 60 * 1000;
    /** Hur länge en uppgift får vila i varje box innan den är "dags igen". */
    private static final long[] INTERVALS = {0, DAY, 3 * DAY, 7 * DAY, 14 * DAY, 30 * DAY};
    /** Väldigt långa svarstider (telefonen låg i fickan) ska inte förstöra snittet. */
    static final long MAX_COUNTED_MILLIS = 60_000;

    private final Question question;
    private final Difficulty difficulty;
    private int attempts;
    private int correct;
    private int box;
    private long averageMillis;
    private long lastSeen;

    public FactStats(Question question, Difficulty difficulty) {
        this.question = question;
        this.difficulty = difficulty;
    }

    /** Återskapar sparad statistik. Ogiltiga värden ger IllegalArgumentException. */
    static FactStats restore(Question q, Difficulty d, int attempts, int correct, int box,
                             long averageMillis, long lastSeen) {
        if (attempts < 0 || correct < 0 || correct > attempts) throw new IllegalArgumentException("Ogiltiga antal");
        if (box < 0 || box > MAX_BOX) throw new IllegalArgumentException("Ogiltig box: " + box);
        if (averageMillis < 0 || lastSeen < 0) throw new IllegalArgumentException("Ogiltig tid");
        FactStats s = new FactStats(q, d);
        s.attempts = attempts;
        s.correct = correct;
        s.box = box;
        s.averageMillis = averageMillis;
        s.lastSeen = lastSeen;
        return s;
    }

    public void record(boolean wasCorrect, long millis, long now) {
        long counted = Math.max(0, Math.min(millis, MAX_COUNTED_MILLIS));
        averageMillis = attempts == 0 ? counted : Math.round(averageMillis * 0.7 + counted * 0.3);
        attempts++;
        lastSeen = now;
        if (!wasCorrect) {
            box = 0;
            return;
        }
        correct++;
        if (millis <= difficulty.fastMillis(question.operation())) {
            box = Math.min(box + 1, MAX_BOX);
        }
    }

    public boolean needsPractice() {
        return attempts > 0 && box == 0;
    }

    public boolean isMastered() {
        return box >= MASTERED_BOX;
    }

    /** Dags att repetera enligt intervallen ovan. */
    public boolean isDue(long now) {
        return box == 0 || now - lastSeen >= INTERVALS[box];
    }

    /** Hur gärna uppgiften ska väljas för repetition. 0 = inte nu. */
    public int reviewWeight(long now) {
        if (attempts == 0) return 0;
        if (box == 0) return 10;
        return isDue(now) ? MAX_BOX + 1 - box : 0;
    }

    public Question question() { return question; }

    public Difficulty difficulty() { return difficulty; }

    public int attempts() { return attempts; }

    public int correct() { return correct; }

    public int wrong() { return attempts - correct; }

    public int box() { return box; }

    public long averageMillis() { return averageMillis; }

    public long lastSeen() { return lastSeen; }
}
