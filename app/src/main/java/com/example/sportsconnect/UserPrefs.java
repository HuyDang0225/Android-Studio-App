package com.example.sportsconnect;

import android.content.Context;
import android.content.SharedPreferences;

public class UserPrefs {

    private static final String PREFS_NAME = "sportsconnect_user_prefs";
    private static final String KEY_NAME = "user_name";
    private static final String KEY_ADDRESS = "user_address";
    private static final String KEY_FAVORITE_SPORT = "favorite_sport";
    private static final String KEY_GAMES_JOINED = "games_joined";
    private static final String KEY_GAMES_HOSTED = "games_hosted";

    public static void saveUserProfile(Context context, String name, String address, String favoriteSport) {
        if (context == null) return;
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit()
                .putString(KEY_NAME, name)
                .putString(KEY_ADDRESS, address)
                .putString(KEY_FAVORITE_SPORT, favoriteSport)
                .apply();
    }

    public static String getName(Context context, String fallback) {
        if (context == null) return fallback;
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_NAME, fallback);
    }

    public static String getAddress(Context context, String fallback) {
        if (context == null) return fallback;
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_ADDRESS, fallback);
    }

    public static String getFavoriteSport(Context context, String fallback) {
        if (context == null) return fallback;
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_FAVORITE_SPORT, fallback);
    }

    public static int getGamesJoined(Context context) {
        if (context == null) return 0;
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getInt(KEY_GAMES_JOINED, 0);
    }

    public static int getGamesHosted(Context context) {
        if (context == null) return 0;
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getInt(KEY_GAMES_HOSTED, 0);
    }

    public static void setGameStats(Context context, int joined, int hosted) {
        if (context == null) return;
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt(KEY_GAMES_JOINED, Math.max(0, joined))
                .putInt(KEY_GAMES_HOSTED, Math.max(0, hosted))
                .apply();
    }

    public static int incrementGamesJoined(Context context) {
        int updated = getGamesJoined(context) + 1;
        if (context != null) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putInt(KEY_GAMES_JOINED, updated)
                    .apply();
        }
        return updated;
    }

    public static int incrementGamesHosted(Context context) {
        int updated = getGamesHosted(context) + 1;
        if (context != null) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putInt(KEY_GAMES_HOSTED, updated)
                    .apply();
        }
        return updated;
    }
}