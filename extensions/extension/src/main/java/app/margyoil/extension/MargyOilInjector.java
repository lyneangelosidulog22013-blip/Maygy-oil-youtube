package app.margyoil.extension;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import java.lang.ref.WeakReference;

@SuppressWarnings("unused")
public class MargyOilInjector {
    private static WeakReference<MargyOilNavWaveView> navWaveRef;
    private static final String OVERLAY_TAG = "margy_oil_overlay_root";

    public static void seedDefaultAccent(Activity activity, String hexColor) {
        if (activity != null && hexColor != null) {
            OilConfig.seedAccentIfUnset(activity.getApplicationContext(), hexColor);
        }
    }

    public static void onTabSelected(int index) {
        MargyOilNavWaveView v = navWaveRef != null ? navWaveRef.get() : null;
        if (v != null) v.selectTab(index);
    }

    public static void attachTo(final Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        final View decor = activity.getWindow().getDecorView();
        decor.post(() -> mount(activity, decor));
        decor.postDelayed(() -> mount(activity, decor), 800L);
        decor.postDelayed(() -> mount(activity, decor), 2200L);
    }

    private static void mount(final Activity activity, View decor) {
        if (activity.isFinishing() || !(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(OVERLAY_TAG);
        if (existing != null) {
            existing.bringToFront();
            return;
        }

        final OilConfig initial = OilConfig.load(activity);
        FrameLayout overlay = new FrameLayout(activity);
        overlay.setTag(OVERLAY_TAG);
        overlay.setClickable(false);
        overlay.setFocusable(false);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            overlay.setElevation(dp(activity, 32f));
            overlay.setTranslationZ(dp(activity, 32f));
        }

        final MargyOilNavWaveView navWave = new MargyOilNavWaveView(activity);
        navWave.setSettings(initial);
        navWaveRef = new WeakReference<>(navWave);
        overlay.addView(
            navWave,
            new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(activity, 110f),
                Gravity.BOTTOM
            )
        );

        final TextView pill = new TextView(activity);
        pill.setText("OIL");
        pill.setTextSize(10f);
        pill.setTextColor(Color.WHITE);
        pill.setGravity(Gravity.CENTER);
        stylePill(activity, pill, initial.glowColor);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            pill.setElevation(dp(activity, 36f));
        }
        pill.setOnClickListener(v ->
            MargyOilSettingsDialog.show(activity, OilConfig.load(activity), updated -> {
                OilConfig.save(activity, updated);
                navWave.setSettings(updated);
                stylePill(activity, pill, updated.glowColor);
            })
        );

        FrameLayout.LayoutParams pillLp = new FrameLayout.LayoutParams(
            dp(activity, 42f), dp(activity, 42f), Gravity.END | Gravity.CENTER_VERTICAL
        );
        pillLp.setMarginEnd(dp(activity, 10f));
        overlay.addView(pill, pillLp);

        root.addView(
            overlay,
            new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        );
        overlay.bringToFront();
    }

    private static void stylePill(Activity activity, TextView pill, int glowColor) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.OVAL);
        gd.setColor(Color.argb(230, 8, 10, 14));
        gd.setStroke(dp(activity, 2f), glowColor);
        pill.setBackground(gd);
    }

    private static int dp(Activity activity, float v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, activity.getResources().getDisplayMetrics());
    }
}
