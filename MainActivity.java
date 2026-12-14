package com.lindentechlabs.matteovning;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.NumberPicker;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import com.lindentechlabs.matteovning.quiz.Difficulty;
import com.lindentechlabs.matteovning.quiz.Operation;
import com.lindentechlabs.matteovning.quiz.QuizSettings;
import java.util.ArrayList;
import java.util.List;

/** Startskärm: välj antal uppgifter, svårighetsgrad och räknesätt. */
public class MainActivity extends Activity {
    private static final int[] COUNTS = {5, 10, 15, 20, 25, 30, 40, 50};
    private static final String PREFS = "settings";
    private static final String KEY_COUNT_INDEX = "countIndex";
    private static final String KEY_DIFFICULTY = "difficulty";

    private NumberPicker pickerCount;
    private RadioGroup groupDifficulty;
    private RadioButton radioEasy, radioMedium, radioHard;
    private TextView textDifficultyHint;
    private CheckBox checkAdd, checkSubtract, checkMultiply, checkDivide;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        pickerCount = findViewById(R.id.pickerCount);
        groupDifficulty = findViewById(R.id.groupDifficulty);
        radioEasy = findViewById(R.id.radioEasy);
        radioMedium = findViewById(R.id.radioMedium);
        radioHard = findViewById(R.id.radioHard);
        textDifficultyHint = findViewById(R.id.textDifficultyHint);
        checkAdd = findViewById(R.id.checkAdd);
        checkSubtract = findViewById(R.id.checkSubtract);
        checkMultiply = findViewById(R.id.checkMultiply);
        checkDivide = findViewById(R.id.checkDivide);
        Button buttonStart = findViewById(R.id.buttonStart);

        String[] labels = new String[COUNTS.length];
        for (int i = 0; i < COUNTS.length; i++) labels[i] = String.valueOf(COUNTS[i]);
        pickerCount.setMinValue(0);
        pickerCount.setMaxValue(COUNTS.length - 1);
        pickerCount.setDisplayedValues(labels);
        pickerCount.setWrapSelectorWheel(false);

        radioEasy.setText(Difficulty.EASY.label());
        radioMedium.setText(Difficulty.MEDIUM.label());
        radioHard.setText(Difficulty.HARD.label());
        groupDifficulty.setOnCheckedChangeListener((group, id) -> updateHint());

        restoreSettings();
        updateHint();

        buttonStart.setOnClickListener(v -> start());
    }

    private void start() {
        List<Operation> ops = selectedOperations();
        if (ops.isEmpty()) {
            Toast.makeText(this, R.string.choose_operation, Toast.LENGTH_SHORT).show();
            return;
        }
        QuizSettings settings = new QuizSettings(COUNTS[pickerCount.getValue()], selectedDifficulty(), ops);
        saveSettings(settings);
        startActivity(QuizActivity.intent(this, settings));
    }

    private Difficulty selectedDifficulty() {
        int id = groupDifficulty.getCheckedRadioButtonId();
        if (id == R.id.radioMedium) return Difficulty.MEDIUM;
        if (id == R.id.radioHard) return Difficulty.HARD;
        return Difficulty.EASY;
    }

    private List<Operation> selectedOperations() {
        List<Operation> ops = new ArrayList<>();
        if (checkAdd.isChecked()) ops.add(Operation.ADD);
        if (checkSubtract.isChecked()) ops.add(Operation.SUBTRACT);
        if (checkMultiply.isChecked()) ops.add(Operation.MULTIPLY);
        if (checkDivide.isChecked()) ops.add(Operation.DIVIDE);
        return ops;
    }

    private void updateHint() {
        textDifficultyHint.setText(selectedDifficulty().description());
    }

    private void restoreSettings() {
        SharedPreferences p = getSharedPreferences(PREFS, MODE_PRIVATE);
        pickerCount.setValue(Math.min(p.getInt(KEY_COUNT_INDEX, 1), COUNTS.length - 1));

        Difficulty d;
        try {
            d = Difficulty.valueOf(p.getString(KEY_DIFFICULTY, Difficulty.EASY.name()));
        } catch (IllegalArgumentException e) {
            d = Difficulty.EASY;
        }
        groupDifficulty.check(d == Difficulty.HARD ? R.id.radioHard
                : d == Difficulty.MEDIUM ? R.id.radioMedium : R.id.radioEasy);

        checkAdd.setChecked(p.getBoolean(Operation.ADD.name(), true));
        checkSubtract.setChecked(p.getBoolean(Operation.SUBTRACT.name(), true));
        checkMultiply.setChecked(p.getBoolean(Operation.MULTIPLY.name(), false));
        checkDivide.setChecked(p.getBoolean(Operation.DIVIDE.name(), false));
    }

    private void saveSettings(QuizSettings s) {
        SharedPreferences.Editor e = getSharedPreferences(PREFS, MODE_PRIVATE).edit();
        e.putInt(KEY_COUNT_INDEX, pickerCount.getValue());
        e.putString(KEY_DIFFICULTY, s.difficulty().name());
        for (Operation op : Operation.values()) e.putBoolean(op.name(), s.operations().contains(op));
        e.apply();
    }
}
