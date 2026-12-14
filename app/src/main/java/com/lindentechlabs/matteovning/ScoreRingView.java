package com.lindentechlabs.matteovning;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

/** Ring som fylls upp till andelen rätt, med "8/10" i mitten. */
public class ScoreRingView extends View {
    private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arc = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint big = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint small = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();

    private int correct;
    private int total = 1;
    private String label = "";
    private float shownFraction;

    public ScoreRingView(Context context) {
        this(context, null);
    }

    public ScoreRingView(Context context, AttributeSet attrs) {
        super(context, attrs);
        float d = getResources().getDisplayMetrics().density;
        track.setStyle(Paint.Style.STROKE);
        track.setStrokeWidth(14 * d);
        track.setColor(context.getColor(R.color.primary_soft));
        arc.setStyle(Paint.Style.STROKE);
        arc.setStrokeWidth(14 * d);
        arc.setStrokeCap(Paint.Cap.ROUND);
        arc.setColor(context.getColor(R.color.primary));
        big.setTextAlign(Paint.Align.CENTER);
        big.setColor(context.getColor(R.color.ink));
        big.setTypeface(getResources().getFont(R.font.nunito_extrabold));
        small.setTextAlign(Paint.Align.CENTER);
        small.setColor(context.getColor(R.color.ink_muted));
        small.setTypeface(getResources().getFont(R.font.nunito_bold));
    }

    public void setScore(int correct, int total, String label) {
        this.correct = correct;
        this.total = Math.max(1, total);
        this.label = label;
        setContentDescription(correct + " av " + total + " " + label);
        ValueAnimator anim = ValueAnimator.ofFloat(0f, (float) correct / this.total);
        anim.setDuration(900);
        anim.setInterpolator(new DecelerateInterpolator());
        anim.addUpdateListener(a -> {
            shownFraction = (float) a.getAnimatedValue();
            invalidate();
        });
        anim.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth(), h = getHeight();
        float inset = track.getStrokeWidth() / 2 + getPaddingLeft();
        float size = Math.min(w, h);
        oval.set((w - size) / 2 + inset, (h - size) / 2 + inset, (w + size) / 2 - inset, (h + size) / 2 - inset);
        canvas.drawArc(oval, 0, 360, false, track);
        if (shownFraction > 0) canvas.drawArc(oval, -90, 360 * shownFraction, false, arc);

        big.setTextSize(size * 0.24f);
        small.setTextSize(size * 0.09f);
        float cy = h / 2;
        canvas.drawText(correct + "/" + total, w / 2, cy + big.getTextSize() * 0.25f, big);
        canvas.drawText(label, w / 2, cy + big.getTextSize() * 0.25f + small.getTextSize() * 1.6f, small);
    }
}
