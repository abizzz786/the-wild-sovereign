package com.abishek.thewildsovereign;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Lightweight Android launcher for The Wild Sovereign (Unity Spark Beta / Unity Play).
 * Launches the game in Chrome Custom Tabs by default because Unity Play's WebGPU runtime
 * performs most reliably in Chrome/Chromium on Android, with an in-app WebView fallback.
 */
public class MainActivity extends Activity {

    private static final String EXTRA_SESSION = "android.support.customtabs.extra.SESSION";
    private static final String EXTRA_TOOLBAR_COLOR = "android.support.customtabs.extra.TOOLBAR_COLOR";
    private static final String EXTRA_ENABLE_URLBAR_HIDING = "android.support.customtabs.extra.ENABLE_URLBAR_HIDING";
    private static final String EXTRA_TITLE_VISIBILITY = "android.support.customtabs.extra.TITLE_VISIBILITY";

    private static final int FOREST_BLACK = Color.parseColor("#030907");
    private static final int FOREST_CARD = Color.parseColor("#0D1F17");
    private static final int FOREST_BORDER = Color.parseColor("#234232");
    private static final int GOLD = Color.parseColor("#D4AF66");
    private static final int GOLD_TEXT = Color.parseColor("#0A130E");
    private static final int IVORY = Color.parseColor("#F4EFE4");
    private static final int MUTED = Color.parseColor("#9FB0A5");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        final String gameUrl = getString(R.string.game_url);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(FOREST_BLACK);
        scroll.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(20), dp(28), dp(20), dp(28));
        scroll.addView(root, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        // Hero cover banner
        ImageView hero = new ImageView(this);
        hero.setImageResource(R.drawable.hero_banner);
        hero.setScaleType(ImageView.ScaleType.CENTER_CROP);
        hero.setAdjustViewBounds(true);
        GradientDrawable heroClip = new GradientDrawable();
        heroClip.setColor(FOREST_CARD);
        heroClip.setCornerRadius(dp(14));
        heroClip.setStroke(dp(1), Color.parseColor("#44D4AF66"));
        hero.setBackground(heroClip);
        hero.setClipToOutline(true);
        LinearLayout.LayoutParams heroLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(196));
        heroLp.bottomMargin = dp(22);
        root.addView(hero, heroLp);

        // Eyebrow badge
        TextView badge = new TextView(this);
        badge.setText("UNITY SPARK BETA  •  18+  •  WEBGPU");
        badge.setTextColor(GOLD);
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        badge.setLetterSpacing(0.16f);
        badge.setGravity(Gravity.CENTER);
        badge.setPadding(dp(14), dp(6), dp(14), dp(6));
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setColor(Color.parseColor("#182B22"));
        badgeBg.setCornerRadius(dp(20));
        badgeBg.setStroke(dp(1), Color.parseColor("#55D4AF66"));
        badge.setBackground(badgeBg);
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        badgeLp.bottomMargin = dp(14);
        root.addView(badge, badgeLp);

        // Title
        TextView title = new TextView(this);
        title.setText("THE WILD SOVEREIGN");
        title.setTextColor(IVORY);
        title.setTypeface(Typeface.SERIF, Typeface.BOLD);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 25);
        title.setLetterSpacing(0.08f);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        // Tamil subtitle
        TextView tamil = new TextView(this);
        tamil.setText(getString(R.string.game_tamil_title));
        tamil.setTextColor(GOLD);
        tamil.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        tamil.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams tamilLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tamilLp.topMargin = dp(6);
        tamilLp.bottomMargin = dp(14);
        root.addView(tamil, tamilLp);

        // Divider rule
        View rule = new View(this);
        rule.setBackgroundColor(Color.parseColor("#88D4AF66"));
        LinearLayout.LayoutParams ruleLp = new LinearLayout.LayoutParams(dp(110), dp(1));
        ruleLp.bottomMargin = dp(16);
        root.addView(rule, ruleLp);

        // Genre & Setting
        TextView meta = new TextView(this);
        meta.setText(getString(R.string.game_genre) + "\n" + getString(R.string.game_setting));
        meta.setTextColor(MUTED);
        meta.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        meta.setLineSpacing(dp(4), 1.0f);
        meta.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams metaLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        metaLp.bottomMargin = dp(24);
        root.addView(meta, metaLp);

        // Primary CTA button - Chrome Custom Tabs (best WebGPU compatibility)
        Button playBtn = makeButton(getString(R.string.play_primary), GOLD, GOLD_TEXT, true);
        playBtn.setOnClickListener(v -> launchCustomTab(gameUrl));
        LinearLayout.LayoutParams playLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(54));
        playLp.bottomMargin = dp(12);
        root.addView(playBtn, playLp);

        // Secondary button - In-App WebView Player
        Button inAppBtn = makeOutlinedButton(getString(R.string.play_in_app));
        inAppBtn.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, WebViewActivity.class);
            intent.putExtra(WebViewActivity.EXTRA_URL, gameUrl);
            startActivity(intent);
        });
        LinearLayout.LayoutParams inAppLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        inAppLp.bottomMargin = dp(10);
        root.addView(inAppBtn, inAppLp);

        // Tertiary button - External Browser
        Button browserBtn = makeOutlinedButton(getString(R.string.play_browser));
        browserBtn.setOnClickListener(v -> openExternalBrowser(gameUrl));
        LinearLayout.LayoutParams browserLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        browserLp.bottomMargin = dp(24);
        root.addView(browserBtn, browserLp);

        // Info card
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(FOREST_CARD);
        cardBg.setCornerRadius(dp(12));
        cardBg.setStroke(dp(1), FOREST_BORDER);
        card.setBackground(cardBg);

        TextView cardTitle = new TextView(this);
        cardTitle.setText("COMPATIBILITY NOTE");
        cardTitle.setTextColor(GOLD);
        cardTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        cardTitle.setLetterSpacing(0.14f);
        cardTitle.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(cardTitle);

        TextView cardBody = new TextView(this);
        cardBody.setText(getString(R.string.webgpu_note));
        cardBody.setTextColor(MUTED);
        cardBody.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        cardBody.setLineSpacing(dp(3), 1.0f);
        LinearLayout.LayoutParams cbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cbLp.topMargin = dp(6);
        card.addView(cardBody, cbLp);

        root.addView(card, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Footer credit
        TextView footer = new TextView(this);
        footer.setText("Directed by Abishek (abishekmani215)  •  Launcher v1.0.0");
        footer.setTextColor(Color.parseColor("#6B7D72"));
        footer.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams fLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        fLp.topMargin = dp(22);
        root.addView(footer, fLp);

        setContentView(scroll);
    }

    private void launchCustomTab(String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        Bundle extras = new Bundle();
        extras.putBinder(EXTRA_SESSION, null);
        extras.putInt(EXTRA_TOOLBAR_COLOR, Color.parseColor("#07130E"));
        extras.putBoolean(EXTRA_ENABLE_URLBAR_HIDING, true);
        extras.putInt(EXTRA_TITLE_VISIBILITY, 1);
        intent.putExtras(extras);

        String chromePkg = findChromePackage();
        if (chromePkg != null) {
            intent.setPackage(chromePkg);
        }

        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            openExternalBrowser(url);
        }
    }

    private void openExternalBrowser(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "No compatible browser found on this device.", Toast.LENGTH_LONG).show();
        }
    }

    private String findChromePackage() {
        String[] candidates = {"com.android.chrome", "com.chrome.beta", "com.chrome.dev"};
        PackageManager pm = getPackageManager();
        for (String pkg : candidates) {
            try {
                pm.getPackageInfo(pkg, 0);
                return pkg;
            } catch (PackageManager.NameNotFoundException ignored) {
            }
        }
        return null;
    }

    private Button makeButton(String text, int bgColor, int textColor, boolean bold) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(textColor);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        b.setLetterSpacing(0.10f);
        b.setAllCaps(true);
        if (bold) {
            b.setTypeface(Typeface.DEFAULT_BOLD);
        }
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(dp(10));
        b.setBackground(bg);
        return b;
    }

    private Button makeOutlinedButton(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(IVORY);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        b.setLetterSpacing(0.08f);
        b.setAllCaps(true);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(FOREST_CARD);
        bg.setCornerRadius(dp(10));
        bg.setStroke(dp(1), FOREST_BORDER);
        b.setBackground(bg);
        return b;
    }

    private int dp(int value) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics());
    }
}
