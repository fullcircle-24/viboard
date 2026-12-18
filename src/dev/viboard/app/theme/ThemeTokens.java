package dev.viboard.app.theme;

public final class ThemeTokens {
    private final String id;
    private final String displayName;
    private final int appBackground;
    private final int textPrimary;
    private final int textAccent;
    private final int textDanger;
    private final int textAmber;
    private final int textMuted;
    private final int textMutedAccent;
    private final int draftHint;
    private final int draftDiagnosticBackground;
    private final int surfaceTop;
    private final int surfaceBottom;
    private final int surfaceStroke;
    private final int metalTop;
    private final int metalMid;
    private final int metalBottom;
    private final int strokeOuter;
    private final int strokeInner;
    private final int sendTop;
    private final int sendMid;
    private final int sendBottom;

    private static final ThemeTokens HARDWARE_DARK = createHardwareDark();
    private static final ThemeTokens FRESH_LIGHT = createFreshLight();
    private static final ThemeTokens WARM_CODE = createWarmCode();
    private static final ThemeTokens[] DEFAULTS = {
            HARDWARE_DARK,
            FRESH_LIGHT,
            WARM_CODE
    };

    private ThemeTokens(
            String id,
            String displayName,
            int appBackground,
            int textPrimary,
            int textAccent,
            int textDanger,
            int textAmber,
            int textMuted,
            int textMutedAccent,
            int draftHint,
            int draftDiagnosticBackground,
            int surfaceTop,
            int surfaceBottom,
            int surfaceStroke,
            int metalTop,
            int metalMid,
            int metalBottom,
            int strokeOuter,
            int strokeInner,
            int sendTop,
            int sendMid,
            int sendBottom) {
        this.id = id;
        this.displayName = displayName;
        this.appBackground = appBackground;
        this.textPrimary = textPrimary;
        this.textAccent = textAccent;
        this.textDanger = textDanger;
        this.textAmber = textAmber;
        this.textMuted = textMuted;
        this.textMutedAccent = textMutedAccent;
        this.draftHint = draftHint;
        this.draftDiagnosticBackground = draftDiagnosticBackground;
        this.surfaceTop = surfaceTop;
        this.surfaceBottom = surfaceBottom;
        this.surfaceStroke = surfaceStroke;
        this.metalTop = metalTop;
        this.metalMid = metalMid;
        this.metalBottom = metalBottom;
        this.strokeOuter = strokeOuter;
        this.strokeInner = strokeInner;
        this.sendTop = sendTop;
        this.sendMid = sendMid;
        this.sendBottom = sendBottom;
    }

    public static ThemeTokens hardwareDark() {
        return HARDWARE_DARK;
    }

    public static ThemeTokens freshLight() {
        return FRESH_LIGHT;
    }

    public static ThemeTokens warmCode() {
        return WARM_CODE;
    }

    private static ThemeTokens createHardwareDark() {
        return new ThemeTokens(
                "hardware_dark",
                "Hardware Dark",
                rgb(13, 15, 15),
                0xffe2dccf,
                0xff4adbcf,
                0xffff7d63,
                0xffffbd4a,
                0xff77766f,
                0xff337d78,
                argb(120, 226, 222, 212),
                argb(190, 14, 18, 18),
                rgb(17, 22, 22),
                rgb(9, 12, 12),
                rgb(61, 64, 63),
                0xff232424,
                0xff181919,
                0xff0d0e0e,
                0xff303231,
                0xff4a4d4c,
                rgb(75, 205, 196),
                rgb(23, 153, 144),
                rgb(8, 105, 99));
    }

    private static ThemeTokens createFreshLight() {
        return new ThemeTokens(
                "fresh_light",
                "Fresh Light",
                rgb(249, 251, 250),
                0xff263433,
                0xff19a99a,
                0xffd85f4d,
                0xffb9852f,
                0xff7c918d,
                0xff5aa79f,
                argb(145, 70, 91, 88),
                argb(210, 240, 250, 248),
                rgb(252, 254, 253),
                rgb(238, 245, 243),
                rgb(190, 220, 214),
                0xfffbfdfc,
                0xfff0f6f4,
                0xffe3eeeb,
                0xffd2dfdc,
                0xffffffff,
                rgb(119, 222, 207),
                rgb(61, 194, 180),
                rgb(22, 155, 144));
    }

    private static ThemeTokens createWarmCode() {
        return new ThemeTokens(
                "warm_code",
                "Warm Code",
                rgb(239, 231, 217),
                0xff3f3931,
                0xffb65f36,
                0xffb65f36,
                0xffc07a3f,
                0xff8d8172,
                0xffb56a42,
                argb(150, 63, 57, 49),
                argb(188, 239, 229, 211),
                rgb(246, 239, 228),
                rgb(225, 212, 195),
                rgb(194, 176, 153),
                0xfff7efe2,
                0xffeadfce,
                0xffcab79b,
                0xffbca78c,
                0xfffffbf0,
                rgb(211, 133, 96),
                rgb(190, 95, 57),
                rgb(151, 72, 43));
    }

    public static ThemeTokens[] defaults() {
        return DEFAULTS.clone();
    }

    public static ThemeTokens forId(String id) {
        if (id == null || id.length() == 0) {
            return HARDWARE_DARK;
        }
        for (ThemeTokens theme : DEFAULTS) {
            if (theme.id().equals(id)) {
                return theme;
            }
        }
        return HARDWARE_DARK;
    }

    private static int rgb(int red, int green, int blue) {
        return argb(255, red, green, blue);
    }

    private static int argb(int alpha, int red, int green, int blue) {
        return ((alpha & 0xff) << 24)
                | ((red & 0xff) << 16)
                | ((green & 0xff) << 8)
                | (blue & 0xff);
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public int appBackground() {
        return appBackground;
    }

    public int textPrimary() {
        return textPrimary;
    }

    public int textAccent() {
        return textAccent;
    }

    public int textDanger() {
        return textDanger;
    }

    public int textAmber() {
        return textAmber;
    }

    public int textMuted() {
        return textMuted;
    }

    public int textMutedAccent() {
        return textMutedAccent;
    }

    public int draftHint() {
        return draftHint;
    }

    public int draftDiagnosticBackground() {
        return draftDiagnosticBackground;
    }

    public int surfaceTop() {
        return surfaceTop;
    }

    public int surfaceBottom() {
        return surfaceBottom;
    }

    public int surfaceStroke() {
        return surfaceStroke;
    }

    public int metalTop() {
        return metalTop;
    }

    public int metalMid() {
        return metalMid;
    }

    public int metalBottom() {
        return metalBottom;
    }

    public int strokeOuter() {
        return strokeOuter;
    }

    public int strokeInner() {
        return strokeInner;
    }

    public int sendTop() {
        return sendTop;
    }

    public int sendMid() {
        return sendMid;
    }

    public int sendBottom() {
        return sendBottom;
    }
}
