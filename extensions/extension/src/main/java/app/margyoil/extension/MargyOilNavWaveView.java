package app.margyoil.extension;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.View;

public class MargyOilNavWaveView extends View {
    private OilConfig settings;
    private final MargyOilEngine engine = new MargyOilEngine();
    private final Paint bodyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path wavePath = new Path();
    private final Path crestPath = new Path();
    private long lastFrameMs = SystemClock.uptimeMillis();
    private final float[] tabCenters = new float[] { 0.10f, 0.30f, 0.50f, 0.70f, 0.90f };

    public MargyOilNavWaveView(Context context) {
        super(context);
        settings = OilConfig.load(context);
        bodyPaint.setStyle(Paint.Style.FILL);
        glowPaint.setStyle(Paint.Style.STROKE);
        glowPaint.setStrokeCap(Paint.Cap.ROUND);
        rimPaint.setStyle(Paint.Style.STROKE);
        rimPaint.setColor(Color.argb(48, 255, 255, 255));
        setClickable(false);
        setFocusable(false);
    }

    public void setSettings(OilConfig cfg) {
        this.settings = cfg;
        invalidate();
    }

    public void selectTab(int index) {
        int safe = Math.max(0, Math.min(tabCenters.length - 1, index));
        engine.impulseTabSwitch(tabCenters[safe]);
        postInvalidateOnAnimation();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (!settings.navWaveEnabled || getWidth() == 0 || getHeight() == 0) return;

        long now = SystemClock.uptimeMillis();
        float dt = (now - lastFrameMs) / 1000f;
        lastFrameMs = now;
        engine.step(dt, settings.viscosity);

        float w = getWidth();
        float h = getHeight();
        float baseLine = h - dp(56f);
        float peakHeight = dp(18f + (1f - settings.viscosity) * 4f) * engine.bulge;
        float moundHalfWidth = dp(48f + settings.viscosity * 22f);

        float centerX = engine.waveX * w;
        float trailX = engine.trailX * w;
        float stretch = Math.max(-dp(36f), Math.min(dp(36f), centerX - trailX));

        wavePath.reset();
        crestPath.reset();

        int steps = 48;
        for (int i = 0; i <= steps; i++) {
            float t = i / (float) steps;
            float x = t * w;
            float dxMain = (x - centerX) / moundHalfWidth;
            float dxTrail = (x - (centerX - stretch * 0.55f)) / (moundHalfWidth * 1.15f);
            float mainBell = (float) Math.exp(-dxMain * dxMain * 2.2);
            float trailBell = (float) Math.exp(-dxTrail * dxTrail * 2.6) * (0.25f + settings.viscosity * 0.25f);
            float ripple = engine.ambientRipple(t, settings.viscosity) * peakHeight;

            float y = baseLine - (mainBell + trailBell) * peakHeight - ripple;
            if (i == 0) {
                wavePath.moveTo(x, y);
                crestPath.moveTo(x, y);
            } else {
                wavePath.lineTo(x, y);
                crestPath.lineTo(x, y);
            }
        }

        wavePath.lineTo(w, h);
        wavePath.lineTo(0f, h);
        wavePath.close();

        bodyPaint.setColor(settings.effectiveOilBodyColor());
        canvas.drawPath(wavePath, bodyPaint);

        rimPaint.setStrokeWidth(dp(1.2f));
        canvas.drawPath(crestPath, rimPaint);

        if (settings.glowEnabled) {
            int glowColor = settings.mode == OilConfig.MODE_IRIDESCENT
                ? Color.HSVToColor(new float[] { (engine.timeSeconds * 48f) % 360f, 0.65f, 1f })
                : settings.glowColor;
            float blurBonus = settings.motionBlurEnabled ? settings.motionBlurStrength * 1.8f : 0f;
            glowPaint.setStrokeWidth(dp(2.8f + blurBonus));
            glowPaint.setShader(new LinearGradient(
                Math.max(0f, centerX - moundHalfWidth * 1.3f), 0f,
                Math.min(w, centerX + moundHalfWidth * 1.3f), 0f,
                new int[] { Color.TRANSPARENT, glowColor, Color.WHITE, glowColor, Color.TRANSPARENT },
                new float[] { 0f, 0.28f, 0.5f, 0.72f, 1f },
                Shader.TileMode.CLAMP
            ));
            canvas.drawPath(crestPath, glowPaint);
            glowPaint.setShader(null);
        }

        postInvalidateOnAnimation();
    }

    private float dp(float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }
}
