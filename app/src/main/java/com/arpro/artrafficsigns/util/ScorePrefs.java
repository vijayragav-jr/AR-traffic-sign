package com.arpro.artrafficsigns.util;

import android.content.Context;
import android.content.SharedPreferences;

public class ScorePrefs {
    private static final String PREFS = "rto_learner_prefs";
    private static final String KEY_BEST_SCORE = "best_quiz_score";
    private static final String KEY_BEST_STREAK = "best_quiz_streak";
    private static final String KEY_TOTAL_PLACED = "total_ar_placed";
    private static final String KEY_SIMULATOR_XP = "simulator_xp";

    private final SharedPreferences prefs;

    public ScorePrefs(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public int getBestScore() {
        return prefs.getInt(KEY_BEST_SCORE, 0);
    }

    public int getBestStreak() {
        return prefs.getInt(KEY_BEST_STREAK, 0);
    }

    public int getTotalPlaced() {
        return prefs.getInt(KEY_TOTAL_PLACED, 0);
    }

    public void saveQuizResult(int score, int maxStreak) {
        int bestS = Math.max(getBestScore(), score);
        int bestSt = Math.max(getBestStreak(), maxStreak);
        prefs.edit()
                .putInt(KEY_BEST_SCORE, bestS)
                .putInt(KEY_BEST_STREAK, bestSt)
                .apply();
    }

    public void incrementPlacedCount() {
        prefs.edit().putInt(KEY_TOTAL_PLACED, getTotalPlaced() + 1).apply();
    }

    public int getSimulatorXp() {
        return prefs.getInt(KEY_SIMULATOR_XP, 0);
    }

    public void addSimulatorXp(int delta) {
        prefs.edit().putInt(KEY_SIMULATOR_XP, getSimulatorXp() + delta).apply();
    }
}
