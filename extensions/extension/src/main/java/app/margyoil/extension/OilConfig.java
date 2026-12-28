package app.margyoil.extension;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

public class OilConfig {
    public static final int MODE_BLACK = 0;
    public static final int MODE_COLORED = 1;
    public static final int MODE_IRIDESCENT = 2;

    public static final int[] SWATCHES = new int[] {
        Color.parseColor("#FF050608"), // Pitch black obsidian
        Color.parseColor("#FF79B8FF"), // Margy blue
        Color.parseColor("#FF5CE1E6"), // Neon cyan
        Color.parseColor("#FFB8A1FF"), // Soft lavender
        Color.parseColor("#FF7CF2C4"), // Mint glow
        Color.parseColor("#FFFF8BA7"), // Coral pink
        Color.parseColor("#FFFFD166"), // Honey gold
        Color.parseColor("#FFFF6B6B"), // Crimson oil
    };

    public int mode = MODE_BLACK;
    public float viscosity = 0.5f; // 0.0 = water, 0.5 = usual ink, 1.0 = honey
    public int glowColor = Color.parseColor("#FF79B8FF");
    public boolean glowEnabled = true;
    public boolean motionBlurEnabled = true;
    public float motionBlurStrength = 0.66f;
    public boolean navWaveEnabled = true;

    public OilConfig copy() {
        OilConfig c = new OilConfig();
        c.mode = mode;
        c.viscosity = viscosity;
        c.glowColor = glowColor;
        c.glowEnabled = glowEnabled;
        c.motionBlurEnabled = motionBlurEnabled;
        c.motionBlurStrength = motionBlurStrength;
        c.navWaveEnabled = navWaveEnabled;
        return c;
    }

    public int effectiveOilBodyColor() {
        if (mode == MODE_BLACK) return Color.parseColor("#FF050608");
        if (mode == MODE_IRIDESCENT) return Color.parseColor("#FF07090F");
        float ratio = 0.22f;
        int r = clamp255((int) (Color.red(glowColor) * ratio));
        int g = clamp255((int) (Color.green(glowColor) * ratio));
        int b = clamp255((int) (Color.blue(glowColor) * ratio));
        return Color.rgb(r, g, b);
    }

    private static int clamp255(int v) {
        return Math.max(0, Math.min(255, v));
    }

    private static final String PREFS = "margy_oil_prefs";

    public static OilConfig load(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        OilConfig c = new OilConfig();
        c.mode = sp.getInt("mode", MODE_BLACK);
        c.viscosity = clamp01(sp.getFloat("viscosity", 0.5f));
        c.glowColor = sp.getInt("glow_color", Color.parseColor("#FF79B8FF"));
        c.glowEnabled = sp.getBoolean("glow_enabled", true);
        c.motionBlurEnabled = sp.getBoolean("motion_blur", true);
        c.motionBlurStrength = clamp01(sp.getFloat("blur_strength", 0.66f));
        c.navWaveEnabled = sp.getBoolean("nav_wave", true);
        return c;
    }

    public static void save(Context ctx, OilConfig c) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putInt("mode", c.mode)
            .putFloat("viscosity", clamp01(c.viscosity))
            .putInt("glow_color", c.glowColor)
            .putBoolean("glow_enabled", c.glowEnabled)
            .putBoolean("motion_blur", c.motionBlurEnabled)
            .putFloat("blur_strength", clamp01(c.motionBlurStrength))
            .putBoolean("nav_wave", c.navWaveEnabled)
            .apply();
    }

    public static void seedAccentIfUnset(Context ctx, String hex) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        if (sp.getBoolean("seeded", false)) return;
        try {
            int parsed = Color.parseColor(hex);
            sp.edit().putInt("glow_color", parsed).putBoolean("seeded", true).apply();
        } catch (Exception ignored) {
        }
    }

    private static float clamp01(float v) {
        return Math.max(0f, Math.min(1f, v));
    }
}
