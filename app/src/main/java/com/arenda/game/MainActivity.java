package com.arenda.game;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.Typeface;

public class MainActivity extends Activity {
    private HorrorSurface game;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private TextView eventLabel;
    private final Runnable refreshEvent = new Runnable() {
        @Override public void run() {
            if (game != null && eventLabel != null) {
                eventLabel.setText(game.getEventMessage());
                handler.postDelayed(this, 350);
            }
        }
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        game = new HorrorSurface(this);
        FrameLayout root = new FrameLayout(this);
        root.addView(game);

        TextView title = new TextView(this);
        title.setText("АРЕНДА");
        title.setTextColor(Color.WHITE);
        title.setTextSize(16);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setShadowLayer(5, 1, 1, Color.BLACK);
        FrameLayout.LayoutParams tp = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        tp.topMargin = 18;
        root.addView(title, tp);

        eventLabel = new TextView(this);
        eventLabel.setText("Осмотритесь. В квартире тихо...");
        eventLabel.setTextColor(Color.WHITE);
        eventLabel.setTextSize(14);
        eventLabel.setGravity(Gravity.CENTER);
        eventLabel.setShadowLayer(6, 1, 1, Color.BLACK);
        eventLabel.setBackgroundColor(0x88300000);
        FrameLayout.LayoutParams ep = new FrameLayout.LayoutParams(-1, -2, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        ep.topMargin = 54;
        ep.leftMargin = 18; ep.rightMargin = 18;
        root.addView(eventLabel, ep);

        TextView hint = new TextView(this);
        hint.setText("ЛЕВЫЙ СТИК — ХОДЬБА   •   ПРАВАЯ ЧАСТЬ — ОБЗОР");
        hint.setTextColor(Color.rgb(220, 220, 205));
        hint.setTextSize(10);
        hint.setShadowLayer(5, 1, 1, Color.BLACK);
        FrameLayout.LayoutParams hp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        hp.bottomMargin = 20;
        root.addView(hint, hp);

        TextView flash = new TextView(this);
        flash.setText("ФОНАРИК");
        flash.setTextColor(Color.WHITE);
        flash.setTextSize(12);
        flash.setTypeface(Typeface.DEFAULT_BOLD);
        flash.setGravity(Gravity.CENTER);
        flash.setBackgroundColor(0xAA333333);
        FrameLayout.LayoutParams fp = new FrameLayout.LayoutParams(108, 48, Gravity.RIGHT | Gravity.TOP);
        fp.rightMargin = 18; fp.topMargin = 105;
        root.addView(flash, fp);
        flash.setOnClickListener(v -> game.toggleFlashlight());

        TextView action = new TextView(this);
        action.setText("ДЕЙСТВИЕ");
        action.setTextColor(Color.WHITE);
        action.setTextSize(12);
        action.setTypeface(Typeface.DEFAULT_BOLD);
        action.setGravity(Gravity.CENTER);
        action.setBackgroundColor(0xCC654A35);
        FrameLayout.LayoutParams ap = new FrameLayout.LayoutParams(118, 54, Gravity.RIGHT | Gravity.BOTTOM);
        ap.rightMargin = 22; ap.bottomMargin = 82;
        root.addView(action, ap);
        action.setOnClickListener(v -> game.interact());

        setContentView(root);
        handler.post(refreshEvent);
    }

    @Override protected void onPause() { super.onPause(); handler.removeCallbacks(refreshEvent); if (game != null) game.onPause(); }
    @Override protected void onResume() { super.onResume(); if (game != null) { game.onResume(); handler.post(refreshEvent); } }
}