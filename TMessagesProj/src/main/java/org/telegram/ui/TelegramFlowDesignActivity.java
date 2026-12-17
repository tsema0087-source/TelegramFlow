package org.telegram.ui;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.LocaleController.getString;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BackDrawable;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;

/** TelegramFlow appearance controls layered onto Telegram's existing theme engine. */
public class TelegramFlowDesignActivity extends BaseFragment {
    private static final String PREFS = "telegramflow_design";
    private LinearLayout content;

    private SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonDrawable(new BackDrawable(false));
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle(getString(R.string.TelegramFlowAppearance));
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override public void onItemClick(int id) { if (id == -1) finishFragment(); }
        });

        ScrollView scroll = new ScrollView(context);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20), dp(20), dp(20), dp(32));
        scroll.addView(content, new ScrollView.LayoutParams(-1, -2));

        addHeading(context, getString(R.string.TelegramFlowAppearance));
        addDescription(context, getString(R.string.TelegramFlowAppearanceInfo));
        addCard(context, getString(R.string.TelegramFlowDynamicColor), getString(R.string.TelegramFlowDynamicColorInfo), prefs().getBoolean("dynamic", true) && Build.VERSION.SDK_INT >= 31, () -> {
            boolean enabled = !prefs().getBoolean("dynamic", true);
            prefs().edit().putBoolean("dynamic", enabled).apply();
            applyPalette();
            rebuild();
        });
        if (Build.VERSION.SDK_INT < 31) addDescription(context, getString(R.string.TelegramFlowDynamicColorUnavailable));
        addCard(context, getString(R.string.TelegramFlowThemeMode), modeLabel(), false, () -> chooseMode());
        addCard(context, getString(R.string.TelegramFlowAccent), getString(R.string.TelegramFlowAccentInfo), false, () -> chooseAccent());
        addCard(context, getString(R.string.TelegramFlowMoreThemeOptions), getString(R.string.TelegramFlowMoreThemeOptionsInfo), false, () -> presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_BASIC)));
        addDescription(context, getString(R.string.TelegramFlowThemeCoverage));
        fragmentView = scroll;
        return fragmentView;
    }

    private void rebuild() {
        if (content == null) return;
        content.removeAllViews();
        Context context = content.getContext();
        addHeading(context, getString(R.string.TelegramFlowAppearance));
        addDescription(context, getString(R.string.TelegramFlowAppearanceInfo));
        addCard(context, getString(R.string.TelegramFlowDynamicColor), getString(R.string.TelegramFlowDynamicColorInfo), prefs().getBoolean("dynamic", true) && Build.VERSION.SDK_INT >= 31, () -> {
            prefs().edit().putBoolean("dynamic", !prefs().getBoolean("dynamic", true)).apply(); applyPalette(); rebuild();
        });
        if (Build.VERSION.SDK_INT < 31) addDescription(context, getString(R.string.TelegramFlowDynamicColorUnavailable));
        addCard(context, getString(R.string.TelegramFlowThemeMode), modeLabel(), false, this::chooseMode);
        addCard(context, getString(R.string.TelegramFlowAccent), getString(R.string.TelegramFlowAccentInfo), false, this::chooseAccent);
        addCard(context, getString(R.string.TelegramFlowMoreThemeOptions), getString(R.string.TelegramFlowMoreThemeOptionsInfo), false, () -> presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_BASIC)));
        addDescription(context, getString(R.string.TelegramFlowThemeCoverage));
    }

    private String modeLabel() {
        int mode = prefs().getInt("mode", 0);
        return getString(mode == 1 ? R.string.TelegramFlowLight : mode == 2 ? R.string.TelegramFlowDark : R.string.TelegramFlowSystem);
    }

    private void chooseMode() {
        String[] options = { getString(R.string.TelegramFlowSystem), getString(R.string.TelegramFlowLight), getString(R.string.TelegramFlowDark) };
        new AlertDialog.Builder(getParentActivity()).setTitle(getString(R.string.TelegramFlowThemeMode)).setItems(options, (dialog, which) -> {
            prefs().edit().putInt("mode", which).apply();
            if (which == 0) {
                Theme.selectedAutoNightType = Theme.AUTO_NIGHT_TYPE_SYSTEM;
                Theme.saveAutoNightThemeConfig();
                Theme.checkAutoNightThemeConditions(true);
            } else {
                Theme.selectedAutoNightType = Theme.AUTO_NIGHT_TYPE_NONE;
                Theme.saveAutoNightThemeConfig();
                Theme.cancelAutoNightThemeCallbacks();
                Theme.ThemeInfo target = which == 2 ? Theme.getCurrentNightTheme() : Theme.getCurrentTheme();
                if (target != null) Theme.applyTheme(target, true, which == 2);
            }
            rebuild();
        }).show();
    }

    private void chooseAccent() {
        String[] options = {
                getString(R.string.TelegramFlowAccentSystem), getString(R.string.TelegramFlowAccentViolet),
                getString(R.string.TelegramFlowAccentGreen), getString(R.string.TelegramFlowAccentAmber),
                getString(R.string.TelegramFlowAccentBlue), getString(R.string.TelegramFlowAccentRose)
        };
        new AlertDialog.Builder(getParentActivity()).setTitle(getString(R.string.TelegramFlowAccent)).setItems(options, (dialog, which) -> {
            prefs().edit().putInt("accent", which).apply();
            applyPalette();
        }).show();
    }

    private void applyPalette() {
        Theme.refreshThemeColors();
    }

    private void addHeading(Context context, String label) {
        TextView heading = new TextView(context);
        heading.setText(label);
        heading.setTextSize(26);
        heading.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        heading.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        heading.setPadding(0, 0, 0, dp(8));
        content.addView(heading, new LinearLayout.LayoutParams(-1, -2));
    }

    private void addDescription(Context context, String label) {
        TextView description = new TextView(context);
        description.setText(label);
        description.setTextSize(14);
        description.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
        description.setPadding(dp(2), dp(4), dp(2), dp(16));
        content.addView(description, new LinearLayout.LayoutParams(-1, -2));
    }

    private void addCard(Context context, String title, String subtitle, boolean checked, Runnable action) {
        LinearLayout card = new LinearLayout(context);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(18), dp(16), dp(18), dp(16));
        GradientDrawable background = new GradientDrawable();
        background.setColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        background.setCornerRadius(dp(22));
        card.setBackground(background);
        card.setClipToOutline(true);
        TextView copy = new TextView(context);
        copy.setText(title + (subtitle == null || subtitle.isEmpty() ? "" : "\n" + subtitle));
        copy.setTextSize(16);
        copy.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        copy.setLineSpacing(dp(2), 1f);
        card.addView(copy, new LinearLayout.LayoutParams(0, -2, 1));
        if (title.equals(getString(R.string.TelegramFlowDynamicColor))) {
            android.widget.Switch toggle = new android.widget.Switch(context);
            toggle.setChecked(checked);
            toggle.setEnabled(Build.VERSION.SDK_INT >= 31);
            toggle.setContentDescription(title);
            toggle.setOnCheckedChangeListener((button, value) -> action.run());
            card.addView(toggle, new LinearLayout.LayoutParams(-2, -2));
        } else {
            TextView arrow = new TextView(context);
            arrow.setText("›");
            arrow.setTextSize(28);
            arrow.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
            card.addView(arrow, new LinearLayout.LayoutParams(-2, -2));
        }
        card.setClickable(true);
        card.setFocusable(true);
        card.setForeground(Theme.createSelectorDrawable(Theme.getColor(Theme.key_listSelector), Theme.RIPPLE_MASK_ALL));
        card.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = dp(12);
        content.addView(card, params);
    }
}
