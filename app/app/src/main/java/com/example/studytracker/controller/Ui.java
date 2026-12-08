package com.example.studytracker.controller;

import android.os.Build;
import android.view.HapticFeedbackConstants;
import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/** Utilitaires d'interface : insets système + retour haptique. */
public final class Ui {

    private Ui() { }

    /** Garde le contenu hors des barres système (Android 15+) et au-dessus du clavier. */
    public static void insets(View root) {
        final int l = root.getPaddingLeft();
        final int t = root.getPaddingTop();
        final int r = root.getPaddingRight();
        final int b = root.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            v.setPadding(l + bars.left, t + bars.top, r + bars.right,
                    b + Math.max(bars.bottom, ime.bottom));
            return insets;
        });
    }

    /**
     * Retour haptique. confirm = true : validation (ajout / enregistrement),
     * false : action destructive (suppression). CONFIRM n'existe qu'à partir d'Android 11.
     */
    public static void haptic(View v, boolean confirm) {
        int type;
        if (confirm) {
            type = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                    ? HapticFeedbackConstants.CONFIRM : HapticFeedbackConstants.VIRTUAL_KEY;
        } else {
            type = HapticFeedbackConstants.LONG_PRESS;
        }
        v.performHapticFeedback(type);
    }
}
