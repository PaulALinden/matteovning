package com.lindentechlabs.matteovning;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.lindentechlabs.matteovning.quiz.Question;
import com.lindentechlabs.matteovning.quiz.QuizSession;
import com.lindentechlabs.matteovning.quiz.QuizSettings;
import java.util.List;

/** Sammanfattning efter ett pass, med de uppgifter som blev fel. */
public class ResultActivity extends BaseActivity {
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
        QuizSettings settings = session.settings();
        int percent = session.percentCorrect();

        ((TextView) findViewById(R.id.textTitle)).setText(messageFor(percent));
        String level = settings.isReview() ? getString(R.string.review_label) : settings.difficulty().label();
        ((TextView) findViewById(R.id.textSubtitle))
                .setText(level + "  ·  " + MathText.operations(settings.operations()));
        ((ScoreRingView) findViewById(R.id.ring))
                .setScore(session.correctCount(), session.size(), getString(R.string.result_ring_label));
        ((TextView) findViewById(R.id.textPercent)).setText(getString(R.string.percent, percent));
        ((TextView) findViewById(R.id.textAvgTime)).setText(MathText.seconds(session.averageMillis()));
        ((TextView) findViewById(R.id.textBestStreak)).setText(String.valueOf(session.bestStreak()));

        renderMistakes(session);

        List<Question> mistakes = session.mistakes();
        Button review = findViewById(R.id.buttonReviewMistakes);
        if (mistakes.isEmpty()) {
            review.setVisibility(View.GONE);
        } else {
            review.setText(getString(R.string.review_mistakes, mistakes.size()));
            review.setOnClickListener(v -> {
                startActivity(QuizActivity.intent(this, QuizSettings.review(mistakes, settings.difficulty())));
                finish();
            });
        }
        findViewById(R.id.buttonAgain).setOnClickListener(v -> {
            startActivity(QuizActivity.intent(this, settings));
            finish();
        });
        findViewById(R.id.buttonHome).setOnClickListener(v -> finish());
    }

    private void renderMistakes(QuizSession session) {
        List<Integer> mistakes = session.mistakeIndices();
        LinearLayout container = findViewById(R.id.containerMistakes);
        if (mistakes.isEmpty()) {
            findViewById(R.id.labelMistakes).setVisibility(View.GONE);
            container.setVisibility(View.GONE);
            return;
        }
        float d = getResources().getDisplayMetrics().density;
        for (int i : mistakes) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, (int) (8 * d), 0, (int) (8 * d));

            TextView eq = new TextView(this);
            eq.setText(MathText.equation(session.question(i)));
            eq.setTextSize(20);
            eq.setTypeface(getResources().getFont(R.font.nunito_bold));
            row.addView(eq, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

            TextView yours = new TextView(this);
            yours.setText(getString(R.string.you_answered, MathText.number(session.answerAt(i))));
            yours.setTextColor(getColor(R.color.wrong));
            yours.setTextSize(15);
            row.addView(yours);

            container.addView(row);
        }
    }

    private int messageFor(int percent) {
        if (percent == 100) return R.string.msg_perfect;
        if (percent >= 80) return R.string.msg_great;
        if (percent >= 50) return R.string.msg_ok;
        return R.string.msg_practice;
    }
}
