package dev.viboard.app.ui.main;

import android.content.Context;

import dev.viboard.app.profile.CommandPadCommand;
import dev.viboard.app.profile.CommandPadProfileSet;
import dev.viboard.app.input.TextTyper;
import dev.viboard.app.theme.ThemeTokens;

import java.util.ArrayList;
import java.util.List;

public final class CommandPadMainController {
    private final List<ControlButtonView> controls = new ArrayList<>();
    private CommandPadProfileSet profiles = CommandPadProfileSet.defaults();
    private ThemeTokens theme = ThemeTokens.hardwareDark();
    private boolean sendReady = true;

    public CommandPadProfileSet profiles() {
        return profiles;
    }

    public void setProfiles(CommandPadProfileSet profiles) {
        this.profiles = profiles == null ? CommandPadProfileSet.defaults() : profiles;
    }

    public void addControls(
            Context context,
            ThemeTokens theme,
            MainShellLayout shell,
            String toolProfileId,
            boolean fnActive) {
        controls.clear();
        this.theme = theme == null ? ThemeTokens.hardwareDark() : theme;
        for (int i = 0; i < MainShellGeometry.commandPadCount(); i++) {
            ControlButtonView control = new ControlButtonView(
                    context,
                    this.theme,
                    MainReferenceHome.commandPadBounds(this.theme, i),
                    CommandPadMainBinding.titleFor(profiles, toolProfileId, fnActive, i),
                    subtitleFor(toolProfileId, fnActive, i),
                    CommandPadMainBinding.iconForIndex(i));
            control.setCommandStyle(true);
            controls.add(control);
            shell.addView(control);
        }
        render(toolProfileId, fnActive);
    }

    public void render(String toolProfileId, boolean fnActive) {
        for (int i = 0; i < controls.size(); i++) {
            ControlButtonView control = controls.get(i);
            control.setTitleText(CommandPadMainBinding.titleFor(profiles, toolProfileId, fnActive, i));
            control.setSubtitleText(subtitleFor(toolProfileId, fnActive, i));
            control.setDegradedVisual(!sendReady);
            control.setSelectedVisual(fnActive);
        }
    }

    public void setSendReady(boolean canSendReports) {
        sendReady = canSendReports;
        for (ControlButtonView control : controls) {
            control.setDegradedVisual(!canSendReports);
        }
    }

    public Action actionFor(
            int index,
            String toolProfileId,
            String toolDisplayName,
            boolean fnActive,
            boolean canSendReports) {
        if (!canSendReports) {
            return Action.noop("Command pad cannot send until HID is connected.");
        }
        CommandPadCommand command = CommandPadMainBinding.commandFor(profiles, toolProfileId, fnActive, index);
        if (!command.action().sendsText()) {
            return Action.noop("Command pad " + command.label() + " is disabled.");
        }
        return Action.sendText(
                toolDisplayName,
                fnActive,
                command.label(),
                CommandPadMainBinding.sendTextFor(command),
                command.action().clearDraftBefore());
    }

    private String subtitleFor(String toolProfileId, boolean fnActive, int index) {
        String subtitle = CommandPadMainBinding.subtitleFor(profiles, toolProfileId, fnActive, index);
        return displaySubtitleForTheme(theme, fnActive, subtitle);
    }

    static String displaySubtitleForTheme(ThemeTokens theme, boolean fnActive, String subtitle) {
        if (!fnActive && MainReferenceHome.usesFreshReference(theme) && subtitle.startsWith("FN: ")) {
            return subtitle.substring(4);
        }
        return subtitle;
    }

    public static final class Action {
        private final boolean shouldSend;
        private final String message;
        private final String text;
        private final boolean clearDraftBefore;
        private final String toolDisplayName;
        private final boolean fnActive;
        private final String commandLabel;

        private Action(
                boolean shouldSend,
                String message,
                String text,
                boolean clearDraftBefore,
                String toolDisplayName,
                boolean fnActive,
                String commandLabel) {
            this.shouldSend = shouldSend;
            this.message = message;
            this.text = text;
            this.clearDraftBefore = clearDraftBefore;
            this.toolDisplayName = toolDisplayName;
            this.fnActive = fnActive;
            this.commandLabel = commandLabel;
        }

        static Action noop(String message) {
            return new Action(false, message, "", false, "", false, "");
        }

        static Action sendText(
                String toolDisplayName,
                boolean fnActive,
                String commandLabel,
                String text,
                boolean clearDraftBefore) {
            return new Action(true, "", text, clearDraftBefore, toolDisplayName, fnActive, commandLabel);
        }

        public boolean shouldSend() {
            return shouldSend;
        }

        public String text() {
            return text;
        }

        public boolean clearDraftBefore() {
            return clearDraftBefore;
        }

        public String message(boolean ok, int reportCount) {
            if (!shouldSend) {
                return message;
            }
            return "command pad " + toolDisplayName + " "
                    + (fnActive ? "FN" : "Normal") + " " + commandLabel
                    + " type returned " + ok + " with " + reportCount
                    + " keyboard reports.";
        }

        public SendResult send(TextTyper typer, TextTyper.KeyEmitter emitter, Runnable clearDraft) {
            if (!shouldSend) {
                return new SendResult(false, 0);
            }
            if (clearDraftBefore && clearDraft != null) {
                clearDraft.run();
            }
            boolean ok = typer.type(text, emitter);
            return new SendResult(ok, typer.reportCountFor(text));
        }
    }

    public static final class SendResult {
        private final boolean ok;
        private final int reportCount;

        private SendResult(boolean ok, int reportCount) {
            this.ok = ok;
            this.reportCount = reportCount;
        }

        public boolean ok() {
            return ok;
        }

        public int reportCount() {
            return reportCount;
        }
    }
}
