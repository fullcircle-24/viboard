package dev.viboard.app.input;

import dev.viboard.app.hid.HidReports;
import dev.viboard.app.hid.HidUsage;

import java.util.List;

public final class TextTyperProbe {
    public static void main(String[] args) {
        TextTyper typer = new TextTyper();
        List<HidUsage.KeyStroke> strokes = typer.keystrokesFor("Aa1!\n\t ?");
        assertStroke(strokes.get(0), HidReports.MOD_LEFT_SHIFT, HidUsage.KEY_A);
        assertStroke(strokes.get(1), 0, HidUsage.KEY_A);
        assertStroke(strokes.get(2), 0, HidUsage.KEY_1);
        assertStroke(strokes.get(3), HidReports.MOD_LEFT_SHIFT, HidUsage.KEY_1);
        assertStroke(strokes.get(4), 0, HidUsage.KEY_ENTER);
        assertStroke(strokes.get(5), 0, HidUsage.KEY_TAB);
        assertStroke(strokes.get(6), 0, HidUsage.KEY_SPACE);
        assertStroke(strokes.get(7), HidReports.MOD_LEFT_SHIFT, HidUsage.KEY_SLASH);
        if (typer.reportCountFor("Aa1!\n\t ?") != 16) {
            throw new AssertionError("Expected press+release report count for every character.");
        }
        CountingEmitter emitter = new CountingEmitter();
        if (!typer.type("Aa1!\n\t ?", emitter) || emitter.reportCount != 16 || emitter.releaseCount != 8) {
            throw new AssertionError("Unexpected emitter counts.");
        }
        assertUnsupported(typer, "中文");
        assertRejectsNegativeDelay();
        if (TextTyper.hidPaced().reportCountFor("ok") != 6) {
            throw new AssertionError("Expected paced report count to include keyboard warm-up releases.");
        }
        assertInterruptedPacedSendReleasesKey();

        for (int i = 0; i < strokes.size(); i++) {
            System.out.println(i + ": " + strokes.get(i).summary());
        }
    }

    private static void assertStroke(HidUsage.KeyStroke stroke, int modifier, int usage) {
        if (stroke.modifier() != modifier || stroke.usage() != usage) {
            throw new AssertionError("Unexpected stroke: " + stroke.summary());
        }
    }

    private static void assertUnsupported(TextTyper typer, String value) {
        try {
            typer.keystrokesFor(value);
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError("Expected unsupported text: " + value);
    }

    private static void assertRejectsNegativeDelay() {
        try {
            new TextTyper(-1);
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError("Expected negative delay to be rejected.");
    }

    private static void assertInterruptedPacedSendReleasesKey() {
        InterruptingEmitter emitter = new InterruptingEmitter();
        boolean ok = new TextTyper(1).type("r", emitter);
        Thread.interrupted();
        if (ok || emitter.reportCount != 4 || emitter.releaseCount != 3) {
            throw new AssertionError("Interrupted paced send must release the pressed key.");
        }
    }

    private static final class CountingEmitter implements TextTyper.KeyEmitter {
        private int reportCount;
        private int releaseCount;

        @Override
        public boolean send(int modifier, int usage) {
            reportCount++;
            if (modifier == 0 && usage == 0) {
                releaseCount++;
            }
            return true;
        }
    }

    private static final class InterruptingEmitter implements TextTyper.KeyEmitter {
        private int reportCount;
        private int releaseCount;

        @Override
        public boolean send(int modifier, int usage) {
            reportCount++;
            if (modifier == 0 && usage == 0) {
                releaseCount++;
            } else {
                Thread.currentThread().interrupt();
            }
            return true;
        }
    }

    private TextTyperProbe() {
    }
}
