package com.lindentechlabs.matteovning.quiz;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/** All sparad progression: statistik per uppgift och dagssvit. */
public final class Progress {
    private final Map<String, FactStats> facts = new LinkedHashMap<>();
    private LocalDate lastPracticeDay;
    private int dayStreak;

    public FactStats record(Question q, Difficulty sessionDifficulty, boolean correct, long millis, long now) {
        FactStats s = facts.get(q.key());
        if (s == null) {
            s = new FactStats(q, sessionDifficulty);
            facts.put(q.key(), s);
        }
        s.record(correct, millis, now);
        return s;
    }

    public FactStats stats(Question q) {
        return facts.get(q.key());
    }

    public Collection<FactStats> all() {
        return Collections.unmodifiableCollection(facts.values());
    }

    void put(FactStats s) {
        facts.put(s.question().key(), s);
    }

    /** Anropas när ett pass är klart. Bygger upp dagssviten. */
    public void markPracticed(LocalDate today) {
        if (today.equals(lastPracticeDay)) return;
        dayStreak = lastPracticeDay != null && lastPracticeDay.plusDays(1).equals(today) ? dayStreak + 1 : 1;
        lastPracticeDay = today;
    }

    /** Svit som fortfarande lever (övat idag eller igår), annars 0. */
    public int currentDayStreak(LocalDate today) {
        if (lastPracticeDay == null) return 0;
        boolean alive = lastPracticeDay.equals(today) || lastPracticeDay.plusDays(1).equals(today);
        return alive ? dayStreak : 0;
    }

    LocalDate lastPracticeDay() { return lastPracticeDay; }

    int storedDayStreak() { return dayStreak; }

    void restoreStreak(LocalDate day, int streak) {
        if (streak < 0) throw new IllegalArgumentException("Negativ svit");
        lastPracticeDay = day;
        dayStreak = day == null ? 0 : streak;
    }

    /** Uppgifter att öva extra på, svårast först (flest fel, sedan långsammast). */
    public List<Question> weakest(int max) {
        List<FactStats> weak = new ArrayList<>();
        for (FactStats s : facts.values()) if (s.needsPractice()) weak.add(s);
        weak.sort(Comparator.comparingInt(FactStats::wrong).reversed()
                .thenComparing(Comparator.comparingLong(FactStats::averageMillis).reversed()));
        List<Question> result = new ArrayList<>();
        for (int i = 0; i < weak.size() && i < max; i++) result.add(weak.get(i).question());
        return result;
    }

    /**
     * Väljer en uppgift att repetera, viktat så att svaga uppgifter kommer oftast.
     * Returnerar null om det inte finns någon lämplig.
     */
    public Question pickForReview(Difficulty d, Collection<Operation> ops, Set<Question> exclude,
                                  Random random, long now) {
        List<FactStats> candidates = new ArrayList<>();
        int total = 0;
        for (FactStats s : facts.values()) {
            if (s.difficulty() != d || !ops.contains(s.question().operation())) continue;
            if (exclude.contains(s.question())) continue;
            int w = s.reviewWeight(now);
            if (w > 0) {
                candidates.add(s);
                total += w;
            }
        }
        if (total == 0) return null;
        int roll = random.nextInt(total);
        for (FactStats s : candidates) {
            roll -= s.reviewWeight(now);
            if (roll < 0) return s.question();
        }
        throw new IllegalStateException("Viktningen gick inte ihop");
    }

    public Summary summary(LocalDate today) {
        int mastered = 0, practice = 0, attempts = 0, correct = 0;
        for (FactStats s : facts.values()) {
            if (s.isMastered()) mastered++;
            if (s.needsPractice()) practice++;
            attempts += s.attempts();
            correct += s.correct();
        }
        return new Summary(facts.size(), mastered, practice, attempts, correct, currentDayStreak(today));
    }

    public static final class Summary {
        public final int seen, mastered, needsPractice, attempts, correct, dayStreak;

        Summary(int seen, int mastered, int needsPractice, int attempts, int correct, int dayStreak) {
            this.seen = seen;
            this.mastered = mastered;
            this.needsPractice = needsPractice;
            this.attempts = attempts;
            this.correct = correct;
            this.dayStreak = dayStreak;
        }

        public int accuracyPercent() {
            return attempts == 0 ? 0 : Math.round(100f * correct / attempts);
        }
    }
}
