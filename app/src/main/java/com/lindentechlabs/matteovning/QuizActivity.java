package com.lindentechlabs.matteovning;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.lindentechlabs.matteovning.quiz.AnswerInput;
import com.lindentechlabs.matteovning.quiz.Question;
import com.lindentechlabs.matteovning.quiz.QuestionGenerator;
import com.lindentechlabs.matteovning.quiz.QuizSession;
import com.lindentechlabs.matteovning.quiz.QuizSettings;
import java.time.LocalDate;
import java.util.Random;

/** Visar en uppgift i taget med egen sifferpanel, tar tid och ger direkt återkoppling. */
public class QuizActivity extends BaseActivity {
    private static final String EXTRA_SETTINGS = "settings";
    private static final String STATE_SESSION = "session";
    private static final String STATE_INPUT = "input";
    private static final String STATE_ELAPSED = "elapsed";
    private static final int[] DIGIT_KEYS = {
            R.id.key0, R.id.key1, R.id.key2, R.id.key3, R.id.key4,
            R.id.key5, R.id.key6, R.id.key7, R.id.key8, R.id.key9};

    private QuizSession session;
    private AnswerInput input;
    private ProgressRepository repository;

    /** Tidtagning som pausas när appen inte syns, så en avbruten pendling inte ger "långsamt". */
    private long accumulatedMillis;
    private long resumedAt = -1;

    private TextView textProgress, textStreak, textQuestion, textAnswer, textFeedback;
    private ProgressBar progressBar;
    private Button buttonAction;
    private View cardQuestion, keySign, keyBackspace;
    private final View[] digitKeys = new View[10];

    public static Intent intent(Context context, QuizSettings settings) {
        return new Intent(context, QuizActivity.class).putExtra(EXTRA_SETTINGS, settings);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);
        repository = ProgressRepository.get(this);

        textProgress = findViewById(R.id.textProgress);
        textStreak = findViewById(R.id.textStreak);
        textQuestion = findViewById(R.id.textQuestion);
        textAnswer = findViewById(R.id.textAnswer);
        textFeedback = findViewById(R.id.textFeedback);
        progressBar = findViewById(R.id.progressBar);
        buttonAction = findViewById(R.id.buttonAction);
        cardQuestion = findViewById(R.id.cardQuestion);
        keySign = findViewById(R.id.keySign);
        keyBackspace = findViewById(R.id.keyBackspace);

        if (savedInstanceState != null) {
            session = Compat.serializable(savedInstanceState, STATE_SESSION);
            input = Compat.serializable(savedInstanceState, STATE_INPUT);
            accumulatedMillis = savedInstanceState.getLong(STATE_ELAPSED);
        }
        if (session == null) {
            QuizSettings settings = Compat.serializable(getIntent(), EXTRA_SETTINGS);
            if (settings == null) {
                finish();
                return;
            }
            Random random = new Random();
            session = QuizSession.create(settings, new QuestionGenerator(random),
                    repository.progress(), random, System.currentTimeMillis());
            accumulatedMillis = 0;
        }
        if (input == null) input = new AnswerInput();

        for (int d = 0; d <= 9; d++) {
            final int digit = d;
            digitKeys[d] = findViewById(DIGIT_KEYS[d]);
            digitKeys[d].setOnClickListener(v -> onDigit(v, digit));
        }
        keySign.setOnClickListener(v -> {
            if (session.isCurrentAnswered()) return;
            tap(v);
            input.toggleSign();
            render();
        });
        keyBackspace.setOnClickListener(v -> {
            if (session.isCurrentAnswered()) return;
            tap(v);
            input.backspace();
            render();
        });
        keyBackspace.setOnLongClickListener(v -> {
            if (session.isCurrentAnswered()) return false;
            input.clear();
            render();
            return true;
        });
        buttonAction.setOnClickListener(v -> onAction());
        findViewById(R.id.buttonClose).setOnClickListener(v -> confirmQuit());

        progressBar.setMax(session.size());
        render();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!session.isCurrentAnswered()) resumedAt = SystemClock.elapsedRealtime();
    }

    @Override
    protected void onPause() {
        super.onPause();
        accumulatedMillis = elapsed();
        resumedAt = -1;
        repository.save(); // inget går förlorat om appen stängs mitt i ett pass
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putSerializable(STATE_SESSION, session);
        outState.putSerializable(STATE_INPUT, input);
        outState.putLong(STATE_ELAPSED, elapsed());
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        confirmQuit();
    }

    /** Stöd för fysiskt tangentbord (och emulatorn). */
    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode >= KeyEvent.KEYCODE_0 && keyCode <= KeyEvent.KEYCODE_9) {
            onDigit(null, keyCode - KeyEvent.KEYCODE_0);
            return true;
        }
        if (keyCode >= KeyEvent.KEYCODE_NUMPAD_0 && keyCode <= KeyEvent.KEYCODE_NUMPAD_9) {
            onDigit(null, keyCode - KeyEvent.KEYCODE_NUMPAD_0);
            return true;
        }
        switch (keyCode) {
            case KeyEvent.KEYCODE_MINUS:
            case KeyEvent.KEYCODE_NUMPAD_SUBTRACT:
                keySign.performClick();
                return true;
            case KeyEvent.KEYCODE_DEL:
                keyBackspace.performClick();
                return true;
            case KeyEvent.KEYCODE_ENTER:
            case KeyEvent.KEYCODE_NUMPAD_ENTER:
                if (buttonAction.isEnabled()) onAction();
                return true;
            default:
                return super.onKeyDown(keyCode, event);
        }
    }

    private void onDigit(View key, int digit) {
        if (session.isCurrentAnswered()) return;
        if (key != null) tap(key);
        input.appendDigit(digit);
        render();
    }

    private void onAction() {
        if (!session.isCurrentAnswered()) {
            Integer value = input.value();
            if (value == null) return; // knappen är avstängd, men var säker
            long millis = elapsed();
            resumedAt = -1;
            accumulatedMillis = millis;
            Question q = session.current();
            boolean correct = session.submit(value, millis);
            repository.progress().record(q, session.settings().difficulty(), correct, millis,
                    System.currentTimeMillis());
            feedback(correct);
            render();
        } else if (session.hasNext()) {
            session.advance();
            input.clear();
            accumulatedMillis = 0;
            resumedAt = SystemClock.elapsedRealtime();
            render();
        } else {
            repository.progress().markPracticed(LocalDate.now());
            repository.save();
            startActivity(ResultActivity.intent(this, session));
            finish();
        }
    }

    private long elapsed() {
        return accumulatedMillis + (resumedAt >= 0 ? SystemClock.elapsedRealtime() - resumedAt : 0);
    }

    private void render() {
        int i = session.currentIndex();
        boolean answered = session.isCurrentAnswered();

        textProgress.setText(getString(R.string.progress, i + 1, session.size()));
        int streak = session.currentStreak();
        textStreak.setText(streak >= 2 ? getString(R.string.streak, streak) : "");
        progressBar.setProgress(session.answeredCount(), true);
        textQuestion.setText(MathText.question(session.current()));

        if (answered) {
            boolean correct = session.isCorrect(i);
            int color = getColor(correct ? R.color.correct : R.color.wrong);
            textAnswer.setText(MathText.number(session.answerAt(i)));
            textAnswer.setTextColor(color);
            textFeedback.setText(correct
                    ? getString(R.string.correct_time, MathText.seconds(session.millisAt(i)))
                    : getString(R.string.wrong, MathText.number(session.current().answer())));
            textFeedback.setTextColor(color);
            textFeedback.setBackgroundTintList(ColorStateList.valueOf(
                    getColor(correct ? R.color.correct_soft : R.color.wrong_soft)));
            textFeedback.setVisibility(View.VISIBLE);
            buttonAction.setText(session.hasNext() ? R.string.next : R.string.show_result);
            buttonAction.setEnabled(true);
        } else {
            boolean empty = input.isEmpty() && input.display().isEmpty();
            textAnswer.setText(empty ? getString(R.string.answer_placeholder) : input.display());
            textAnswer.setTextColor(getColor(empty ? R.color.ink_muted : R.color.ink));
            textFeedback.setVisibility(View.INVISIBLE);
            buttonAction.setText(R.string.answer);
            buttonAction.setEnabled(!input.isEmpty());
        }

        float keyAlpha = answered ? 0.4f : 1f;
        for (View k : digitKeys) {
            k.setEnabled(!answered);
            k.setAlpha(keyAlpha);
        }
        keySign.setEnabled(!answered);
        keySign.setAlpha(keyAlpha);
        keyBackspace.setEnabled(!answered);
        keyBackspace.setAlpha(keyAlpha);
    }

    private void feedback(boolean correct) {
        float d = getResources().getDisplayMetrics().density;
        if (correct) {
            AnimatorSet pop = new AnimatorSet();
            pop.playTogether(
                    ObjectAnimator.ofFloat(cardQuestion, View.SCALE_X, 1f, 1.04f, 1f),
                    ObjectAnimator.ofFloat(cardQuestion, View.SCALE_Y, 1f, 1.04f, 1f));
            pop.setDuration(260);
            pop.start();
        } else {
            ObjectAnimator shake = ObjectAnimator.ofFloat(cardQuestion, View.TRANSLATION_X,
                    0, -14 * d, 14 * d, -9 * d, 9 * d, -4 * d, 4 * d, 0);
            shake.setDuration(420);
            shake.start();
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            cardQuestion.performHapticFeedback(correct
                    ? HapticFeedbackConstants.CONFIRM : HapticFeedbackConstants.REJECT);
        } else if (!correct) {
            cardQuestion.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        }
    }

    private static void tap(View v) {
        v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
    }

    private void confirmQuit() {
        if (session.answeredCount() == 0) {
            finish();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.quit_title)
                .setMessage(R.string.quit_message)
                .setPositiveButton(R.string.quit_yes, (dialog, which) -> finish())
                .setNegativeButton(R.string.quit_no, null)
                .show();
    }
}
