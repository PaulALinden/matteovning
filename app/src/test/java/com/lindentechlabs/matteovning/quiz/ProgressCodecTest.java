package com.lindentechlabs.matteovning.quiz;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.time.LocalDate;
import org.junit.Test;

public class ProgressCodecTest {
    @Test
    public void roundTrip() {
        Progress p = new Progress();
        Question q = new Question(3, 4, Operation.POWER);
        p.record(q, Difficulty.HARD, true, 1234, 99);
        p.record(q, Difficulty.HARD, false, 2000, 100);
        p.markPracticed(LocalDate.of(2026, 12, 14));

        ProgressCodec.Result r = ProgressCodec.decode(ProgressCodec.encode(p));
        assertEquals(0, r.skippedLines);
        FactStats s = r.progress.stats(q);
        assertNotNull(s);
        assertEquals(2, s.attempts());
        assertEquals(1, s.correct());
        assertEquals(Difficulty.HARD, s.difficulty());
        assertEquals(100, s.lastSeen());
        assertEquals(p.stats(q).averageMillis(), s.averageMillis());
        assertEquals(1, r.progress.currentDayStreak(LocalDate.of(2026, 12, 14)));
    }

    @Test
    public void corruptLinesAreSkippedRestIsKept() {
        String text = ProgressCodec.HEADER + "\n"
                + "S;2026-12-14;3\n"
                + "F;ADD;2;3;EASY;1;1;1;800;5\n"
                + "F;DIVIDE;7;2;EASY;1;1;1;800;5\n"      // ojämn division
                + "F;ADD;2;x;EASY;1;1;1;800;5\n"         // inte ett tal
                + "F;NOPE;2;3;EASY;1;1;1;800;5\n"        // okänt räknesätt
                + "F;ADD;4;4;EASY;1;5;1;800;5\n"         // fler rätt än försök
                + "F;ADD;5;5\n"                          // för få fält
                + "garbage\n\n# kommentar\n";
        ProgressCodec.Result r = ProgressCodec.decode(text);
        assertEquals(6, r.skippedLines);
        assertEquals(1, r.progress.all().size());
        assertEquals(3, r.progress.currentDayStreak(LocalDate.of(2026, 12, 14)));
    }

    @Test
    public void unknownFormatStartsFresh() {
        ProgressCodec.Result r = ProgressCodec.decode("{\"json\": true}\nF;ADD;2;3;EASY;1;1;1;800;5");
        assertTrue(r.progress.all().isEmpty());
        assertTrue(r.skippedLines > 0);
    }

    @Test
    public void emptyAndNullAreFine() {
        assertTrue(ProgressCodec.decode("").progress.all().isEmpty());
        assertTrue(ProgressCodec.decode(null).progress.all().isEmpty());
    }

    @Test
    public void windowsLineEndingsWork() {
        String text = ProgressCodec.HEADER + "\r\nF;ADD;2;3;EASY;1;1;1;800;5\r\n";
        assertEquals(1, ProgressCodec.decode(text).progress.all().size());
    }
}
