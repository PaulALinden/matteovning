package com.lindentechlabs.matteovning;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import com.lindentechlabs.matteovning.quiz.Operation;
import com.lindentechlabs.matteovning.quiz.Question;
import com.lindentechlabs.matteovning.quiz.QuizSession;
import java.util.List;

/** Sammanfattning efter ett pass, med de uppgifter som blev fel. */
public class ResultActivity extends Activity {
    private static final String EXTRA_SESSION = "session";

    public static Intent intent(Context context, QuizSession session) {
        return new Intent(context, ResultActivity.class).putExtra(EXTRA_SESSION, session);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        QuizSession session = Compat.serializable(getIntent(), EXTRA_SESSION);
        if (session == null) {
            finish();
            return;
        }

        int percent = session.percentCorrect();
        ((TextView) findViewById(R.id.textScore))
                .setText(getString(R.string.result_score, session.correctCount(), session.size()));
        ((TextView) findViewById(R.id.textPercent))
                .setText(getString(R.string.result_percent, percent));
        ((TextView) findViewById(R.id.textMessage)).setText(messageFor(percent));

        StringBuilder details = new StringBuilder(session.settings().difficulty().label()).append("  ·  ");
        for (Operation op : session.settings().operations()) details.append(op.symbol()).append(' ');
        ((TextView) findViewById(R.id.textDetails)).setText(details.toString().trim());

        List<Integer> mistakes = session.mistakeIndices();
        TextView textMistakes = findViewById(R.id.textMistakes);
        if (mistakes.isEmpty()) {
            findViewById(R.id.labelMistakes).setVisibility(View.GONE);
            textMistakes.setVisibility(View.GONE);
        } else {
            StringBuilder sb = new StringBuilder();
            for (int i : mistakes) {
                Question q = session.question(i);
                if (sb.length() > 0) sb.append('\n');
                sb.append(getString(R.string.mistake_line, q.text(), q.answer(), session.answerAt(i)));
            }
            textMistakes.setText(sb);
        }

        findViewById(R.id.buttonAgain).setOnClickListener(v -> {
            startActivity(QuizActivity.intent(this, session.settings()));
            finish();
        });
        findViewById(R.id.buttonSettings).setOnClickListener(v -> finish());
    }

    private int messageFor(int percent) {
        if (percent == 100) return R.string.msg_perfect;
        if (percent >= 80) return R.string.msg_great;
        if (percent >= 50) return R.string.msg_ok;
        return R.string.msg_practice;
    }
}
