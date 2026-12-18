package dev.viboard.app.input;

import dev.viboard.app.profile.SendSettings;

public final class TextSendStrategyProbe {
    public static void main(String[] args) {
        TextSendStrategy strategy = TextSendStrategy.instance();
        if (strategy != TextSendStrategy.instance()) {
            throw new AssertionError("TextSendStrategy must be shared.");
        }
        assertPlan(
                strategy.choose("plan next round", SendSettings.defaults()),
                TextSendMethod.TYPE,
                true,
                false);
        assertPlan(
                strategy.choose("中文 prompt", SendSettings.defaults()),
                TextSendMethod.PASTE_SHORTCUT_ONLY,
                false,
                true);
        assertPlan(
                strategy.choose("中文 prompt", new SendSettings(TextSendMethod.PASTE_SHORTCUT_ONLY, false, true)),
                TextSendMethod.PASTE_SHORTCUT_ONLY,
                true,
                true);
        assertPlan(
                strategy.choose("日本語 prompt", new SendSettings(TextSendMethod.TYPE, false, true)),
                TextSendMethod.UNSUPPORTED,
                false,
                false);
        assertPlan(
                strategy.choose("", SendSettings.defaults()),
                TextSendMethod.UNSUPPORTED,
                false,
                false);

        String[] samples = new String[] {"plan next round", "中文 prompt", "日本語 prompt", ""};
        for (String sample : samples) {
            System.out.println(display(sample) + " -> " + strategy.choose(sample, SendSettings.defaults()).summary());
        }
    }

    private static void assertPlan(
            TextSendPlan plan,
            TextSendMethod expectedMethod,
            boolean expectedSupported,
            boolean expectedHostClipboard) {
        if (plan.method() != expectedMethod
                || plan.supported() != expectedSupported
                || plan.requiresHostClipboard() != expectedHostClipboard) {
            throw new AssertionError("Unexpected plan: " + plan.summary());
        }
    }

    private static String display(String value) {
        if (value == null || value.isEmpty()) {
            return "(empty)";
        }
        return value;
    }

    private TextSendStrategyProbe() {
    }
}
