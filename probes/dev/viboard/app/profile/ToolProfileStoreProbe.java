package dev.viboard.app.profile;

import java.util.HashMap;
import java.util.Map;

public final class ToolProfileStoreProbe {
    public static void main(String[] args) {
        FakeSharedPreferences preferences = new FakeSharedPreferences(true);
        ToolProfileStore store = new ToolProfileStore(preferences);
        ToolProfileSet defaults = store.load();
        assertEquals("codex", defaults.launchProfile().id(), "default launch");
        assertEquals("claude", defaults.nextEnabledAfter("codex").id(), "default cycle");

        ToolProfileSet edited = defaults
                .withProfile(defaults.profileForId("claude").withEnabled(false))
                .withDefaultProfile("cursor")
                .moveProfile("antigravity", -3);
        assertTrue(store.save(edited), "save result");
        assertTrue(preferences.commitCalled(), "save uses commit");
        assertFalse(preferences.applyCalled(), "save avoids apply");

        ToolProfileSet loaded = store.load();
        assertEquals("cursor", loaded.launchProfile().id(), "loaded launch");
        assertEquals("antigravity", loaded.profiles()[0].id(), "loaded order");
        assertFalse(loaded.profileForId("claude").enabled(), "loaded disabled Claude");
        assertEquals("codex", loaded.nextEnabledAfter("antigravity").id(), "loaded cycle order");

        FakeSharedPreferences corrupted = new FakeSharedPreferences(true);
        corrupted.strings.put("profile_order", "missing,cursor,cursor");
        corrupted.strings.put("profile_enabled", "missing,cursor");
        corrupted.strings.put("profile_default", "missing");
        ToolProfileSet recovered = new ToolProfileStore(corrupted).load();
        assertEquals("cursor", recovered.launchProfile().id(), "corrupted default fallback");
        assertEquals("cursor", recovered.profiles()[0].id(), "corrupted known id retained");
        assertEquals(4, recovered.profiles().length, "corrupted missing defaults restored");

        FakeSharedPreferences failing = new FakeSharedPreferences(false);
        ToolProfileStore failingStore = new ToolProfileStore(failing);
        assertFalse(failingStore.save(edited), "failed save result");
        assertEquals("codex", failingStore.load().launchProfile().id(), "failed save keeps defaults");
        System.out.println("ToolProfileStoreProbe passed");
    }

    private static void assertEquals(String expected, String actual, String label) {
        if (!expected.equals(actual)) {
            throw new AssertionError(label + " expected " + expected + " but was " + actual);
        }
    }

    private static void assertEquals(int expected, int actual, String label) {
        if (expected != actual) {
            throw new AssertionError(label + " expected " + expected + " but was " + actual);
        }
    }

    private static void assertTrue(boolean value, String label) {
        if (!value) {
            throw new AssertionError(label + " expected true");
        }
    }

    private static void assertFalse(boolean value, String label) {
        if (value) {
            throw new AssertionError(label + " expected false");
        }
    }

    private static final class FakeSharedPreferences implements ToolProfilePersistence.Preferences {
        private final Map<String, String> strings = new HashMap<>();
        private final boolean commitResult;
        private boolean commitCalled;
        private boolean applyCalled;

        FakeSharedPreferences(boolean commitResult) {
            this.commitResult = commitResult;
        }

        boolean commitCalled() {
            return commitCalled;
        }

        boolean applyCalled() {
            return applyCalled;
        }

        @Override
        public String getString(String key, String defaultValue) {
            return strings.containsKey(key) ? strings.get(key) : defaultValue;
        }

        @Override
        public ToolProfilePersistence.Editor edit() {
            return new FakeEditor();
        }

        private final class FakeEditor implements ToolProfilePersistence.Editor {
            private final Map<String, String> pending = new HashMap<>();

            @Override
            public ToolProfilePersistence.Editor putString(String key, String value) {
                pending.put(key, value);
                return this;
            }

            @Override
            public boolean commit() {
                commitCalled = true;
                if (commitResult) {
                    strings.putAll(pending);
                }
                return commitResult;
            }

            @Override
            public void apply() {
                applyCalled = true;
                strings.putAll(pending);
            }
        }
    }

    private ToolProfileStoreProbe() {
    }
}
