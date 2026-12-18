package dev.viboard.app.ui.main;

import dev.viboard.app.profile.CommandPadCommand;
import dev.viboard.app.profile.CommandPadLayer;
import dev.viboard.app.profile.CommandPadProfileSet;
import dev.viboard.app.profile.ToolProfileDefaults;

public final class CommandPadMainBinding {
    public static CommandPadCommand commandFor(
            CommandPadProfileSet profileSet,
            String toolProfileId,
            boolean fnActive,
            int index) {
        CommandPadProfileSet safeSet = profileSet == null ? CommandPadProfileSet.defaults() : profileSet;
        String safeTool = toolProfileId == null ? ToolProfileDefaults.CODEX_ID : toolProfileId;
        return safeSet.matrixForTool(safeTool).commandAt(layer(fnActive), index);
    }

    public static String titleFor(
            CommandPadProfileSet profileSet,
            String toolProfileId,
            boolean fnActive,
            int index) {
        return commandFor(profileSet, toolProfileId, fnActive, index).label();
    }

    public static String subtitleFor(
            CommandPadProfileSet profileSet,
            String toolProfileId,
            boolean fnActive,
            int index) {
        CommandPadProfileSet safeSet = profileSet == null ? CommandPadProfileSet.defaults() : profileSet;
        String safeTool = toolProfileId == null ? ToolProfileDefaults.CODEX_ID : toolProfileId;
        CommandPadCommand paired = safeSet.matrixForTool(safeTool).commandAt(layer(!fnActive), index);
        return fnActive ? "N: " + paired.label() : "FN: " + paired.label();
    }

    public static String sendTextFor(CommandPadCommand command) {
        if (command == null || !command.action().sendsText()) {
            return "";
        }
        return command.actionText() + (command.sendEnterAfter() ? "\n" : "");
    }

    public static int iconForIndex(int index) {
        switch (index) {
            case 0:
                return ControlButtonView.ICON_PLAN;
            case 1:
                return ControlButtonView.ICON_REVIEW;
            case 2:
                return ControlButtonView.ICON_COMPACT;
            case 3:
                return ControlButtonView.ICON_STATUS;
            default:
                throw new IllegalArgumentException("unknown command pad index " + index);
        }
    }

    private static CommandPadLayer layer(boolean fnActive) {
        return fnActive ? CommandPadLayer.FN : CommandPadLayer.NORMAL;
    }

    private CommandPadMainBinding() {
    }
}
