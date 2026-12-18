package dev.viboard.app.diagnostics;

public final class HidTestResultLogProbe {
    public static void main(String[] args) {
        HidTestResultLog log = new HidTestResultLog(2);
        assertContains(log.statusText(0L), "Test results: none");

        log.record("Test Key A", true, 1000L, "press=true release=true");
        assertSize(log, 1);
        assertContains(log.statusText(1200L), "Test Key A: PASS (200ms ago) press=true release=true");

        log.record("Test Click", false, 1300L, "press=true release=false");
        assertSize(log, 2);
        assertContains(log.statusText(1400L), "Test Click: FAIL (100ms ago) press=true release=false");

        log.record("Test Move", true, 1500L, "send=true");
        assertSize(log, 2);
        assertContains(log.statusText(1600L), "Test Move: PASS (100ms ago) send=true");
        if (log.statusText(1600L).contains("Test Key A")) {
            throw new AssertionError("Expected max entry trimming to remove oldest result.");
        }

        System.out.println(log.statusText(1600L));
    }

    private static void assertSize(HidTestResultLog log, int expected) {
        if (log.entries().size() != expected) {
            throw new AssertionError("Expected " + expected + " entries, got " + log.entries().size());
        }
    }

    private static void assertContains(String text, String expected) {
        if (!text.contains(expected)) {
            throw new AssertionError("Expected to find: " + expected + "\nIn:\n" + text);
        }
    }
}
