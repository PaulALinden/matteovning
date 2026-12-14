package com.lindentechlabs.matteovning;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import com.lindentechlabs.matteovning.quiz.Difficulty;
import com.lindentechlabs.matteovning.quiz.Operation;
import com.lindentechlabs.matteovning.quiz.Progress;
import com.lindentechlabs.matteovning.quiz.Question;
import com.lindentechlabs.matteovning.quiz.QuizSettings;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Startskärm: progression, antal uppgifter, nivå och räknesätt. */
public class MainActivity extends BaseActivity {
    private static final int MIN_COUNT = 5, MAX_COUNT = 50, STEP = 5, DEFAULT_COUNT = 10;
    private static final String PREFS = "settings";
    private static final String KEY_COUNT = "count";
    private static final String KEY_DIFFICULTY = "difficulty";

    private int count;
    private TextView textCount, textDifficultyHint, statStreak, statMastered, statPractice, textProgressEmpty;
    private Button buttonMinus, buttonPlus, buttonReview;
    private RadioGroup groupDifficulty;
    private View rowStats;
    private final Map<Operation, CheckBox> opChecks = new EnumMap<>(Operation.class);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        textCount = findViewById(R.id.textCount);
        textDifficultyHint = findViewById(R.id.textDifficultyHint);
        statStreak = findViewById(R.id.statStreak);
        statMastered = findViewById(R.id.statMastered);
        statPractice = findViewById(R.id.statPractice);
        textProgressEmpty = findViewById(R.id.textProgressEmpty);
        rowStats = findViewById(R.id.rowStats);
        buttonMinus = findViewById(R.id.buttonMinus);
        buttonPlus = findViewById(R.id.buttonPlus);
        buttonReview = findViewById(R.id.buttonReview);
        groupDifficulty = findViewById(R.id.groupDifficulty);
        opChecks.put(Operation.ADD, findViewById(R.id.checkAdd));
        opChecks.put(Operation.SUBTRACT, findViewById(R.id.checkSubtract));
        opChecks.put(Operation.MULTIPLY, findViewById(R.id.checkMultiply));
        opChecks.put(Operation.DIVIDE, findViewById(R.id.checkDivide));
        opChecks.put(Operation.POWER, findViewById(R.id.checkPower));

        ((TextView) findViewById(R.id.radioEasy)).setText(Difficulty.EASY.label());
        ((TextView) findViewById(R.id.radioMedium)).setText(Difficulty.MEDIUM.label());
        ((TextView) findViewById(R.id.radioHard)).setText(Difficulty.HARD.label());
        groupDifficulty.setOnCheckedChangeListener((group, id) -> updateHint());

        buttonMinus.setOnClickListener(v -> setCount(count - STEP));
        buttonPlus.setOnClickListener(v -> setCount(count + STEP));
        findViewById(R.id.buttonStart).setOnClickListener(v -> start());
        buttonReview.setOnClickListener(v -> startReview());

        restoreSettings();
        updateHint();
    }

    @Override
    protected void onResume() {
        super.onResume();
        renderProgress(); // uppdateras när man kommer tillbaka från ett pass
    }

    private void renderProgress() {
        Progress.Summary s = ProgressRepository.get(this).progress().summary(LocalDate.now());
        boolean empty = s.seen == 0;
        rowStats.setVisibility(empty ? View.GONE : View.VISIBLE);
        textProgressEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        statStreak.setText(String.valueOf(s.dayStreak));
        statMastered.setText(String.valueOf(s.mastered));
        statPractice.setText(String.valueOf(s.needsPractice));
        buttonReview.setVisibility(s.needsPractice > 0 ? View.VISIBLE : View.GONE);
        buttonReview.setText(getString(R.string.review_weak, s.needsPractice));
    }

    private void start() {
        List<Operation> ops = selectedOperations();
        if (ops.isEmpty()) {
            Toast.makeText(this, R.string.choose_operation, Toast.LENGTH_SHORT).show();
            return;
        }
        QuizSettings settings = new QuizSettings(count, selectedDifficulty(), ops);
        saveSettings(settings);
        startActivity(QuizActivity.intent(this, settings));
    }

    private void startReview() {
        List<Question> weak = ProgressRepository.get(this).progress().weakest(count);
        if (weak.isEmpty()) {
            renderProgress();
            return;
        }
        startActivity(QuizActivity.intent(this, QuizSettings.review(weak, selectedDifficulty())));
    }

    private void setCount(int value) {
        count = Math.max(MIN_COUNT, Math.min(MAX_COUNT, value));
        textCount.setText(String.valueOf(count));
        buttonMinus.setEnabled(count > MIN_COUNT);
        buttonPlus.setEnabled(count < MAX_COUNT);
    }

    private Difficulty selectedDifficulty() {
        int id = groupDifficulty.getCheckedRadioButtonId();
        if (id == R.id.radioMedium) return Difficulty.MEDIUM;
        if (id == R.id.radioHard) return Difficulty.HARD;
        return Difficulty.EASY;
    }

    private List<Operation> selectedOperations() {
        List<Operation> ops = new ArrayList<>();
        for (Map.Entry<Operation, CheckBox> e : opChecks.entrySet()) {
            if (e.getValue().isChecked()) ops.add(e.getKey());
        }
        return ops;
    }

    private void updateHint() {
        textDifficultyHint.setText(selectedDifficulty().description());
    }

    private void restoreSettings() {
        SharedPreferences p = getSharedPreferences(PREFS, MODE_PRIVATE);
        int stored = p.getInt(KEY_COUNT, DEFAULT_COUNT);
        setCount(stored - stored % STEP);

        Difficulty d;
        try {
            d = Difficulty.valueOf(p.getString(KEY_DIFFICULTY, Difficulty.EASY.name()));
        } catch (IllegalArgumentException | ClassCastException e) {
            d = Difficulty.EASY;
        }
        groupDifficulty.check(d == Difficulty.HARD ? R.id.radioHard
                : d == Difficulty.MEDIUM ? R.id.radioMedium : R.id.radioEasy);

        for (Map.Entry<Operation, CheckBox> e : opChecks.entrySet()) {
            boolean byDefault = e.getKey() == Operation.ADD || e.getKey() == Operation.SUBTRACT;
            e.getValue().setChecked(p.getBoolean(e.getKey().name(), byDefault));
        }
    }

    private void saveSettings(QuizSettings s) {
        SharedPreferences.Editor e = getSharedPreferences(PREFS, MODE_PRIVATE).edit();
        e.putInt(KEY_COUNT, count);
        e.putString(KEY_DIFFICULTY, s.difficulty().name());
        for (Operation op : Operation.values()) e.putBoolean(op.name(), s.operations().contains(op));
        e.apply();
    }
}
