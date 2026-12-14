package com.lindentechlabs.matteovning;

import android.content.Context;
import android.util.AtomicFile;
import android.util.Log;
import com.lindentechlabs.matteovning.quiz.Progress;
import com.lindentechlabs.matteovning.quiz.ProgressCodec;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Sparar progressionen i en fil. AtomicFile gör att en krasch mitt i en skrivning aldrig
 * lämnar en halvskriven fil, och ProgressCodec tål skadade rader. Fel loggas men stoppar aldrig appen.
 */
final class ProgressRepository {
    private static final String TAG = "ProgressRepository";
    private static ProgressRepository instance;

    private final AtomicFile file;
    private Progress progress;

    private ProgressRepository(Context context) {
        file = new AtomicFile(new File(context.getFilesDir(), "progress.txt"));
    }

    static synchronized ProgressRepository get(Context context) {
        if (instance == null) instance = new ProgressRepository(context.getApplicationContext());
        return instance;
    }

    synchronized Progress progress() {
        if (progress == null) progress = load();
        return progress;
    }

    private Progress load() {
        try {
            String text = new String(file.readFully(), StandardCharsets.UTF_8);
            ProgressCodec.Result result = ProgressCodec.decode(text);
            if (result.skippedLines > 0) Log.w(TAG, "Hoppade över " + result.skippedLines + " skadade rader");
            return result.progress;
        } catch (FileNotFoundException e) {
            return new Progress(); // första körningen
        } catch (IOException | RuntimeException e) {
            Log.e(TAG, "Kunde inte läsa progression, börjar om", e);
            return new Progress();
        }
    }

    synchronized void save() {
        if (progress == null) return;
        FileOutputStream out = null;
        try {
            out = file.startWrite();
            out.write(ProgressCodec.encode(progress).getBytes(StandardCharsets.UTF_8));
            file.finishWrite(out);
        } catch (IOException e) {
            if (out != null) file.failWrite(out);
            Log.e(TAG, "Kunde inte spara progression", e);
        }
    }
}
