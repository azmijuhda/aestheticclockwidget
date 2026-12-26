package com.azmijuhda.aestheticclockwidget;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Calendar;

/** Professional, lightweight configuration UI with live multi-style preview. */
public class MainActivity extends Activity {
    private static final String[] STYLE_TITLES = {
        "Stacked Duo", "Tall Glass", "3D Ribbon", "Fade Mist"
    };
    private static final String[] STYLE_SUBTITLES = {
        "Layered digits", "Frosted outline", "Sculpted depth", "Vapor fade"
    };
    private static final String[] BACKDROP_LABELS = {"Aura", "Sky", "Dark", "Mist"};
    private static final String[] TAP_LABELS = {"Settings", "Clock App", "Refresh"};

    private int appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID;

    private FrameLayout previewCard;
    private ImageView previewImage;
    private final LinearLayout[] styleCards = new LinearLayout[4];
    private final TextView[] backdropPills = new TextView[4];
    private final View[] colorSwatches = new View[5];
    private final TextView[] tapPills = new TextView[3];

    private TextView primaryPctBadge;
    private TextView secondaryPctBadge;
    private TextView scalePctBadge;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Intent intent = getIntent();
        Bundle extras = intent != null ? intent.getExtras() : null;
        if (extras != null) {
            appWidgetId = extras.getInt(
                AppWidgetManager.EXTRA_APPWIDGET_ID,
                AppWidgetManager.INVALID_APPWIDGET_ID
            );
        }
        if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            setResult(RESULT_CANCELED);
        }

        getWindow().setStatusBarColor(Color.rgb(244, 246, 250));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.rgb(244, 246, 250));
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(22), dp(18), dp(30));
        scroll.addView(root);

        root.addView(buildHeader());
        root.addView(buildPreviewHero());
        root.addView(sectionTitle("Widget Style"));
        root.addView(buildStyleGrid());
        root.addView(sectionTitle("Appearance"));
        root.addView(buildAppearanceCard());
        root.addView(sectionTitle("Format & Details"));
        root.addView(buildFormatCard());
        root.addView(sectionTitle("Behavior & Sync"));
        root.addView(buildBehaviorCard());
        root.addView(buildBottomActions());

        setContentView(scroll);
        refreshAllStates();
    }

    private LinearLayout buildHeader() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        lp.bottomMargin = dp(14);
        row.setLayoutParams(lp);

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams colLp = new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        );
        textCol.setLayoutParams(colLp);

        TextView title = new TextView(this);
        title.setText("Aesthetic Clock");
        title.setTextSize(23f);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        title.setTextColor(Color.rgb(17, 24, 39));
        textCol.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Minimalist home screen widgets");
        sub.setTextSize(13f);
        sub.setTextColor(Color.rgb(107, 114, 128));
        textCol.addView(sub);
        row.addView(textCol);

        TextView badge = new TextView(this);
        badge.setText("v1.0");
        badge.setTextSize(11f);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setTextColor(Color.rgb(37, 99, 235));
        badge.setPadding(dp(10), dp(4), dp(10), dp(4));
        badge.setBackground(pillDrawable(Color.rgb(219, 234, 254), 12));
        row.addView(badge);

        return row;
    }

    private FrameLayout buildPreviewHero() {
        previewCard = new FrameLayout(this);
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(236)
        );
        cardLp.bottomMargin = dp(18);
        previewCard.setLayoutParams(cardLp);

        previewImage = new ImageView(this);
        previewImage.setScaleType(ImageView.ScaleType.FIT_CENTER);
        FrameLayout.LayoutParams imgLp = new FrameLayout.LayoutParams(
            dp(220), dp(196), Gravity.CENTER
        );
        imgLp.bottomMargin = dp(12);
        previewCard.addView(previewImage, imgLp);

        LinearLayout backdropBar = new LinearLayout(this);
        backdropBar.setOrientation(LinearLayout.HORIZONTAL);
        backdropBar.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams barLp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL
        );
        barLp.bottomMargin = dp(10);
        backdropBar.setLayoutParams(barLp);

        for (int i = 0; i < BACKDROP_LABELS.length; i++) {
            final int idx = i;
            TextView pill = new TextView(this);
            pill.setText(BACKDROP_LABELS[i]);
            pill.setTextSize(11f);
            pill.setTypeface(Typeface.DEFAULT_BOLD);
            pill.setPadding(dp(11), dp(4), dp(11), dp(4));
            LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            );
            pLp.setMargins(dp(3), 0, dp(3), 0);
            pill.setLayoutParams(pLp);
            pill.setOnClickListener(v -> {
                ClockPrefs.setPreviewBackdrop(this, idx);
                if (idx == ClockPrefs.BACKDROP_MIST
                        && ClockPrefs.getColorIndex(this) == ClockPrefs.COLOR_WHITE) {
                    ClockPrefs.setColorIndex(this, ClockPrefs.COLOR_CHARCOAL);
                } else if (idx != ClockPrefs.BACKDROP_MIST
                        && ClockPrefs.getColorIndex(this) == ClockPrefs.COLOR_CHARCOAL) {
                    ClockPrefs.setColorIndex(this, ClockPrefs.COLOR_WHITE);
                }
                refreshAllStates();
            });
            backdropPills[i] = pill;
            backdropBar.addView(pill);
        }
        previewCard.addView(backdropBar);
        return previewCard;
    }

    private LinearLayout buildStyleGrid() {
        LinearLayout grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.VERTICAL);

        Calendar sampleCal = Calendar.getInstance();
        sampleCal.set(Calendar.HOUR_OF_DAY, 16);
        sampleCal.set(Calendar.MINUTE, 55);

        for (int rowIdx = 0; rowIdx < 2; rowIdx++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            );
            rowLp.bottomMargin = dp(10);
            row.setLayoutParams(rowLp);

            for (int colIdx = 0; colIdx < 2; colIdx++) {
                final int style = rowIdx * 2 + colIdx;
                LinearLayout card = new LinearLayout(this);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setPadding(dp(10), dp(10), dp(10), dp(10));
                LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                );
                if (colIdx == 0) {
                    cLp.rightMargin = dp(5);
                } else {
                    cLp.leftMargin = dp(5);
                }
                card.setLayoutParams(cLp);

                FrameLayout thumbBox = new FrameLayout(this);
                LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(88)
                );
                tLp.bottomMargin = dp(8);
                thumbBox.setLayoutParams(tLp);
                if (style == ClockPrefs.STYLE_FADE_MIST) {
                    thumbBox.setBackground(gradientCardDrawable(
                        new int[] {Color.rgb(228, 232, 238), Color.rgb(198, 204, 214)}, 14
                    ));
                } else if (style == ClockPrefs.STYLE_RIBBON_3D) {
                    thumbBox.setBackground(gradientCardDrawable(
                        new int[] {Color.rgb(20, 22, 28), Color.rgb(42, 46, 56)}, 14
                    ));
                } else {
                    thumbBox.setBackground(gradientCardDrawable(
                        new int[] {Color.rgb(24, 146, 255), Color.rgb(226, 144, 178)}, 14
                    ));
                }

                ImageView thumb = new ImageView(this);
                thumb.setScaleType(ImageView.ScaleType.FIT_CENTER);
                int thumbW = style == ClockPrefs.STYLE_FADE_MIST ? 240 : 180;
                int thumbH = style == ClockPrefs.STYLE_FADE_MIST ? 120 : 160;
                Calendar thumbCal = (Calendar) sampleCal.clone();
                if (style == ClockPrefs.STYLE_TALL_GLASS) {
                    thumbCal.set(Calendar.HOUR_OF_DAY, 9);
                    thumbCal.set(Calendar.MINUTE, 41);
                } else if (style == ClockPrefs.STYLE_RIBBON_3D) {
                    thumbCal.set(Calendar.HOUR_OF_DAY, 9);
                    thumbCal.set(Calendar.MINUTE, 39);
                } else if (style == ClockPrefs.STYLE_FADE_MIST) {
                    thumbCal.set(Calendar.HOUR_OF_DAY, 18);
                    thumbCal.set(Calendar.MINUTE, 5);
                }
                thumb.setImageBitmap(renderThumbForCard(style, thumbW, thumbH, thumbCal));
                thumbBox.addView(thumb, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    Gravity.CENTER
                ));
                card.addView(thumbBox);

                TextView name = new TextView(this);
                name.setText(STYLE_TITLES[style]);
                name.setTextSize(14f);
                name.setTypeface(Typeface.DEFAULT_BOLD);
                name.setTextColor(Color.rgb(17, 24, 39));
                card.addView(name);

                TextView desc = new TextView(this);
                desc.setText(STYLE_SUBTITLES[style]);
                desc.setTextSize(11.5f);
                desc.setTextColor(Color.rgb(107, 114, 128));
                card.addView(desc);

                card.setOnClickListener(v -> {
                    ClockPrefs.setStyle(this, style);
                    refreshAllStates();
                });
                styleCards[style] = card;
                row.addView(card);
            }
            grid.addView(row);
        }
        return grid;
    }

    private android.graphics.Bitmap renderThumbForCard(
            int style, int w, int h, Calendar cal) {
        int savedColor = ClockPrefs.getColorIndex(this);
        int savedPrimary = ClockPrefs.getPrimaryAlphaPercent(this);
        int savedSecondary = ClockPrefs.getSecondaryAlphaPercent(this);

        if (style == ClockPrefs.STYLE_FADE_MIST) {
            ClockPrefs.setColorIndex(this, ClockPrefs.COLOR_CHARCOAL);
        } else {
            ClockPrefs.setColorIndex(this, ClockPrefs.COLOR_WHITE);
        }
        ClockPrefs.setPrimaryAlphaPercent(this, 95);
        ClockPrefs.setSecondaryAlphaPercent(this, 50);

        android.graphics.Bitmap bmp = ClockRenderer.renderPreview(this, style, w, h, cal);

        ClockPrefs.setColorIndex(this, savedColor);
        ClockPrefs.setPrimaryAlphaPercent(this, savedPrimary);
        ClockPrefs.setSecondaryAlphaPercent(this, savedSecondary);
        return bmp;
    }

    private LinearLayout buildAppearanceCard() {
        LinearLayout card = makeCard();

        TextView colorLbl = new TextView(this);
        colorLbl.setText("Tint Color");
        colorLbl.setTextSize(13.5f);
        colorLbl.setTypeface(Typeface.DEFAULT_BOLD);
        colorLbl.setTextColor(Color.rgb(31, 41, 55));
        colorLbl.setPadding(0, 0, 0, dp(10));
        card.addView(colorLbl);

        LinearLayout swatchRow = new LinearLayout(this);
        swatchRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        sLp.bottomMargin = dp(14);
        swatchRow.setLayoutParams(sLp);

        for (int i = 0; i < 5; i++) {
            final int idx = i;
            View swatch = new View(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(36), dp(36));
            lp.rightMargin = dp(12);
            swatch.setLayoutParams(lp);
            swatch.setOnClickListener(v -> {
                ClockPrefs.setColorIndex(this, idx);
                refreshAllStates();
            });
            colorSwatches[i] = swatch;
            swatchRow.addView(swatch);
        }
        card.addView(swatchRow);

        primaryPctBadge = addSliderRow(
            card,
            "Primary / Rim Opacity",
            ClockPrefs.getPrimaryAlphaPercent(this) - 50,
            50,
            50,
            pct -> {
                ClockPrefs.setPrimaryAlphaPercent(this, pct);
                refreshPreview();
            }
        );

        secondaryPctBadge = addSliderRow(
            card,
            "Fade / Depth Opacity",
            ClockPrefs.getSecondaryAlphaPercent(this) - 15,
            70,
            15,
            pct -> {
                ClockPrefs.setSecondaryAlphaPercent(this, pct);
                refreshPreview();
            }
        );

        scalePctBadge = addSliderRow(
            card,
            "Digit Scale",
            ClockPrefs.getFontScalePercent(this) - 75,
            40,
            75,
            pct -> {
                ClockPrefs.setFontScalePercent(this, pct);
                refreshPreview();
            }
        );

        return card;
    }

    private LinearLayout buildFormatCard() {
        LinearLayout card = makeCard();

        Switch sw24 = makeSwitch("24-Hour Clock", "Example: 16:55 instead of 4:55", ClockPrefs.is24Hour(this));
        sw24.setOnCheckedChangeListener((b, checked) -> {
            ClockPrefs.set24Hour(this, checked);
            refreshPreview();
        });
        card.addView(sw24);

        card.addView(divider());

        Switch swDate = makeSwitch("Show Date Subtitle", "Displays day & date below or above clock", ClockPrefs.isShowDate(this));
        swDate.setOnCheckedChangeListener((b, checked) -> {
            ClockPrefs.setShowDate(this, checked);
            refreshPreview();
        });
        card.addView(swDate);

        return card;
    }

    private LinearLayout buildBehaviorCard() {
        LinearLayout card = makeCard();

        TextView tapLbl = new TextView(this);
        tapLbl.setText("On Widget Tap");
        tapLbl.setTextSize(13.5f);
        tapLbl.setTypeface(Typeface.DEFAULT_BOLD);
        tapLbl.setTextColor(Color.rgb(31, 41, 55));
        tapLbl.setPadding(0, 0, 0, dp(8));
        card.addView(tapLbl);

        LinearLayout segRow = new LinearLayout(this);
        segRow.setOrientation(LinearLayout.HORIZONTAL);
        segRow.setPadding(dp(4), dp(4), dp(4), dp(4));
        segRow.setBackground(pillDrawable(Color.rgb(241, 245, 249), 12));
        LinearLayout.LayoutParams segLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        segLp.bottomMargin = dp(14);
        segRow.setLayoutParams(segLp);

        for (int i = 0; i < TAP_LABELS.length; i++) {
            final int idx = i;
            TextView pill = new TextView(this);
            pill.setText(TAP_LABELS[i]);
            pill.setTextSize(12.5f);
            pill.setGravity(Gravity.CENTER);
            pill.setTypeface(Typeface.DEFAULT_BOLD);
            pill.setPadding(dp(8), dp(8), dp(8), dp(8));
            pill.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            ));
            pill.setOnClickListener(v -> {
                ClockPrefs.setTapAction(this, idx);
                refreshTapPills();
            });
            tapPills[i] = pill;
            segRow.addView(pill);
        }
        card.addView(segRow);

        card.addView(divider());

        Switch syncSw = makeSwitch(
            "Real-Time Always Sync",
            "Silent low-priority notification prevents clock lag on sleep",
            ClockPrefs.isAlwaysSync(this)
        );
        syncSw.setOnCheckedChangeListener((b, checked) ->
            ClockPrefs.setAlwaysSync(this, checked)
        );
        card.addView(syncSw);

        return card;
    }

    private LinearLayout buildBottomActions() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        lp.topMargin = dp(16);
        box.setLayoutParams(lp);

        TextView applyBtn = new TextView(this);
        applyBtn.setText("Apply & Update Widget");
        applyBtn.setTextSize(15f);
        applyBtn.setTypeface(Typeface.DEFAULT_BOLD);
        applyBtn.setTextColor(Color.WHITE);
        applyBtn.setGravity(Gravity.CENTER);
        applyBtn.setPadding(dp(16), dp(14), dp(16), dp(14));
        applyBtn.setBackground(pillDrawable(Color.rgb(37, 99, 235), 14));
        applyBtn.setOnClickListener(v -> applyAndFinish());
        box.addView(applyBtn);

        AppWidgetManager awm = AppWidgetManager.getInstance(this);
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID && awm.isRequestPinAppWidgetSupported()) {
            TextView pinBtn = new TextView(this);
            pinBtn.setText("Add Widget to Home Screen");
            pinBtn.setTextSize(14f);
            pinBtn.setTypeface(Typeface.DEFAULT_BOLD);
            pinBtn.setTextColor(Color.rgb(37, 99, 235));
            pinBtn.setGravity(Gravity.CENTER);
            pinBtn.setPadding(dp(16), dp(12), dp(16), dp(12));
            pinBtn.setBackground(outlinedCardDrawable(Color.WHITE, Color.rgb(191, 219, 254), 14, 1));
            LinearLayout.LayoutParams pinLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            );
            pinLp.topMargin = dp(10);
            pinBtn.setLayoutParams(pinLp);
            pinBtn.setOnClickListener(v -> {
                ClockWidgetProvider.updateAllWidgets(this);
                ComponentName provider = new ComponentName(this, ClockWidgetProvider.class);
                awm.requestPinAppWidget(provider, null, null);
            });
            box.addView(pinBtn);
        }

        return box;
    }

    private interface IntConsumer {
        void accept(int value);
    }

    private TextView addSliderRow(
            LinearLayout parent,
            String label,
            int initialProgress,
            int max,
            int offset,
            IntConsumer onChanged) {
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(0, dp(6), 0, dp(2));

        TextView title = new TextView(this);
        title.setText(label);
        title.setTextSize(13f);
        title.setTextColor(Color.rgb(55, 65, 81));
        title.setLayoutParams(new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        ));
        header.addView(title);

        TextView badge = new TextView(this);
        badge.setText((initialProgress + offset) + "%");
        badge.setTextSize(11.5f);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setTextColor(Color.rgb(37, 99, 235));
        badge.setPadding(dp(8), dp(2), dp(8), dp(2));
        badge.setBackground(pillDrawable(Color.rgb(239, 246, 255), 10));
        header.addView(badge);
        parent.addView(header);

        SeekBar sb = new SeekBar(this);
        sb.setMax(max);
        sb.setProgress(initialProgress);
        sb.setPadding(dp(4), dp(4), dp(4), dp(8));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int val = progress + offset;
                badge.setText(val + "%");
                onChanged.accept(val);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        parent.addView(sb);
        return badge;
    }

    private Switch makeSwitch(String label, String hint, boolean checked) {
        Switch sw = new Switch(this);
        sw.setText(label + "\n" + hint);
        sw.setTextSize(14f);
        sw.setTextColor(Color.rgb(31, 41, 55));
        sw.setChecked(checked);
        sw.setPadding(0, dp(6), 0, dp(6));
        return sw;
    }

    private View divider() {
        View v = new View(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 1
        );
        lp.topMargin = dp(6);
        lp.bottomMargin = dp(6);
        v.setLayoutParams(lp);
        v.setBackgroundColor(Color.rgb(229, 231, 235));
        return v;
    }

    private LinearLayout makeCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        card.setBackground(outlinedCardDrawable(Color.WHITE, Color.rgb(226, 232, 240), 18, 1));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        lp.bottomMargin = dp(8);
        card.setLayoutParams(lp);
        return card;
    }

    private TextView sectionTitle(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(13f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(Color.rgb(75, 85, 99));
        tv.setPadding(dp(4), dp(10), 0, dp(8));
        return tv;
    }

    private void refreshAllStates() {
        refreshPreviewBackdrop();
        refreshStyleCards();
        refreshSwatches();
        refreshTapPills();
        refreshPreview();
    }

    private void refreshPreviewBackdrop() {
        int active = ClockPrefs.getPreviewBackdrop(this);
        int[] colors;
        switch (active) {
            case ClockPrefs.BACKDROP_SKY:
                colors = new int[] {Color.rgb(32, 128, 210), Color.rgb(106, 174, 224)};
                break;
            case ClockPrefs.BACKDROP_DARK:
                colors = new int[] {Color.rgb(14, 17, 23), Color.rgb(32, 37, 48)};
                break;
            case ClockPrefs.BACKDROP_MIST:
                colors = new int[] {Color.rgb(236, 239, 244), Color.rgb(206, 212, 222)};
                break;
            case ClockPrefs.BACKDROP_AURA:
            default:
                colors = new int[] {
                    Color.rgb(13, 155, 255),
                    Color.rgb(127, 152, 248),
                    Color.rgb(244, 146, 168)
                };
                break;
        }
        previewCard.setBackground(gradientCardDrawable(colors, 22));

        for (int i = 0; i < backdropPills.length; i++) {
            boolean selected = (i == active);
            backdropPills[i].setBackground(pillDrawable(
                selected ? Color.argb(235, 255, 255, 255) : Color.argb(95, 17, 24, 39), 12
            ));
            backdropPills[i].setTextColor(
                selected ? Color.rgb(17, 24, 39) : Color.WHITE
            );
        }
    }

    private void refreshStyleCards() {
        int active = ClockPrefs.getStyle(this);
        for (int i = 0; i < styleCards.length; i++) {
            boolean selected = (i == active);
            styleCards[i].setBackground(outlinedCardDrawable(
                selected ? Color.rgb(239, 246, 255) : Color.WHITE,
                selected ? Color.rgb(37, 99, 235) : Color.rgb(226, 232, 240),
                16,
                selected ? 2 : 1
            ));
        }
    }

    private void refreshSwatches() {
        int active = ClockPrefs.getColorIndex(this);
        for (int i = 0; i < colorSwatches.length; i++) {
            int rgb = ClockPrefs.getBaseRgb(i);
            boolean selected = (i == active);
            GradientDrawable gd = new GradientDrawable();
            gd.setShape(GradientDrawable.OVAL);
            gd.setColor(rgb);
            gd.setStroke(
                dp(selected ? 3 : 1),
                selected ? Color.rgb(37, 99, 235) : Color.rgb(203, 213, 225)
            );
            colorSwatches[i].setBackground(gd);
        }
    }

    private void refreshTapPills() {
        int active = ClockPrefs.getTapAction(this);
        for (int i = 0; i < tapPills.length; i++) {
            boolean selected = (i == active);
            tapPills[i].setBackground(
                selected ? pillDrawable(Color.WHITE, 9) : null
            );
            tapPills[i].setTextColor(
                selected ? Color.rgb(17, 24, 39) : Color.rgb(100, 116, 139)
            );
        }
    }

    private void refreshPreview() {
        int style = ClockPrefs.getStyle(this);
        int w = (style == ClockPrefs.STYLE_FADE_MIST) ? 380 : 340;
        int h = (style == ClockPrefs.STYLE_FADE_MIST) ? 200 : 340;
        previewImage.setImageBitmap(ClockRenderer.render(this, w, h, Calendar.getInstance()));
    }

    private void applyAndFinish() {
        ClockWidgetProvider.updateAllWidgets(this);
        ClockWidgetProvider.syncServiceState(this);
        if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            Intent result = new Intent();
            result.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId);
            setResult(RESULT_OK, result);
            finish();
        } else {
            Toast.makeText(this, "Widget updated!", Toast.LENGTH_SHORT).show();
        }
    }

    private GradientDrawable pillDrawable(int color, int radiusDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(color);
        gd.setCornerRadius(dp(radiusDp));
        return gd;
    }

    private GradientDrawable outlinedCardDrawable(int fill, int stroke, int radiusDp, int strokeDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(fill);
        gd.setCornerRadius(dp(radiusDp));
        gd.setStroke(dp(strokeDp), stroke);
        return gd;
    }

    private GradientDrawable gradientCardDrawable(int[] colors, int radiusDp) {
        GradientDrawable gd = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, colors);
        gd.setCornerRadius(dp(radiusDp));
        return gd;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
