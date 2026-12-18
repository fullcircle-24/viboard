package dev.viboard.app.ui.main;

import dev.viboard.app.hid.HidReports;
import dev.viboard.app.hid.HidUsage;

public final class KeyboardDeckLayoutProbe {
    public static void main(String[] args) {
        assertKeyCount();
        assertExactBounds();
        assertActions();
        assertNoOverlap();
        assertPrdGeometry();
        assertHitTest();
        System.out.println("KeyboardDeckLayoutProbe passed");
    }

    private static void assertKeyCount() {
        KeyboardDeckLayout.Entry[] entries = KeyboardDeckLayout.entries();
        if (entries.length != 14) {
            throw new AssertionError("Unexpected visible entry count: " + entries.length);
        }
    }

    private static void assertExactBounds() {
        assertBounds(KeyboardDeckLayout.Key.ESC, 49, 1383, 210, 1460);
        assertBounds(KeyboardDeckLayout.Key.COPY, 241, 1383, 411, 1460);
        assertBounds(KeyboardDeckLayout.Key.PASTE, 441, 1383, 610, 1460);
        assertBounds(KeyboardDeckLayout.Key.DELETE, 640, 1383, 812, 1460);
        assertBounds(KeyboardDeckLayout.Key.TAB, 49, 1479, 210, 1555);
        assertBounds(KeyboardDeckLayout.Key.UP, 241, 1479, 411, 1555);
        assertBounds(KeyboardDeckLayout.Key.SLASH, 441, 1479, 610, 1555);
        assertBounds(KeyboardDeckLayout.Key.MIC, 640, 1479, 812, 1657);
        assertBounds(KeyboardDeckLayout.Key.LEFT, 49, 1578, 210, 1657);
        assertBounds(KeyboardDeckLayout.Key.DOWN, 241, 1578, 411, 1657);
        assertBounds(KeyboardDeckLayout.Key.RIGHT, 441, 1578, 610, 1657);
        assertBounds(KeyboardDeckLayout.Key.FN, 49, 1680, 210, 1794);
        assertBounds(KeyboardDeckLayout.Key.SPACE, 241, 1680, 610, 1794);
        assertBounds(KeyboardDeckLayout.Key.ENTER, 640, 1680, 812, 1794);
    }

    private static void assertActions() {
        assertAction(KeyboardDeckLayout.Key.ESC, 0, HidUsage.KEY_ESCAPE);
        assertActionLabel(KeyboardDeckLayout.Key.ESC, "Escape");
        assertAction(KeyboardDeckLayout.Key.COPY, HidReports.MOD_LEFT_GUI, HidReports.KEY_C);
        assertActionLabel(KeyboardDeckLayout.Key.COPY, "Cmd+C");
        assertAction(KeyboardDeckLayout.Key.PASTE, HidReports.MOD_LEFT_GUI, HidReports.KEY_V);
        assertActionLabel(KeyboardDeckLayout.Key.PASTE, "Cmd+V");
        assertAction(KeyboardDeckLayout.Key.DELETE, 0, HidUsage.KEY_BACKSPACE);
        assertActionLabel(KeyboardDeckLayout.Key.DELETE, "Backspace");
        assertAction(KeyboardDeckLayout.Key.TAB, 0, HidUsage.KEY_TAB);
        assertActionLabel(KeyboardDeckLayout.Key.TAB, "Tab");
        assertAction(KeyboardDeckLayout.Key.UP, 0, HidUsage.KEY_UP);
        assertActionLabel(KeyboardDeckLayout.Key.UP, "Arrow Up");
        assertAction(KeyboardDeckLayout.Key.SLASH, 0, HidUsage.KEY_SLASH);
        assertActionLabel(KeyboardDeckLayout.Key.SLASH, "Slash");
        assertAction(KeyboardDeckLayout.Key.MIC, HidReports.MOD_LEFT_ALT, 0);
        assertActionLabel(KeyboardDeckLayout.Key.MIC, "Left Alt");
        assertAction(KeyboardDeckLayout.Key.LEFT, 0, HidUsage.KEY_LEFT);
        assertActionLabel(KeyboardDeckLayout.Key.LEFT, "Arrow Left");
        assertAction(KeyboardDeckLayout.Key.DOWN, 0, HidUsage.KEY_DOWN);
        assertActionLabel(KeyboardDeckLayout.Key.DOWN, "Arrow Down");
        assertAction(KeyboardDeckLayout.Key.RIGHT, 0, HidUsage.KEY_RIGHT);
        assertActionLabel(KeyboardDeckLayout.Key.RIGHT, "Arrow Right");
        assertAction(KeyboardDeckLayout.Key.FN, 0, 0);
        assertActionLabel(KeyboardDeckLayout.Key.FN, "FN layer");
        assertAction(KeyboardDeckLayout.Key.SPACE, 0, HidUsage.KEY_SPACE);
        assertActionLabel(KeyboardDeckLayout.Key.SPACE, "Space");
        assertAction(KeyboardDeckLayout.Key.ENTER, 0, HidUsage.KEY_ENTER);
        assertActionLabel(KeyboardDeckLayout.Key.ENTER, "Enter");
    }

    private static void assertNoOverlap() {
        KeyboardDeckLayout.Entry[] entries = KeyboardDeckLayout.entries();
        for (int i = 0; i < entries.length; i++) {
            for (int j = i + 1; j < entries.length; j++) {
                if (overlaps(entries[i].bounds(), entries[j].bounds())) {
                    throw new AssertionError(entries[i].key() + " overlaps " + entries[j].key());
                }
            }
        }
    }

    private static void assertPrdGeometry() {
        KeyboardDeckLayout.Entry esc = entry(KeyboardDeckLayout.Key.ESC);
        KeyboardDeckLayout.Entry copy = entry(KeyboardDeckLayout.Key.COPY);
        KeyboardDeckLayout.Entry paste = entry(KeyboardDeckLayout.Key.PASTE);
        KeyboardDeckLayout.Entry delete = entry(KeyboardDeckLayout.Key.DELETE);
        KeyboardDeckLayout.Entry tab = entry(KeyboardDeckLayout.Key.TAB);
        KeyboardDeckLayout.Entry up = entry(KeyboardDeckLayout.Key.UP);
        KeyboardDeckLayout.Entry slash = entry(KeyboardDeckLayout.Key.SLASH);
        KeyboardDeckLayout.Entry mic = entry(KeyboardDeckLayout.Key.MIC);
        KeyboardDeckLayout.Entry left = entry(KeyboardDeckLayout.Key.LEFT);
        KeyboardDeckLayout.Entry down = entry(KeyboardDeckLayout.Key.DOWN);
        KeyboardDeckLayout.Entry right = entry(KeyboardDeckLayout.Key.RIGHT);
        KeyboardDeckLayout.Entry fn = entry(KeyboardDeckLayout.Key.FN);
        KeyboardDeckLayout.Entry space = entry(KeyboardDeckLayout.Key.SPACE);
        KeyboardDeckLayout.Entry enter = entry(KeyboardDeckLayout.Key.ENTER);

        assertTrue(esc.row() == 0 && copy.row() == 0 && paste.row() == 0 && delete.row() == 0,
                "Esc/Copy/Paste/Delete must form the first row");
        assertTrue(tab.row() == 1 && up.row() == 1 && slash.row() == 1,
                "Tab/Up/Slash must form the second row");
        assertTrue(left.row() == 2 && down.row() == 2 && right.row() == 2,
                "Left/Down/Right must form the third row");
        assertTrue(fn.row() == 3 && space.row() == 3 && enter.row() == 3,
                "FN/Space/Enter must form the fourth row");
        assertTrue(mic.row() == 1 && mic.rowSpan() == 2,
                "Mic must be one key spanning the second and third rows");
        assertTrue(tab.bounds().right() < up.bounds().left(), "Tab must sit left of Up");
        assertTrue(up.bounds().right() < slash.bounds().left(), "Slash must sit right of Up");
        assertTrue(left.bounds().right() < down.bounds().left(), "Left must sit left of Down");
        assertTrue(down.bounds().right() < right.bounds().left(), "Down must sit left of Right");
        assertTrue(space.bounds().width() > enter.bounds().width(), "Space must remain the wide key");
    }

    private static void assertHitTest() {
        for (KeyboardDeckLayout.Entry entry : KeyboardDeckLayout.entries()) {
            float x = (entry.bounds().left() + entry.bounds().right()) / 2f;
            float y = (entry.bounds().top() + entry.bounds().bottom()) / 2f;
            KeyboardDeckLayout.Entry hit = KeyboardDeckLayout.hitTest(x, y);
            if (hit == null || hit.key() != entry.key()) {
                throw new AssertionError("Hit test failed for " + entry.key());
            }
        }
        if (KeyboardDeckLayout.hitTest(625, 1600) != null) {
            throw new AssertionError("Gap left of Mic must not hit a key");
        }
    }

    private static void assertBounds(
            KeyboardDeckLayout.Key key,
            int left,
            int top,
            int right,
            int bottom) {
        KeyboardDeckLayout.Bounds bounds = entry(key).bounds();
        if (bounds.left() != left
                || bounds.top() != top
                || bounds.right() != right
                || bounds.bottom() != bottom) {
            throw new AssertionError("Unexpected bounds for " + key);
        }
    }

    private static void assertAction(KeyboardDeckLayout.Key key, int modifier, int usage) {
        KeyboardDeckLayout.Entry entry = entry(key);
        if (entry.modifier() != modifier || entry.usage() != usage) {
            throw new AssertionError("Unexpected action for " + key);
        }
    }

    private static void assertActionLabel(KeyboardDeckLayout.Key key, String expected) {
        String actual = entry(key).actionLabel();
        if (!expected.equals(actual)) {
            throw new AssertionError("Unexpected action label for " + key + ": " + actual);
        }
    }

    private static KeyboardDeckLayout.Entry entry(KeyboardDeckLayout.Key key) {
        return KeyboardDeckLayout.entryFor(key);
    }

    private static boolean overlaps(KeyboardDeckLayout.Bounds first, KeyboardDeckLayout.Bounds second) {
        return first.left() < second.right()
                && first.right() > second.left()
                && first.top() < second.bottom()
                && first.bottom() > second.top();
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private KeyboardDeckLayoutProbe() {
    }
}
