package app.margyoil.extension;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

public class MargyOilSheetHeaderDrawable extends Drawable {
    public int oilColor;
    public int accentColor;
    public float curveDepthPx;
    public boolean glowEnabled;

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final Path arcPath = new Path();

    public MargyOilSheetHeaderDrawable(int oilColor, int accentColor, float curveDepthPx, boolean glowEnabled) {
        this.oilColor = oilColor;
        this.accentColor = accentColor;
        this.curveDepthPx = curveDepthPx;
        this.glowEnabled = glowEnabled;
        fillPaint.setStyle(Paint.Style.FILL);
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeWidth(5f);
        linePaint.setStrokeCap(Paint.Cap.ROUND);
    }

    @Override
    public void draw(Canvas canvas) {
        Rect b = getBounds();
        float w = b.width();
        float h = b.height();
        float arch = Math.max(12f, Math.min(h * 0.25f, curveDepthPx));

        path.reset();
        path.moveTo(0f, arch);
        path.cubicTo(w * 0.28f, -arch * 0.25f, w * 0.72f, -arch * 0.25f, w, arch);
        path.lineTo(w, h);
        path.lineTo(0f, h);
        path.close();

        fillPaint.setColor(oilColor);
        canvas.drawPath(path, fillPaint);

        if (glowEnabled) {
            arcPath.reset();
            arcPath.moveTo(w * 0.16f, arch * 0.42f);
            arcPath.cubicTo(w * 0.36f, -arch * 0.08f, w * 0.64f, -arch * 0.08f, w * 0.84f, arch * 0.42f);
            linePaint.setColor(accentColor);
            canvas.drawPath(arcPath, linePaint);
        }
    }

    @Override
    public void setAlpha(int alpha) {
        fillPaint.setAlpha(alpha);
        linePaint.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        fillPaint.setColorFilter(colorFilter);
        linePaint.setColorFilter(colorFilter);
    }

    @Override
    @SuppressWarnings("deprecation")
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
