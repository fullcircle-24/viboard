package dev.viboard.app.diagnostics;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class HidTestResultLog {
    private final int maxEntries;
    private final List<Entry> entries = new ArrayList<>();

    public HidTestResultLog(int maxEntries) {
        this.maxEntries = Math.max(1, maxEntries);
    }

    public void record(String action, boolean passed, long atMs, String detail) {
        entries.add(0, new Entry(action, passed, Math.max(0L, atMs), detail));
        while (entries.size() > maxEntries) {
            entries.remove(entries.size() - 1);
        }
    }

    public List<Entry> entries() {
        return Collections.unmodifiableList(entries);
    }

    public String statusText(long nowMs) {
        if (entries.isEmpty()) {
            return "Test results: none";
        }
        StringBuilder builder = new StringBuilder("Test results:");
        for (Entry entry : entries) {
            builder.append('\n').append(entry.statusText(nowMs));
        }
        return builder.toString();
    }

    public static final class Entry {
        private final String action;
        private final boolean passed;
        private final long atMs;
        private final String detail;

        private Entry(String action, boolean passed, long atMs, String detail) {
            this.action = safeText(action, "Unnamed test");
            this.passed = passed;
            this.atMs = atMs;
            this.detail = safeText(detail, "No detail");
        }

        public String action() {
            return action;
        }

        public boolean passed() {
            return passed;
        }

        public String statusText(long nowMs) {
            long ageMs = Math.max(0L, nowMs - atMs);
            return action
                    + ": "
                    + (passed ? "PASS" : "FAIL")
                    + " ("
                    + ageMs
                    + "ms ago) "
                    + detail;
        }

        private static String safeText(String value, String fallback) {
            if (value == null || value.trim().isEmpty()) {
                return fallback;
            }
            return value;
        }
    }
}
