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
    public int totalHints = 0;
    public int totalMoves = 0;
    public int language = 0; // 0=فارسی، 1=انگلیسی، 2=زبان دستگاه

    public ProgressStore(Context ctx) {
        this.ctx = ctx;
        prefs = ctx.getSharedPreferences(NAME, Context.MODE_PRIVATE);
        sound = prefs.getBoolean("sound", true);
        music = prefs.getBoolean("music", true);
        vibrate = prefs.getBoolean("vibrate", true);
        animations = prefs.getBoolean("animations", true);
        unlocked = clamp(prefs.getInt("unlocked", 1));
        totalHints = prefs.getInt("totalHints", 0);
        totalMoves = prefs.getInt("totalMoves", 0);
        language = prefs.getInt("language", 0);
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
        totalMoves += moves;
        putInt("totalMoves", totalMoves);
        if (levelNumber >= unlocked && levelNumber < Levels.count()) unlocked = levelNumber + 1;
        if (stars > stars(levelNumber)) putInt("stars_" + levelNumber, stars);
        int b = best(levelNumber);
        if (b == 0 || moves < b) putInt("best_" + levelNumber, moves);
        putInt("unlocked", unlocked);
        refreshAchievements();
    }

    public void setSound(boolean v) { sound = v; putBoolean("sound", v); }
    public void setMusic(boolean v) { music = v; putBoolean("music", v); }
    public void setVibrate(boolean v) { vibrate = v; putBoolean("vibrate", v); }
    public void setAnimations(boolean v) { animations = v; putBoolean("animations", v); }
    public void setLanguage(int v) { language = v; putInt("language", v); }
    public void addHint() { totalHints++; putInt("totalHints", totalHints); }
    public boolean chapterUnlocked(int chapter) {
        return unlocked > (chapter - 1) * 20;
    }
    public int chapterStars(int chapter) {
        int s = 0;
        for (int i = (chapter - 1) * 20 + 1; i <= Math.min(chapter * 20, Levels.count()); i++) s += stars(i);
        return s;
    }
    public int chapterCompleted(int chapter) {
        int n = 0;
        for (int i = (chapter - 1) * 20 + 1; i <= Math.min(chapter * 20, Levels.count()); i++)
            if (stars(i) > 0) n++;
        return n;
    }
    public boolean achievement(int id) { return prefs.getBoolean("ach_" + id, false); }
    public void unlockAchievement(int id) {
        if (!achievement(id)) putBoolean("ach_" + id, true);
    }
    public void refreshAchievements() {
        int done = completedCount();
        if (done >= 10) unlockAchievement(1);
        for (int ch = 1; ch <= 5; ch++) if (chapterCompleted(ch) == 20) unlockAchievement(10 + ch);
        if (totalHints == 0 && done >= 20) unlockAchievement(20);
        if (done >= 100) unlockAchievement(21);
    }
    public int completedCount() {
        int n = 0;
        for (int i = 1; i <= Levels.count(); i++) if (stars(i) > 0) n++;
        return n;
    }

    public void resetProgress() {
        unlocked = 1;
        totalHints = 0;
        totalMoves = 0;
        putInt("unlocked", 1);
        putInt("totalHints", 0);
        putInt("totalMoves", 0);
        for (int i = 1; i <= Levels.count(); i++) {
            putInt("stars_" + i, 0);
            putInt("best_" + i, 0);
        }
        for (int i = 1; i <= 25; i++) putBoolean("ach_" + i, false);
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
