package app.margyoil.extension;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

public class MargyOilSettingsDialog {

    public interface OnChangedListener {
        void onChanged(OilConfig updated);
    }

    public static void show(Context context, OilConfig current, OnChangedListener listener) {
        final OilConfig state = current.copy();
        final Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        Window win = dialog.getWindow();
        if (win != null) {
            win.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            win.setGravity(Gravity.BOTTOM);
        }

        final MargyOilSheetHeaderDrawable headerBg = new MargyOilSheetHeaderDrawable(
            Color.parseColor("#FF0B0E14"),
            state.glowColor,
            dp(context, 24f),
            state.glowEnabled
        );

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(headerBg);
        root.setPadding(dp(context, 20f), dp(context, 34f), dp(context, 20f), dp(context, 24f));

        TextView title = new TextView(context);
        title.setText("Margy Oil");
        title.setTextSize(22f);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView subtitle = new TextView(context);
        subtitle.setText("YouTube 21.35.448  ·  liquid UI physics");
        subtitle.setTextSize(12f);
        subtitle.setTextColor(Color.parseColor("#FF8FA3BF"));
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, dp(context, 2f), 0, dp(context, 16f));
        root.addView(subtitle);

        // Swatches row
        LinearLayout swatches = new LinearLayout(context);
        swatches.setOrientation(LinearLayout.HORIZONTAL);
        swatches.setGravity(Gravity.CENTER);
        swatches.setPadding(0, 0, 0, dp(context, 16f));
        for (final int color : OilConfig.SWATCHES) {
            View dot = new View(context);
            GradientDrawable gd = new GradientDrawable();
            gd.setShape(GradientDrawable.OVAL);
            gd.setColor(color);
            gd.setStroke(dp(context, 2f), Color.argb(120, 255, 255, 255));
            dot.setBackground(gd);
            dot.setOnClickListener(v -> {
                if (color == Color.parseColor("#FF050608")) {
                    state.mode = OilConfig.MODE_BLACK;
                    state.glowColor = Color.parseColor("#FF79B8FF");
                } else {
                    state.mode = OilConfig.MODE_COLORED;
                    state.glowColor = color;
                }
                headerBg.accentColor = state.glowColor;
                headerBg.invalidateSelf();
                listener.onChanged(state.copy());
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(context, 28f), dp(context, 28f));
            lp.setMargins(dp(context, 5f), 0, dp(context, 5f), 0);
            swatches.addView(dot, lp);
        }
        root.addView(swatches);

        // Iridescent toggle
        root.addView(makeSwitchRow(context, "Iridescent motor-oil sheen", state.mode == OilConfig.MODE_IRIDESCENT, checked -> {
            state.mode = checked ? OilConfig.MODE_IRIDESCENT : OilConfig.MODE_BLACK;
            listener.onChanged(state.copy());
        }));

        // Viscosity slider (water <-> honey)
        final TextView viscLabel = new TextView(context);
        viscLabel.setText(viscosityLabel(state.viscosity));
        viscLabel.setTextSize(13f);
        viscLabel.setTextColor(Color.WHITE);
        viscLabel.setPadding(0, dp(context, 10f), 0, dp(context, 4f));
        root.addView(viscLabel);

        SeekBar bar = new SeekBar(context);
        bar.setMax(100);
        bar.setProgress((int) (state.viscosity * 100f));
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar sb, int p, boolean fromUser) {
                state.viscosity = p / 100f;
                viscLabel.setText(viscosityLabel(state.viscosity));
                listener.onChanged(state.copy());
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });
        root.addView(bar);

        root.addView(makeSwitchRow(context, "Glowing wave crest", state.glowEnabled, checked -> {
            state.glowEnabled = checked;
            headerBg.glowEnabled = checked;
            headerBg.invalidateSelf();
            listener.onChanged(state.copy());
        }));
        root.addView(makeSwitchRow(context, "Bottom nav oil hump", state.navWaveEnabled, checked -> {
            state.navWaveEnabled = checked;
            listener.onChanged(state.copy());
        }));
        root.addView(makeSwitchRow(context, "Motion blur glow", state.motionBlurEnabled, checked -> {
            state.motionBlurEnabled = checked;
            listener.onChanged(state.copy());
        }));

        dialog.setContentView(root);
        if (win != null) {
            win.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
    }

    private static String viscosityLabel(float v) {
        String feel = v < 0.25f ? "watery" : (v < 0.6f ? "usual ink" : (v < 0.85f ? "thick oil" : "honey"));
        return "Viscosity: " + (int) (v * 100f) + "% (" + feel + ")";
    }

    private interface BoolListener {
        void onToggle(boolean checked);
    }

    private static LinearLayout makeSwitchRow(Context ctx, String label, boolean initial, BoolListener listener) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(ctx, 8f), 0, dp(ctx, 8f));
        TextView tv = new TextView(ctx);
        tv.setText(label);
        tv.setTextSize(14f);
        tv.setTextColor(Color.parseColor("#FFE4ECF7"));
        tv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Switch sw = new Switch(ctx);
        sw.setChecked(initial);
        sw.setOnCheckedChangeListener((btn, checked) -> listener.onToggle(checked));
        row.addView(tv);
        row.addView(sw);
        return row;
    }

    private static int dp(Context ctx, float v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, ctx.getResources().getDisplayMetrics());
    }
}
