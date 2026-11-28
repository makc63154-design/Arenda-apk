package com.arenda.game;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.Typeface;

public class MainActivity extends Activity {
    private HorrorSurface game;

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
        title.setText("АРЕНДА  •  00:17");
        title.setTextColor(Color.WHITE);
        title.setTextSize(16);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setShadowLayer(5, 1, 1, Color.BLACK);
        FrameLayout.LayoutParams tp = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        tp.topMargin = 18;
        root.addView(title, tp);

        TextView hint = new TextView(this);
        hint.setText("НАЙДИ ВЫХОД ДО 06:00");
        hint.setTextColor(Color.rgb(220, 220, 205));
        hint.setTextSize(11);
        hint.setShadowLayer(5, 1, 1, Color.BLACK);
        FrameLayout.LayoutParams hp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        hp.bottomMargin = 20;
        root.addView(hint, hp);

        TextView flash = new TextView(this);
        flash.setText("ФОНАРИК");
        flash.setTextColor(Color.WHITE);
        flash.setTextSize(13);
        flash.setTypeface(Typeface.DEFAULT_BOLD);
        flash.setGravity(Gravity.CENTER);
        flash.setBackgroundColor(0x88333333);
        FrameLayout.LayoutParams fp = new FrameLayout.LayoutParams(116, 54, Gravity.RIGHT | Gravity.TOP);
        fp.rightMargin = 22;
        fp.topMargin = 24;
        root.addView(flash, fp);
        flash.setOnClickListener(v -> game.toggleFlashlight());
        setContentView(root);
    }

    @Override protected void onPause() { super.onPause(); if (game != null) game.onPause(); }
    @Override protected void onResume() { super.onResume(); if (game != null) game.onResume(); }
}
