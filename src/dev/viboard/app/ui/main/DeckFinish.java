package dev.viboard.app.ui.main;

import android.graphics.Color;

import dev.viboard.app.theme.ThemeTokens;

/** Shared material colors for the control surface and its theme previews. */
public final class DeckFinish {
    private static final DeckFinish DARK = new DeckFinish(
            0xff191c20, 0xff111316, 0xff35393f, 0xff272b30, 0xff14171a,
            0xffedf0f2, 0xffa1aab4, 0xff6de1cd, 0xff73e5d0, 0xff46c5b1, 0xff0b342f);
    private static final DeckFinish LIGHT = new DeckFinish(
            0xfff4f7f8, 0xffe1e7eb, 0xffffffff, 0xfff3f6f9, 0xffc7cfd6,
            0xff21303c, 0xff596a77, 0xff08776f, 0xff138c82, 0xff006f68, 0xffffffff);
    private static final DeckFinish WARM = new DeckFinish(
            0xfff2ebdf, 0xffe6dac9, 0xfffff9ee, 0xfff2e8d9, 0xffcbb9a2,
            0xff3a312a, 0xff766451, 0xffa14920, 0xffc56736, 0xffa74720, 0xfffffaf3);

    public final int bodyTop;
    public final int bodyBottom;
    public final int faceTop;
    public final int faceBottom;
    public final int edge;
    public final int ink;
    public final int secondary;
    public final int accent;
    final int actionTop;
    final int actionBottom;
    final int actionInk;

    private DeckFinish(int bodyTop, int bodyBottom, int faceTop, int faceBottom, int edge,
            int ink, int secondary, int accent, int actionTop, int actionBottom, int actionInk) {
        this.bodyTop = bodyTop;
        this.bodyBottom = bodyBottom;
        this.faceTop = faceTop;
        this.faceBottom = faceBottom;
        this.edge = edge;
        this.ink = ink;
        this.secondary = secondary;
        this.accent = accent;
        this.actionTop = actionTop;
        this.actionBottom = actionBottom;
        this.actionInk = actionInk;
    }

    public static DeckFinish forTheme(ThemeTokens theme) {
        if (MainReferenceHome.usesFreshReference(theme)) {
            return LIGHT;
        }
        return MainReferenceHome.usesWarmReference(theme) ? WARM : DARK;
    }

    public boolean dark() {
        return this == DARK;
    }

    static int alpha(int color, int alpha) {
        return (color & 0x00ffffff) | (alpha << 24);
    }

    static int mix(int from, int to, float t) {
        return Color.rgb(
                Math.round(Color.red(from) * (1 - t) + Color.red(to) * t),
                Math.round(Color.green(from) * (1 - t) + Color.green(to) * t),
                Math.round(Color.blue(from) * (1 - t) + Color.blue(to) * t));
    }
}
