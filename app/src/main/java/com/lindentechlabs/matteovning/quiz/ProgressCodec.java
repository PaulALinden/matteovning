package com.lindentechlabs.matteovning.quiz;

import java.time.LocalDate;

/**
 * Läser och skriver progression som enkel text. Trasiga rader hoppas över i stället för att
 * hela filen kastas, så en skadad fil kostar som mest de rader som är skadade.
 */
public final class ProgressCodec {
    static final String HEADER = "#matteovning-progress v1";
    private static final String SEP = ";";

    private ProgressCodec() {}

    public static String encode(Progress p) {
        StringBuilder sb = new StringBuilder(HEADER).append('\n');
        LocalDate day = p.lastPracticeDay();
        sb.append("S").append(SEP).append(day == null ? "-" : day.toString())
                .append(SEP).append(p.storedDayStreak()).append('\n');
        for (FactStats s : p.all()) {
            Question q = s.question();
            sb.append("F").append(SEP).append(q.operation().name())
                    .append(SEP).append(q.left()).append(SEP).append(q.right())
                    .append(SEP).append(s.difficulty().name())
                    .append(SEP).append(s.attempts()).append(SEP).append(s.correct())
                    .append(SEP).append(s.box()).append(SEP).append(s.averageMillis())
                    .append(SEP).append(s.lastSeen()).append('\n');
        }
        return sb.toString();
    }

    public static Result decode(String text) {
        Progress p = new Progress();
        int skipped = 0;
        if (text == null || text.isEmpty()) return new Result(p, 0);
        String[] lines = text.split("\n");
        if (!lines[0].trim().equals(HEADER)) {
            // Okänt format: börja om hellre än att gissa
            return new Result(p, lines.length);
        }
        for (int i = 1; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            try {
                String[] f = line.split(SEP, -1);
                if (f[0].equals("S") && f.length == 3) {
                    p.restoreStreak(f[1].equals("-") ? null : LocalDate.parse(f[1]), Integer.parseInt(f[2]));
                } else if (f[0].equals("F") && f.length == 10) {
                    Question q = new Question(Integer.parseInt(f[2]), Integer.parseInt(f[3]), Operation.valueOf(f[1]));
                    p.put(FactStats.restore(q, Difficulty.valueOf(f[4]),
                            Integer.parseInt(f[5]), Integer.parseInt(f[6]), Integer.parseInt(f[7]),
                            Long.parseLong(f[8]), Long.parseLong(f[9])));
                } else {
                    skipped++;
                }
            } catch (RuntimeException e) {
                skipped++;
            }
        }
        return new Result(p, skipped);
    }

    public static final class Result {
        public final Progress progress;
        public final int skippedLines;

        Result(Progress progress, int skippedLines) {
            this.progress = progress;
            this.skippedLines = skippedLines;
        }
    }
}
