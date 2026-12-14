package com.lindentechlabs.matteovning;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputFilter;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.lindentechlabs.matteovning.quiz.QuestionGenerator;
import com.lindentechlabs.matteovning.quiz.QuizSession;
import com.lindentechlabs.matteovning.quiz.QuizSettings;
import java.util.Random;

/** Visar en uppgift i taget, tar emot svar och ger direkt återkoppling. */
public class QuizActivity extends Activity {
    private static final String EXTRA_SETTINGS = "settings";
    private static final String STATE_SESSION = "session";

    private QuizSession session;
    private boolean inputLocked;

    private TextView textProgress, textScore, textQuestion, textFeedback;
    private ProgressBar progressBar;
    private EditText editAnswer;
    private Button buttonAction;

    public static Intent intent(Context context, QuizSettings settings) {
        return new Intent(context, QuizActivity.class).putExtra(EXTRA_SETTINGS, settings);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        textProgress = findViewById(R.id.textProgress);
        textScore = findViewById(R.id.textScore);
        textQuestion = findViewById(R.id.textQuestion);
        textFeedback = findViewById(R.id.textFeedback);
        progressBar = findViewById(R.id.progressBar);
        editAnswer = findViewById(R.id.editAnswer);
        buttonAction = findViewById(R.id.buttonAction);

        if (savedInstanceState != null) {
            session = Compat.serializable(savedInstanceState, STATE_SESSION);
        }
        if (session == null) {
            QuizSettings settings = Compat.serializable(getIntent(), EXTRA_SETTINGS);
            if (settings == null) {
                finish();
                return;
            }
            session = QuizSession.create(settings, new QuestionGenerator(new Random()));
        }

        // Spärra fältet efter att man svarat, men behåll fokus så tangentbordets "Klar" går till nästa.
        InputFilter lock = (source, start, end, dest, dstart, dend) ->
                inputLocked ? dest.subSequence(dstart, dend) : null;
        editAnswer.setFilters(new InputFilter[]{lock, new InputFilter.LengthFilter(7)});

        editAnswer.setOnEditorActionListener((v, actionId, event) -> {
            boolean enter = event != null
                    && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_DOWN;
            if (actionId == EditorInfo.IME_ACTION_DONE || enter) {
                onAction();
                return true;
            }
            return false;
        });
        buttonAction.setOnClickListener(v -> onAction());

        progressBar.setMax(session.size());
        render();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putSerializable(STATE_SESSION, session);
    }

    private void onAction() {
        if (!session.isCurrentAnswered()) {
            String raw = editAnswer.getText().toString().trim().replace('−', '-');
            int value;
            try {
                value = Integer.parseInt(raw);
            } catch (NumberFormatException e) {
                textFeedback.setTextColor(getColor(R.color.text_muted));
                textFeedback.setText(R.string.enter_answer);
                return;
            }
            session.submit(value);
            render();
        } else if (session.hasNext()) {
            session.advance();
            render();
        } else {
            startActivity(ResultActivity.intent(this, session));
            finish();
        }
    }

    private void render() {
        int i = session.currentIndex();
        textProgress.setText(getString(R.string.progress, i + 1, session.size()));
        textScore.setText(getString(R.string.score, session.correctCount()));
        progressBar.setProgress(session.answeredCount());
        textQuestion.setText(session.current().text());

        inputLocked = false;
        if (session.isCurrentAnswered()) {
            boolean correct = session.isCorrect(i);
            int color = getColor(correct ? R.color.correct : R.color.wrong);
            editAnswer.setText(String.valueOf(session.answerAt(i)));
            editAnswer.setTextColor(color);
            editAnswer.setCursorVisible(false);
            textFeedback.setTextColor(color);
            textFeedback.setText(correct
                    ? getString(R.string.correct)
                    : getString(R.string.wrong, session.current().answer()));
            buttonAction.setText(session.hasNext() ? R.string.next : R.string.show_result);
            inputLocked = true;
        } else {
            editAnswer.setText("");
            editAnswer.setTextColor(getColor(R.color.text));
            editAnswer.setCursorVisible(true);
            textFeedback.setText("");
            buttonAction.setText(R.string.answer);
        }
        editAnswer.setSelection(editAnswer.getText().length());
        editAnswer.requestFocus();
    }
}
