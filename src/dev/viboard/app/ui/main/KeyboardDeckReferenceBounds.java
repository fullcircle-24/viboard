package dev.viboard.app.ui.main;

import android.graphics.RectF;

import dev.viboard.app.theme.ThemeTokens;

final class KeyboardDeckReferenceBounds {
    static RectF bounds(ThemeTokens theme, KeyboardDeckLayout.Entry entry) {
        return StitchHomeLayoutSpec.keyboardKey(entry);
    }

    static KeyboardDeckLayout.Entry hitTest(ThemeTokens theme, float x, float y) {
        for (KeyboardDeckLayout.Entry entry : KeyboardDeckLayout.entries()) {
            if (bounds(theme, entry).contains(x, y)) {
                return entry;
            }
        }
        return null;
    }

    static boolean isFnKey(ThemeTokens theme, float x, float y) {
        return bounds(theme, KeyboardDeckLayout.entryFor(KeyboardDeckLayout.Key.FN)).contains(x, y);
    }

    private KeyboardDeckReferenceBounds() {
    }
}
