package com.lightrift.game;

import android.app.Activity;
import android.os.Bundle;

import com.lightrift.game.ui.GameView;

/** نقطهٔ ورود بازی «شکاف نور». تمام رابط کاربری در GameView رسم میشود. */
public final class MainActivity extends Activity {
    private GameView view;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        view = new GameView(this);
        setContentView(view);
    }

    @Override protected void onPause() {
        if (view != null) view.pauseAudio();
        super.onPause();
    }

    @Override protected void onResume() {
        super.onResume();
        if (view != null) view.resumeAudio();
    }

    @Override public void onBackPressed() {
        if (view == null || !view.onBack()) super.onBackPressed();
    }
}
