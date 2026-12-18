package dev.viboard.app.hid;

public final class HidUsage {
    public static final int KEY_A = 0x04;
    public static final int KEY_X = 0x1B;
    public static final int KEY_1 = 0x1E;
    public static final int KEY_ENTER = 0x28;
    public static final int KEY_TAB = 0x2B;
    public static final int KEY_SPACE = 0x2C;
    public static final int KEY_ESCAPE = 0x29;
    public static final int KEY_BACKSPACE = 0x2A;
    public static final int KEY_MINUS = 0x2D;
    public static final int KEY_EQUAL = 0x2E;
    public static final int KEY_LEFT_BRACKET = 0x2F;
    public static final int KEY_RIGHT_BRACKET = 0x30;
    public static final int KEY_BACKSLASH = 0x31;
    public static final int KEY_SEMICOLON = 0x33;
    public static final int KEY_APOSTROPHE = 0x34;
    public static final int KEY_GRAVE = 0x35;
    public static final int KEY_COMMA = 0x36;
    public static final int KEY_DOT = 0x37;
    public static final int KEY_SLASH = 0x38;
    public static final int KEY_CAPS_LOCK = 0x39;
    public static final int KEY_RIGHT = 0x4F;
    public static final int KEY_LEFT = 0x50;
    public static final int KEY_DOWN = 0x51;
    public static final int KEY_UP = 0x52;
    public static final int KEY_HOME = 0x4A;
    public static final int KEY_PAGE_UP = 0x4B;
    public static final int KEY_DELETE_FORWARD = 0x4C;
    public static final int KEY_END = 0x4D;
    public static final int KEY_PAGE_DOWN = 0x4E;

    public static KeyStroke usAscii(char value) {
        if (value >= 'a' && value <= 'z') {
            return new KeyStroke(0, KEY_A + value - 'a');
        }
        if (value >= 'A' && value <= 'Z') {
            return shifted(KEY_A + value - 'A');
        }
        if (value >= '1' && value <= '9') {
            return new KeyStroke(0, KEY_1 + value - '1');
        }
        switch (value) {
            case '0':
                return new KeyStroke(0, 0x27);
            case '\n':
            case '\r':
                return new KeyStroke(0, KEY_ENTER);
            case '\t':
                return new KeyStroke(0, KEY_TAB);
            case ' ':
                return new KeyStroke(0, KEY_SPACE);
            case '!':
                return shifted(KEY_1);
            case '@':
                return shifted(KEY_1 + 1);
            case '#':
                return shifted(KEY_1 + 2);
            case '$':
                return shifted(KEY_1 + 3);
            case '%':
                return shifted(KEY_1 + 4);
            case '^':
                return shifted(KEY_1 + 5);
            case '&':
                return shifted(KEY_1 + 6);
            case '*':
                return shifted(KEY_1 + 7);
            case '(':
                return shifted(KEY_1 + 8);
            case ')':
                return shifted(0x27);
            case '-':
                return new KeyStroke(0, KEY_MINUS);
            case '_':
                return shifted(KEY_MINUS);
            case '=':
                return new KeyStroke(0, KEY_EQUAL);
            case '+':
                return shifted(KEY_EQUAL);
            case '[':
                return new KeyStroke(0, KEY_LEFT_BRACKET);
            case '{':
                return shifted(KEY_LEFT_BRACKET);
            case ']':
                return new KeyStroke(0, KEY_RIGHT_BRACKET);
            case '}':
                return shifted(KEY_RIGHT_BRACKET);
            case '\\':
                return new KeyStroke(0, KEY_BACKSLASH);
            case '|':
                return shifted(KEY_BACKSLASH);
            case ';':
                return new KeyStroke(0, KEY_SEMICOLON);
            case ':':
                return shifted(KEY_SEMICOLON);
            case '\'':
                return new KeyStroke(0, KEY_APOSTROPHE);
            case '"':
                return shifted(KEY_APOSTROPHE);
            case '`':
                return new KeyStroke(0, KEY_GRAVE);
            case '~':
                return shifted(KEY_GRAVE);
            case ',':
                return new KeyStroke(0, KEY_COMMA);
            case '<':
                return shifted(KEY_COMMA);
            case '.':
                return new KeyStroke(0, KEY_DOT);
            case '>':
                return shifted(KEY_DOT);
            case '/':
                return new KeyStroke(0, KEY_SLASH);
            case '?':
                return shifted(KEY_SLASH);
            default:
                throw new IllegalArgumentException("Unsupported US ASCII character: U+" + Integer.toHexString(value));
        }
    }

    private static KeyStroke shifted(int usage) {
        return new KeyStroke(HidReports.MOD_LEFT_SHIFT, usage);
    }

    private HidUsage() {
    }

    public static final class KeyStroke {
        private final int modifier;
        private final int usage;

        public KeyStroke(int modifier, int usage) {
            this.modifier = modifier;
            this.usage = usage;
        }

        public int modifier() {
            return modifier;
        }

        public int usage() {
            return usage;
        }

        public String summary() {
            return "modifier=" + modifier + " usage=0x" + Integer.toHexString(usage);
        }
    }
}
