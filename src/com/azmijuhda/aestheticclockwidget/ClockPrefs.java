package com.azmijuhda.aestheticclockwidget;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

/** Stores user preferences for Aesthetic Clock Widget. */
public final class ClockPrefs {
    private static final String PREFS_NAME = "aesthetic_clock_prefs";

    private static final String KEY_STYLE = "clock_style";
    private static final String KEY_24_HOUR = "is_24_hour";
    private static final String KEY_SHOW_DATE = "show_date";
    private static final String KEY_COLOR_INDEX = "color_index";
    private static final String KEY_PRIMARY_ALPHA = "primary_alpha_pct";
    private static final String KEY_SECONDARY_ALPHA = "secondary_alpha_pct";
    private static final String KEY_SCALE_PCT = "font_scale_pct";
    private static final String KEY_TAP_ACTION = "tap_action";
    private static final String KEY_ALWAYS_SYNC = "always_sync";
    private static final String KEY_BACKDROP = "preview_backdrop";

    public static final int STYLE_STACKED_DUO = 0;
    public static final int STYLE_TALL_GLASS = 1;
    public static final int STYLE_RIBBON_3D = 2;
    public static final int STYLE_FADE_MIST = 3;

    public static final int COLOR_WHITE = 0;
    public static final int COLOR_ICE_BLUE = 1;
    public static final int COLOR_WARM_CREAM = 2;
    public static final int COLOR_SOFT_ROSE = 3;
    public static final int COLOR_CHARCOAL = 4;

    public static final int TAP_SETTINGS = 0;
    public static final int TAP_CLOCK_APP = 1;
    public static final int TAP_REFRESH_ONLY = 2;

    public static final int BACKDROP_AURA = 0;
    public static final int BACKDROP_SKY = 1;
    public static final int BACKDROP_DARK = 2;
    public static final int BACKDROP_MIST = 3;

    private ClockPrefs() {}

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static int getStyle(Context context) {
        return prefs(context).getInt(KEY_STYLE, STYLE_STACKED_DUO);
    }

    public static void setStyle(Context context, int style) {
        prefs(context).edit().putInt(KEY_STYLE, style).apply();
    }

    public static boolean is24Hour(Context context) {
        return prefs(context).getBoolean(KEY_24_HOUR, true);
    }

    public static void set24Hour(Context context, boolean value) {
        prefs(context).edit().putBoolean(KEY_24_HOUR, value).apply();
    }

    public static boolean isShowDate(Context context) {
        return prefs(context).getBoolean(KEY_SHOW_DATE, true);
    }

    public static void setShowDate(Context context, boolean value) {
        prefs(context).edit().putBoolean(KEY_SHOW_DATE, value).apply();
    }

    public static int getColorIndex(Context context) {
        return prefs(context).getInt(KEY_COLOR_INDEX, COLOR_WHITE);
    }

    public static void setColorIndex(Context context, int index) {
        prefs(context).edit().putInt(KEY_COLOR_INDEX, index).apply();
    }

    public static int getBaseRgb(int colorIndex) {
        switch (colorIndex) {
            case COLOR_ICE_BLUE:
                return Color.rgb(212, 236, 255);
            case COLOR_WARM_CREAM:
                return Color.rgb(255, 243, 222);
            case COLOR_SOFT_ROSE:
                return Color.rgb(255, 218, 232);
            case COLOR_CHARCOAL:
                return Color.rgb(34, 38, 46);
            case COLOR_WHITE:
            default:
                return Color.rgb(255, 255, 255);
        }
    }

    public static int getPrimaryAlphaPercent(Context context) {
        return prefs(context).getInt(KEY_PRIMARY_ALPHA, 95);
    }

    public static void setPrimaryAlphaPercent(Context context, int percent) {
        int clamped = Math.max(50, Math.min(100, percent));
        prefs(context).edit().putInt(KEY_PRIMARY_ALPHA, clamped).apply();
    }

    public static int getSecondaryAlphaPercent(Context context) {
        return prefs(context).getInt(KEY_SECONDARY_ALPHA, 50);
    }

    public static void setSecondaryAlphaPercent(Context context, int percent) {
        int clamped = Math.max(15, Math.min(85, percent));
        prefs(context).edit().putInt(KEY_SECONDARY_ALPHA, clamped).apply();
    }

    public static int getFontScalePercent(Context context) {
        return prefs(context).getInt(KEY_SCALE_PCT, 100);
    }

    public static void setFontScalePercent(Context context, int percent) {
        int clamped = Math.max(75, Math.min(115, percent));
        prefs(context).edit().putInt(KEY_SCALE_PCT, clamped).apply();
    }

    public static int getTapAction(Context context) {
        return prefs(context).getInt(KEY_TAP_ACTION, TAP_SETTINGS);
    }

    public static void setTapAction(Context context, int action) {
        prefs(context).edit().putInt(KEY_TAP_ACTION, action).apply();
    }

    public static boolean isAlwaysSync(Context context) {
        return prefs(context).getBoolean(KEY_ALWAYS_SYNC, false);
    }

    public static void setAlwaysSync(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_ALWAYS_SYNC, enabled).apply();
    }

    public static int getPreviewBackdrop(Context context) {
        return prefs(context).getInt(KEY_BACKDROP, BACKDROP_AURA);
    }

    public static void setPreviewBackdrop(Context context, int backdrop) {
        prefs(context).edit().putInt(KEY_BACKDROP, backdrop).apply();
    }
}
