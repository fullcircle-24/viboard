package dev.viboard.app.ui.settings;

import dev.viboard.app.profile.CommandPadAction;
import dev.viboard.app.profile.CommandPadCommand;
import dev.viboard.app.profile.CommandPadLayer;
import dev.viboard.app.profile.CommandPadMatrix;
import dev.viboard.app.profile.CommandPadProfileSet;
import dev.viboard.app.profile.DefaultCommandProfiles;
import dev.viboard.app.profile.ToolProfileDefaults;

final class CommandPadsScreenState {
    private final String toolProfileId;
    private final CommandPadLayer layer;
    private final int selectedIndex;

    private CommandPadsScreenState(String toolProfileId, CommandPadLayer layer, int selectedIndex) {
        this.toolProfileId = normalizeTool(toolProfileId);
        this.layer = layer == null ? CommandPadLayer.NORMAL : layer;
        this.selectedIndex = Math.max(0, Math.min(CommandPadMatrix.PAD_COUNT - 1, selectedIndex));
    }

    static CommandPadsScreenState initial() {
        return new CommandPadsScreenState(ToolProfileDefaults.CODEX_ID, CommandPadLayer.NORMAL, 0);
    }

    CommandPadsScreenState withTool(String nextToolProfileId) {
        return new CommandPadsScreenState(nextToolProfileId, layer, selectedIndex);
    }

    CommandPadsScreenState withLayer(CommandPadLayer nextLayer) {
        return new CommandPadsScreenState(toolProfileId, nextLayer, selectedIndex);
    }

    CommandPadsScreenState withSelectedIndex(int nextSelectedIndex) {
        return new CommandPadsScreenState(toolProfileId, layer, nextSelectedIndex);
    }

    CommandPadCommand selectedCommand(CommandPadProfileSet profileSet) {
        CommandPadProfileSet safeSet = profileSet == null ? CommandPadProfileSet.defaults() : profileSet;
        return safeSet.matrixForTool(toolProfileId).commandAt(layer, selectedIndex);
    }

    CommandPadCommand editedCommand(CommandPadProfileSet profileSet, String nextText) {
        CommandPadCommand current = selectedCommand(profileSet);
        return CommandPadCommand.of(
                current.label(),
                CommandPadAction.textCommand(
                        normalizeText(nextText, current.actionText()),
                        current.sendEnterAfter(),
                        current.action().clearDraftBefore()));
    }

    String toolProfileId() {
        return toolProfileId;
    }

    CommandPadLayer layer() {
        return layer;
    }

    int selectedIndex() {
        return selectedIndex;
    }

    private static String normalizeText(String text, String fallback) {
        String value = text == null ? "" : text.trim();
        if (value.length() == 0) {
            return fallback == null ? "" : fallback;
        }
        return value;
    }

    private static String normalizeTool(String value) {
        String[] ids = DefaultCommandProfiles.toolIds();
        for (String id : ids) {
            if (id.equals(value)) {
                return id;
            }
        }
        return ToolProfileDefaults.CODEX_ID;
    }
}
