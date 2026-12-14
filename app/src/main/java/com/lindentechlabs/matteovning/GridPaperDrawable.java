package com.lindentechlabs.matteovning;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

/** Bakgrund som ser ut som ett rutat mattehäfte (eller en griffeltavla i mörkt läge). */
final class GridPaperDrawable extends Drawable {
    private static final float CELL_DP = 22f;

    private final int paperColor;
    private final Paint linePaint = new Paint();
    private final float cell;

    GridPaperDrawable(Context context) {
        float density = context.getResources().getDisplayMetrics().density;
        paperColor = context.getColor(R.color.paper);
        linePaint.setColor(context.getColor(R.color.grid));
        linePaint.setStrokeWidth(Math.max(1f, density));
        cell = CELL_DP * density;
    }

    @Override
    public void draw(Canvas canvas) {
        Rect b = getBounds();
        canvas.drawColor(paperColor);
        for (float x = b.left + cell / 2; x < b.right; x += cell) {
            canvas.drawLine(x, b.top, x, b.bottom, linePaint);
        }
        for (float y = b.top + cell / 2; y < b.bottom; y += cell) {
            canvas.drawLine(b.left, y, b.right, y, linePaint);
        }
    }

    @Override
    public void setAlpha(int alpha) {
        linePaint.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        linePaint.setColorFilter(colorFilter);
    }

    @Override
    @SuppressWarnings("deprecation")
    public int getOpacity() {
        return PixelFormat.OPAQUE;
    }
}
