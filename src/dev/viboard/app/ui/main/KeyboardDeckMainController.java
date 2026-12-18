package dev.viboard.app.ui.main;

import dev.viboard.app.hid.HidUsage;
import dev.viboard.app.input.TextTyper;
import dev.viboard.app.profile.KeyboardDeckAction;
import dev.viboard.app.profile.KeyboardDeckActionKind;
import dev.viboard.app.profile.KeyboardDeckProfile;
import dev.viboard.app.profile.KeyboardDeckSlot;

public final class KeyboardDeckMainController {
    private KeyboardDeckProfile profile = KeyboardDeckProfile.defaults();

    public interface ShortcutSender {
        boolean send(String label, int modifier, int usage);
    }

    public KeyboardDeckProfile profile() {
        return profile;
    }

    public void setProfile(KeyboardDeckProfile profile) {
        this.profile = profile == null ? KeyboardDeckProfile.defaults() : profile;
    }

    public Action actionFor(
            KeyboardDeckLayout.Entry entry,
            KeyboardDeckSlot slot,
            boolean canSendReports) {
        if (entry == null) {
            return Action.noop("Keyboard deck key is missing.");
        }
        KeyboardDeckSlot safeSlot = slot == null ? KeyboardDeckSlot.NORMAL : slot;
        if (!canSendReports) {
            return Action.noop("Keyboard deck cannot send until HID is connected.");
        }
        KeyboardDeckAction action = profile.actionFor(entry.key().name(), safeSlot);
        return Action.from(entry.label(), safeSlot, action);
    }

    public Action actionFor(
            KeyboardDeckLayout.Entry entry,
            KeyboardDeckSlot requestedSlot,
            boolean fnActive,
            boolean canSendReports) {
        return actionFor(entry, activeSlot(requestedSlot, fnActive), canSendReports);
    }

    public SendResult send(
            KeyboardDeckLayout.Entry entry,
            KeyboardDeckSlot requestedSlot,
            boolean fnActive,
            boolean canSendReports,
            TextTyper typer,
            TextTyper.KeyEmitter emitter,
            ShortcutSender shortcutSender) {
        Action action = actionFor(entry, requestedSlot, fnActive, canSendReports);
        SendResult result = action.send(typer, emitter, shortcutSender);
        return result.withMessage(action.message(result.ok(), result.reportCount()));
    }

    private static KeyboardDeckSlot activeSlot(KeyboardDeckSlot requestedSlot, boolean fnActive) {
        if (requestedSlot == KeyboardDeckSlot.LONG_PRESS) {
            return KeyboardDeckSlot.LONG_PRESS;
        }
        return fnActive ? KeyboardDeckSlot.FN : KeyboardDeckSlot.NORMAL;
    }

    public static final class Action {
        private final boolean shouldSend;
        private final String message;
        private final String keyLabel;
        private final KeyboardDeckSlot slot;
        private final KeyboardDeckAction action;

        private Action(
                boolean shouldSend,
                String message,
                String keyLabel,
                KeyboardDeckSlot slot,
                KeyboardDeckAction action) {
            this.shouldSend = shouldSend;
            this.message = message;
            this.keyLabel = keyLabel == null ? "" : keyLabel;
            this.slot = slot == null ? KeyboardDeckSlot.NORMAL : slot;
            this.action = action == null ? KeyboardDeckAction.disabled() : action;
        }

        static Action noop(String message) {
            return new Action(false, message, "", KeyboardDeckSlot.NORMAL, KeyboardDeckAction.disabled());
        }

        static Action from(String keyLabel, KeyboardDeckSlot slot, KeyboardDeckAction action) {
            KeyboardDeckAction safeAction = action == null ? KeyboardDeckAction.disabled() : action;
            if (safeAction.kind() == KeyboardDeckActionKind.DISABLED) {
                return new Action(false,
                        "Keyboard deck " + keyLabel + " " + slotLabel(slot) + " is disabled.",
                        keyLabel,
                        slot,
                        safeAction);
            }
            if (safeAction.kind() == KeyboardDeckActionKind.MOUSE_ACTION
                    || safeAction.kind() == KeyboardDeckActionKind.SYSTEM_ACTION) {
                return new Action(false,
                        "Keyboard deck " + keyLabel + " " + slotLabel(slot)
                                + " action " + safeAction.label() + " is not bound on the main screen yet.",
                        keyLabel,
                        slot,
                        safeAction);
            }
            return new Action(true, "", keyLabel, slot, safeAction);
        }

        public boolean typesText() {
            return action.kind() == KeyboardDeckActionKind.TEXT_COMMAND;
        }

        public boolean shouldSend() {
            return shouldSend;
        }

        public String message(boolean ok, int reportCount) {
            if (!shouldSend) {
                return message;
            }
            return "keyboard deck " + keyLabel + " " + slotLabel(slot) + " "
                    + action.label() + " returned " + ok + " with "
                    + reportCount + " keyboard reports.";
        }

        public SendResult send(
                TextTyper typer,
                TextTyper.KeyEmitter emitter,
                ShortcutSender shortcutSender) {
            if (!shouldSend || typer == null || emitter == null || shortcutSender == null) {
                return new SendResult(false, 0);
            }
            if (action.kind() == KeyboardDeckActionKind.KEYBOARD_SHORTCUT) {
                boolean ok = shortcutSender.send(reportLabel(), action.modifier(), action.usage());
                return new SendResult(ok, ok ? 2 : 0);
            }
            if (action.kind() == KeyboardDeckActionKind.TEXT_COMMAND) {
                try {
                    boolean textOk = typer.type(action.text(), emitter);
                    int reports = typer.reportCountFor(action.text());
                    if (!textOk) {
                        return new SendResult(false, reports);
                    }
                    if (action.sendEnterAfter()) {
                        boolean enterOk = shortcutSender.send(reportLabel() + " Enter", 0, HidUsage.KEY_ENTER);
                        return new SendResult(enterOk, reports + 2);
                    }
                    return new SendResult(true, reports);
                } catch (IllegalArgumentException e) {
                    return new SendResult(false, 0);
                }
            }
            return new SendResult(false, 0);
        }

        private String reportLabel() {
            return "deck " + keyLabel + " " + slotLabel(slot) + " " + action.label();
        }

        private static String slotLabel(KeyboardDeckSlot slot) {
            KeyboardDeckSlot safeSlot = slot == null ? KeyboardDeckSlot.NORMAL : slot;
            if (safeSlot == KeyboardDeckSlot.FN) {
                return "FN";
            }
            if (safeSlot == KeyboardDeckSlot.LONG_PRESS) {
                return "Long press";
            }
            return "Normal";
        }
    }

    public static final class SendResult {
        private final boolean ok;
        private final int reportCount;
        private final String message;

        private SendResult(boolean ok, int reportCount) {
            this(ok, reportCount, "");
        }

        private SendResult(boolean ok, int reportCount, String message) {
            this.ok = ok;
            this.reportCount = reportCount;
            this.message = message == null ? "" : message;
        }

        public boolean ok() {
            return ok;
        }

        public int reportCount() {
            return reportCount;
        }

        public String message() {
            return message;
        }

        private SendResult withMessage(String message) {
            return new SendResult(ok, reportCount, message);
        }
    }
}
