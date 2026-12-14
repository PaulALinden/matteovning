package com.lindentechlabs.matteovning;

import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.RelativeSizeSpan;
import android.text.style.SuperscriptSpan;
import com.lindentechlabs.matteovning.quiz.Operation;
import com.lindentechlabs.matteovning.quiz.Question;
import java.util.List;
import java.util.Locale;

/** Formaterar matematik för skärmen: upphöjda exponenter, riktiga minustecken, svensk decimal. */
final class MathText {
    private static final Locale SWEDISH = Locale.forLanguageTag("sv-SE");

    private MathText() {}

    /** "7 × 8 =" eller "3⁴ =" (exponenten upphöjd). */
    static CharSequence question(Question q) {
        SpannableStringBuilder sb = new SpannableStringBuilder();
        if (q.operation() == Operation.POWER) {
            sb.append(number(q.left()));
            int start = sb.length();
            sb.append(String.valueOf(q.right()));
            sb.setSpan(new SuperscriptSpan(), start, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            sb.setSpan(new RelativeSizeSpan(0.6f), start, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        } else {
            sb.append(number(q.left())).append(' ').append(q.operation().symbol()).append(' ').append(number(q.right()));
        }
        return sb.append(" =");
    }

    /** "7 × 8 = 56" */
    static CharSequence equation(Question q) {
        return new SpannableStringBuilder(question(q)).append(' ').append(number(q.answer()));
    }

    static String number(int n) {
        return n < 0 ? "−" + (-(long) n) : String.valueOf(n);
    }

    static String seconds(long millis) {
        return String.format(SWEDISH, "%.1f s", millis / 1000.0);
    }

    static String operationLabel(Operation op) {
        return op == Operation.POWER ? "x²" : op.symbol();
    }

    static String operations(List<Operation> ops) {
        StringBuilder sb = new StringBuilder();
        for (Operation op : ops) {
            if (sb.length() > 0) sb.append("  ");
            sb.append(operationLabel(op));
        }
        return sb.toString();
    }
}
