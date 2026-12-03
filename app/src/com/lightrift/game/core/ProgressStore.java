package com.lightrift.game.core;

import android.content.Context;
import android.content.SharedPreferences;

/** ذخیرهٔ محلی پیشرفت و تنظیمات (کاملاً آفلاین). */
public final class ProgressStore {
    private static final String NAME = "lightrift_save_v1";
    private final SharedPreferences prefs;
    private final Context ctx;

    public boolean sound = true;
    public boolean music = true;
    public boolean vibrate = true;
    public boolean animations = true;
    public int unlocked = 1;

    public ProgressStore(Context ctx) {
        this.ctx = ctx;
        prefs = ctx.getSharedPreferences(NAME, Context.MODE_PRIVATE);
        sound = prefs.getBoolean("sound", true);
        music = prefs.getBoolean("music", true);
        vibrate = prefs.getBoolean("vibrate", true);
        animations = prefs.getBoolean("animations", true);
        unlocked = clamp(prefs.getInt("unlocked", 1));
    }

    private static int clamp(int v) {
        if (v < 1) return 1;
        if (v > Levels.count()) return Levels.count();
        return v;
    }

    public Object contextService(String name) { return ctx.getSystemService(name); }

    public int stars(int levelNumber) { return prefs.getInt("stars_" + levelNumber, 0); }
    public int best(int levelNumber) { return prefs.getInt("best_" + levelNumber, 0); }

    public void recordWin(int levelNumber, int moves, int stars) {
        if (levelNumber >= unlocked && levelNumber < Levels.count()) unlocked = levelNumber + 1;
        if (stars > stars(levelNumber)) putInt("stars_" + levelNumber, stars);
        int b = best(levelNumber);
        if (b == 0 || moves < b) putInt("best_" + levelNumber, moves);
        putInt("unlocked", unlocked);
    }

    public void setSound(boolean v) { sound = v; putBoolean("sound", v); }
    public void setMusic(boolean v) { music = v; putBoolean("music", v); }
    public void setVibrate(boolean v) { vibrate = v; putBoolean("vibrate", v); }
    public void setAnimations(boolean v) { animations = v; putBoolean("animations", v); }

    public void resetProgress() {
        unlocked = 1;
        putInt("unlocked", 1);
        for (int i = 1; i <= Levels.count(); i++) {
            putInt("stars_" + i, 0);
            putInt("best_" + i, 0);
        }
    }

    public int totalStars() {
        int s = 0;
        for (int i = 1; i <= Levels.count(); i++) s += stars(i);
        return s;
    }

    private void putInt(String k, int v) {
        SharedPreferences.Editor e = prefs.edit();
        e.putInt(k, v);
        e.apply();
    }
    private void putBoolean(String k, boolean v) {
        SharedPreferences.Editor e = prefs.edit();
        e.putBoolean(k, v);
        e.apply();
    }
}
