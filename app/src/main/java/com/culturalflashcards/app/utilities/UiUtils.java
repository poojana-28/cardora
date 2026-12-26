package com.culturalflashcards.app.utilities;

import android.content.Context;
import android.graphics.Color;
import android.view.View;
import android.widget.Toast;

import com.google.android.material.snackbar.Snackbar;

/**
 * Small reusable UI formatting and feedback helpers.
 */
public final class UiUtils {

    private UiUtils() {
        // Prevent instantiation
    }

    public static void showSnackbar(View rootView, String message) {
        if (rootView != null && message != null) {
            Snackbar.make(rootView, message, Snackbar.LENGTH_SHORT).show();
        }
    }

    public static void showToast(Context context, String message) {
        if (context != null && message != null) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
        }
    }

    public static int parseColorSafe(String hex, int fallbackColor) {
        try {
            return Color.parseColor(hex);
        } catch (IllegalArgumentException | NullPointerException e) {
            return fallbackColor;
        }
    }

    public static String formatRatio(int value, int total) {
        return value + " / " + total;
    }

    public static String formatPercent(int percent) {
        return Math.max(0, Math.min(100, percent)) + "%";
    }

    public static void fadeInView(View view) {
        if (view == null) {
            return;
        }
        view.animate().cancel();
        view.setAlpha(0f);
        view.setVisibility(View.VISIBLE);
        view.animate().alpha(1f).setDuration(220L).start();
    }
}
