package app.margyoil.extension;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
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
        activity.getWindow().getDecorView().post(() -> {
            ViewGroup content = activity.findViewById(android.R.id.content);
            if (content == null || content.findViewWithTag(OVERLAY_TAG) != null) return;

            final OilConfig initial = OilConfig.load(activity);
            FrameLayout overlay = new FrameLayout(activity);
            overlay.setTag(OVERLAY_TAG);
            overlay.setClickable(false);
            overlay.setFocusable(false);

            final MargyOilNavWaveView navWave = new MargyOilNavWaveView(activity);
            navWave.setSettings(initial);
            navWaveRef = new WeakReference<>(navWave);
            overlay.addView(
                navWave,
                new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    dp(activity, 96f),
                    Gravity.BOTTOM
                )
            );

            final TextView pill = new TextView(activity);
            pill.setText("●");
            pill.setTextSize(14f);
            pill.setTextColor(initial.glowColor);
            pill.setGravity(Gravity.CENTER);
            stylePill(activity, pill, initial.glowColor);
            pill.setOnClickListener(v ->
                MargyOilSettingsDialog.show(activity, OilConfig.load(activity), updated -> {
                    OilConfig.save(activity, updated);
                    navWave.setSettings(updated);
                    pill.setTextColor(updated.glowColor);
                    stylePill(activity, pill, updated.glowColor);
                })
            );

            FrameLayout.LayoutParams pillLp = new FrameLayout.LayoutParams(
                dp(activity, 34f), dp(activity, 34f), Gravity.END | Gravity.CENTER_VERTICAL
            );
            pillLp.setMarginEnd(dp(activity, 8f));
            overlay.addView(pill, pillLp);

            content.addView(
                overlay,
                new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            );
        });
    }

    private static void stylePill(Activity activity, TextView pill, int glowColor) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.OVAL);
        gd.setColor(Color.argb(210, 8, 10, 14));
        gd.setStroke(dp(activity, 1.5f), glowColor);
        pill.setBackground(gd);
    }

    private static int dp(Activity activity, float v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, activity.getResources().getDisplayMetrics());
    }
}
