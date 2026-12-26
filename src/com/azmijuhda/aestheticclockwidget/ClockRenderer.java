package com.azmijuhda.aestheticclockwidget;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.Typeface;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/** Renders all 4 aesthetic clock styles onto compact transparent Bitmaps for RemoteViews. */
public final class ClockRenderer {
    private static volatile Typeface roundedTypeface;
    private static final Typeface CONDENSED_TYPEFACE =
        Typeface.create("sans-serif-condensed", Typeface.NORMAL);
    private static final Typeface MEDIUM_TYPEFACE =
        Typeface.create("sans-serif-medium", Typeface.NORMAL);

    private ClockRenderer() {}

    private static Typeface getRoundedTypeface(Context context) {
        if (roundedTypeface == null) {
            synchronized (ClockRenderer.class) {
                if (roundedTypeface == null) {
                    roundedTypeface = Typeface.createFromAsset(
                        context.getAssets(), "fonts/clock_round.ttf"
                    );
                }
            }
        }
        return roundedTypeface;
    }

    public static Bitmap render(Context context, int widthPx, int heightPx, Calendar cal) {
        return renderForStyle(
            context,
            ClockPrefs.getStyle(context),
            widthPx,
            heightPx,
            cal,
            true
        );
    }

    public static Bitmap renderPreview(
            Context context, int style, int widthPx, int heightPx, Calendar cal) {
        return renderForStyle(context, style, widthPx, heightPx, cal, false);
    }

    private static Bitmap renderForStyle(
            Context context,
            int style,
            int widthPx,
            int heightPx,
            Calendar cal,
            boolean honorDateToggle) {
        int w = Math.max(160, Math.min(460, widthPx));
        int h = Math.max(120, Math.min(460, heightPx));

        boolean is24 = ClockPrefs.is24Hour(context);
        boolean showDate = honorDateToggle && ClockPrefs.isShowDate(context);
        int rgb = ClockPrefs.getBaseRgb(ClockPrefs.getColorIndex(context));
        int primaryAlpha = Math.round(255f * (ClockPrefs.getPrimaryAlphaPercent(context) / 100f));
        int secondaryAlpha = Math.round(255f * (ClockPrefs.getSecondaryAlphaPercent(context) / 100f));
        float userScale = honorDateToggle ? (ClockPrefs.getFontScalePercent(context) / 100f) : 0.96f;

        Bitmap bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        switch (style) {
            case ClockPrefs.STYLE_TALL_GLASS:
                drawTallGlass(
                    canvas, w, h, cal, is24, showDate, rgb, primaryAlpha, secondaryAlpha, userScale
                );
                break;
            case ClockPrefs.STYLE_RIBBON_3D:
                drawRibbon3D(
                    context, canvas, w, h, cal, is24, showDate, rgb, primaryAlpha, secondaryAlpha, userScale
                );
                break;
            case ClockPrefs.STYLE_FADE_MIST:
                drawFadeMist(
                    canvas, w, h, cal, is24, showDate, rgb, primaryAlpha, secondaryAlpha, userScale
                );
                break;
            case ClockPrefs.STYLE_STACKED_DUO:
            default:
                drawStackedDuo(
                    context, canvas, w, h, cal, is24, showDate, rgb, primaryAlpha, secondaryAlpha, userScale
                );
                break;
        }
        return bitmap;
    }

    private static String[] formatTimeParts(Calendar cal, boolean is24) {
        int hour = is24 ? cal.get(Calendar.HOUR_OF_DAY) : cal.get(Calendar.HOUR);
        if (!is24 && hour == 0) {
            hour = 12;
        }
        int min = cal.get(Calendar.MINUTE);
        return new String[] {
            String.format(Locale.US, "%02d", hour),
            String.format(Locale.US, "%02d", min)
        };
    }

    private static String formatDateLabel(Calendar cal) {
        SimpleDateFormat sdf = new SimpleDateFormat("EEE, d MMM", Locale.ENGLISH);
        return sdf.format(cal.getTime());
    }

    /** Style 0: Stacked 2-row chunky rounded digits with alternating Z-order & opacity. */
    private static void drawStackedDuo(
            Context context,
            Canvas canvas,
            int w,
            int h,
            Calendar cal,
            boolean is24,
            boolean showDate,
            int rgb,
            int primaryAlpha,
            int secondaryAlpha,
            float userScale) {
        String[] parts = formatTimeParts(cal, is24);
        String h1 = parts[0].substring(0, 1);
        String h2 = parts[0].substring(1, 2);
        String m1 = parts[1].substring(0, 1);
        String m2 = parts[1].substring(1, 2);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setTypeface(getRoundedTypeface(context));
        paint.setStyle(Paint.Style.FILL_AND_STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);

        float availH = showDate ? h * 0.80f : h * 0.88f;
        float refSize = 200f;
        paint.setTextSize(refSize);
        paint.setStrokeWidth(refSize * 0.048f);
        Rect bCap = new Rect();
        paint.getTextBounds("8", 0, 1, bCap);
        float refTotalW = (bCap.width() + refSize * 0.05f) * 2f - refSize * 0.04f;
        float refTotalH = (bCap.height() + refSize * 0.05f) * 1.86f;

        float scale = Math.min((w * 0.86f) / refTotalW, availH / refTotalH) * userScale;
        float textSize = refSize * scale;
        paint.setTextSize(textSize);
        paint.setStrokeWidth(textSize * 0.048f);

        Rect bH1 = new Rect(), bH2 = new Rect(), bM1 = new Rect(), bM2 = new Rect();
        paint.getTextBounds(h1, 0, 1, bH1);
        paint.getTextBounds(h2, 0, 1, bH2);
        paint.getTextBounds(m1, 0, 1, bM1);
        paint.getTextBounds(m2, 0, 1, bM2);
        paint.getTextBounds("8", 0, 1, bCap);

        float hKern = textSize * 0.042f;
        float row1W = bH1.width() + bH2.width() - hKern;
        float row2W = bM1.width() + bM2.width() - hKern;
        float capH = bCap.height();
        float rowStepY = capH * 0.86f;
        float dateReserve = showDate ? Math.max(16f, h * 0.11f) : 0f;
        float totalH = capH + rowStepY + dateReserve;

        float topY = (h - totalH) * 0.5f;
        float baseY1 = topY - bCap.top;
        float baseY2 = baseY1 + rowStepY;
        float row1Left = (w - row1W) * 0.5f;
        float row2Left = (w - row2W) * 0.5f;

        int r = Color.red(rgb), g = Color.green(rgb), b = Color.blue(rgb);

        paint.clearShadowLayer();
        paint.setColor(Color.argb(secondaryAlpha, r, g, b));
        canvas.drawText(h1, row1Left - bH1.left, baseY1, paint);
        canvas.drawText(m2, row2Left + bM1.width() - hKern - bM2.left, baseY2, paint);

        paint.setShadowLayer(textSize * 0.025f, 0f, textSize * 0.015f, Color.argb(26, 0, 0, 0));
        paint.setColor(Color.argb(primaryAlpha, r, g, b));
        canvas.drawText(h2, row1Left + bH1.width() - hKern - bH2.left, baseY1, paint);
        canvas.drawText(m1, row2Left - bM1.left, baseY2, paint);

        if (showDate) {
            drawDateLine(canvas, cal, w * 0.5f, baseY2 + dateReserve * 0.85f, Math.max(12f, h * 0.068f), rgb, primaryAlpha);
        }
    }

    /** Style 1: Tall stretched translucent glass numerals with luminous outline (like 9:41). */
    private static void drawTallGlass(
            Canvas canvas,
            int w,
            int h,
            Calendar cal,
            boolean is24,
            boolean showDate,
            int rgb,
            int primaryAlpha,
            int secondaryAlpha,
            float userScale) {
        int hour = is24 ? cal.get(Calendar.HOUR_OF_DAY) : cal.get(Calendar.HOUR);
        if (!is24 && hour == 0) {
            hour = 12;
        }
        int min = cal.get(Calendar.MINUTE);
        String timeStr = is24
            ? String.format(Locale.US, "%02d:%02d", hour, min)
            : String.format(Locale.US, "%d:%02d", hour, min);

        float dateTop = showDate ? Math.max(14f, h * 0.11f) : 0f;
        float clockAreaH = (h - dateTop) * 0.86f;
        float clockCenterY = dateTop + (h - dateTop) * 0.52f;

        if (showDate) {
            drawDateLine(
                canvas,
                cal,
                w * 0.5f,
                Math.max(18f, (h - clockAreaH) * 0.55f),
                Math.max(12f, h * 0.066f),
                rgb,
                primaryAlpha
            );
        }

        // Tall stretch transform centered at (w/2, clockCenterY).
        float stretchX = 0.62f;
        float stretchY = 1.48f;

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setTypeface(CONDENSED_TYPEFACE);
        paint.setLetterSpacing(-0.03f);

        float refSize = 180f;
        paint.setTextSize(refSize);
        Rect refBounds = new Rect();
        paint.getTextBounds("00:00", 0, 5, refBounds);
        float refW = refBounds.width() * stretchX;
        float refH = refBounds.height() * stretchY;

        float scale = Math.min((w * 0.86f) / refW, (clockAreaH * 0.90f) / refH) * userScale;
        float textSize = refSize * scale;
        paint.setTextSize(textSize);

        Rect bounds = new Rect();
        paint.getTextBounds(timeStr, 0, timeStr.length(), bounds);
        float drawX = -bounds.centerX();
        float drawY = -bounds.centerY();

        int r = Color.red(rgb), g = Color.green(rgb), b = Color.blue(rgb);
        int topFillAlpha = Math.min(200, Math.round(secondaryAlpha * 0.92f));
        int botFillAlpha = Math.max(20, Math.round(secondaryAlpha * 0.34f));

        canvas.save();
        canvas.translate(w * 0.5f, clockCenterY);
        canvas.scale(stretchX, stretchY);

        // Frosted glass fill gradient.
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(new LinearGradient(
            0f, bounds.top - bounds.centerY(),
            0f, bounds.bottom - bounds.centerY(),
            Color.argb(topFillAlpha, r, g, b),
            Color.argb(botFillAlpha, r, g, b),
            Shader.TileMode.CLAMP
        ));
        paint.setShadowLayer(textSize * 0.03f, 0f, textSize * 0.015f, Color.argb(24, 0, 0, 0));
        canvas.drawText(timeStr, drawX, drawY, paint);

        // Crisp luminous glass rim outline.
        paint.setShader(null);
        paint.clearShadowLayer();
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(Math.max(1.8f, textSize * 0.022f));
        paint.setColor(Color.argb(primaryAlpha, r, g, b));
        canvas.drawText(timeStr, drawX, drawY, paint);

        canvas.restore();
    }

    /** Style 2: 3D sculpted gradient rounded digits stacked in 2 clean rows (like 09 / 39). */
    private static void drawRibbon3D(
            Context context,
            Canvas canvas,
            int w,
            int h,
            Calendar cal,
            boolean is24,
            boolean showDate,
            int rgb,
            int primaryAlpha,
            int secondaryAlpha,
            float userScale) {
        String[] parts = formatTimeParts(cal, is24);
        String[] digits = {
            parts[0].substring(0, 1),
            parts[0].substring(1, 2),
            parts[1].substring(0, 1),
            parts[1].substring(1, 2)
        };

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setTypeface(getRoundedTypeface(context));
        paint.setStyle(Paint.Style.FILL_AND_STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);

        float dateReserve = showDate ? Math.max(18f, h * 0.13f) : 0f;
        float availH = (h - dateReserve) * 0.88f;

        float refSize = 200f;
        paint.setTextSize(refSize);
        paint.setStrokeWidth(refSize * 0.056f);
        Rect bCap = new Rect();
        paint.getTextBounds("8", 0, 1, bCap);
        float refGapX = refSize * 0.05f;
        float refTotalW = (bCap.width() + refSize * 0.06f) * 2f + refGapX;
        float refTotalH = (bCap.height() + refSize * 0.06f) * 2.08f;

        float scale = Math.min((w * 0.84f) / refTotalW, availH / refTotalH) * userScale;
        float textSize = refSize * scale;
        paint.setTextSize(textSize);
        paint.setStrokeWidth(textSize * 0.056f);

        Rect[] boxes = new Rect[4];
        for (int i = 0; i < 4; i++) {
            boxes[i] = new Rect();
            paint.getTextBounds(digits[i], 0, 1, boxes[i]);
        }
        paint.getTextBounds("8", 0, 1, bCap);

        float gapX = textSize * 0.05f;
        float row1W = boxes[0].width() + boxes[1].width() + gapX;
        float row2W = boxes[2].width() + boxes[3].width() + gapX;
        float capH = bCap.height();
        float rowStepY = capH * 1.12f;
        float totalH = capH + rowStepY + dateReserve;

        float topY = (h - totalH) * 0.5f;
        float baseY1 = topY - bCap.top;
        float baseY2 = baseY1 + rowStepY;

        float[] drawX = {
            (w - row1W) * 0.5f - boxes[0].left,
            (w - row1W) * 0.5f + boxes[0].width() + gapX - boxes[1].left,
            (w - row2W) * 0.5f - boxes[2].left,
            (w - row2W) * 0.5f + boxes[2].width() + gapX - boxes[3].left
        };
        float[] drawY = {baseY1, baseY1, baseY2, baseY2};

        int r = Color.red(rgb), g = Color.green(rgb), b = Color.blue(rgb);
        int shadeR = Math.round(r * 0.30f);
        int shadeG = Math.round(g * 0.32f);
        int shadeB = Math.round(b * 0.36f);
        int shadeAlpha = Math.max(90, Math.min(210, Math.round(secondaryAlpha * 1.35f)));

        int darkColor = Color.argb(shadeAlpha, shadeR, shadeG, shadeB);
        int midColor = Color.argb(
            Math.round((shadeAlpha + primaryAlpha) * 0.5f),
            Math.round((shadeR + r) * 0.5f),
            Math.round((shadeG + g) * 0.5f),
            Math.round((shadeB + b) * 0.5f)
        );
        int lightColor = Color.argb(primaryAlpha, r, g, b);

        paint.setShadowLayer(textSize * 0.04f, 0f, textSize * 0.025f, Color.argb(40, 0, 0, 0));
        for (int i = 0; i < 4; i++) {
            float x0 = drawX[i] + boxes[i].left;
            float y0 = drawY[i] + boxes[i].top;
            float x1 = drawX[i] + boxes[i].right;
            float y1 = drawY[i] + boxes[i].bottom;
            paint.setShader(new LinearGradient(
                x0, y0,
                x1 * 0.35f + x0 * 0.65f, y1,
                new int[] {darkColor, midColor, lightColor},
                new float[] {0.0f, 0.48f, 1.0f},
                Shader.TileMode.CLAMP
            ));
            canvas.drawText(digits[i], drawX[i], drawY[i], paint);
        }

        if (showDate) {
            drawDateLine(
                canvas,
                cal,
                w * 0.5f,
                baseY2 + dateReserve * 0.85f,
                Math.max(12f, h * 0.068f),
                rgb,
                primaryAlpha
            );
        }
    }

    /** Style 3: Sleek horizontal time fading softly downward and rightward into mist (like 18:05). */
    private static void drawFadeMist(
            Canvas canvas,
            int w,
            int h,
            Calendar cal,
            boolean is24,
            boolean showDate,
            int rgb,
            int primaryAlpha,
            int secondaryAlpha,
            float userScale) {
        String[] parts = formatTimeParts(cal, is24);
        String full = parts[0] + ":" + parts[1];

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setTypeface(MEDIUM_TYPEFACE);
        paint.setStyle(Paint.Style.FILL);

        float dateReserve = showDate ? Math.max(16f, h * 0.16f) : 0f;
        float availH = (h - dateReserve) * 0.78f;

        float refSize = 140f;
        paint.setTextSize(refSize);
        Rect refBounds = new Rect();
        paint.getTextBounds("88:88", 0, 5, refBounds);

        float scale = Math.min((w * 0.88f) / refBounds.width(), availH / refBounds.height()) * userScale;
        float textSize = refSize * scale;
        paint.setTextSize(textSize);

        float totalW = paint.measureText(full);
        Rect capBounds = new Rect();
        paint.getTextBounds("8", 0, 1, capBounds);
        float totalBlockH = capBounds.height() + dateReserve;
        float topY = (h - totalBlockH) * 0.5f;
        float baseY = topY - capBounds.top;

        float curX = (w - totalW) * 0.5f;
        int r = Color.red(rgb), g = Color.green(rgb), b = Color.blue(rgb);

        float topYGrad = baseY + capBounds.top;
        float botYGrad = baseY + capBounds.bottom + capBounds.height() * 0.08f;

        float[] charFactors = {1.0f, 0.82f, 0.62f, 0.50f, 0.35f};
        float mistFloor = Math.max(0.20f, secondaryAlpha / 255f);

        for (int i = 0; i < full.length(); i++) {
            String ch = full.substring(i, i + 1);
            float factor = mistFloor + (1f - mistFloor) * charFactors[Math.min(i, charFactors.length - 1)];
            int topAlpha = Math.round(primaryAlpha * factor);
            int midAlpha = Math.round(topAlpha * 0.65f);
            int botAlpha = Math.max(10, Math.round(topAlpha * 0.08f));

            paint.setShader(new LinearGradient(
                0f, topYGrad,
                0f, botYGrad,
                new int[] {
                    Color.argb(topAlpha, r, g, b),
                    Color.argb(midAlpha, r, g, b),
                    Color.argb(botAlpha, r, g, b)
                },
                new float[] {0.0f, 0.52f, 1.0f},
                Shader.TileMode.CLAMP
            ));
            canvas.drawText(ch, curX, baseY, paint);
            curX += paint.measureText(ch);
        }

        if (showDate) {
            drawDateLine(
                canvas,
                cal,
                w * 0.5f,
                baseY + dateReserve * 0.85f,
                Math.max(11f, h * 0.09f),
                rgb,
                Math.round(primaryAlpha * 0.78f)
            );
        }
    }

    private static void drawDateLine(
            Canvas canvas, Calendar cal, float centerX, float baseY, float textSize, int rgb, int alpha) {
        Paint datePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        datePaint.setTypeface(MEDIUM_TYPEFACE);
        datePaint.setTextSize(textSize);
        datePaint.setTextAlign(Paint.Align.CENTER);
        datePaint.setColor(Color.argb(alpha, Color.red(rgb), Color.green(rgb), Color.blue(rgb)));
        datePaint.setShadowLayer(textSize * 0.12f, 0f, textSize * 0.06f, Color.argb(36, 0, 0, 0));
        canvas.drawText(formatDateLabel(cal), centerX, baseY, datePaint);
    }
}
