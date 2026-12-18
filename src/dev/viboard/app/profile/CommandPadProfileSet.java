package dev.viboard.app.profile;

public final class CommandPadProfileSet {
    private final CommandPadMatrix[] matrices;

    private CommandPadProfileSet(CommandPadMatrix[] matrices) {
        this.matrices = normalize(matrices);
    }

    public static CommandPadProfileSet defaults() {
        return new CommandPadProfileSet(DefaultCommandProfiles.matrices());
    }

    public static CommandPadProfileSet defaultsForHost(String hostProfileId) {
        return HostProfileDefaults.commandPadProfileSetFor(hostProfileId);
    }

    public static CommandPadProfileSet of(CommandPadMatrix[] matrices) {
        return new CommandPadProfileSet(matrices);
    }

    public CommandPadMatrix[] matrices() {
        return matrices.clone();
    }

    public CommandPadMatrix matrixForTool(String toolProfileId) {
        for (CommandPadMatrix matrix : matrices) {
            if (matrix.toolProfileId().equals(toolProfileId)) {
                return matrix;
            }
        }
        return matrices[0];
    }

    public CommandPadProfileSet withMatrix(CommandPadMatrix updated) {
        if (updated == null) {
            throw new IllegalArgumentException("updated matrix must not be null");
        }
        CommandPadMatrix[] next = matrices();
        for (int i = 0; i < next.length; i++) {
            if (next[i].toolProfileId().equals(updated.toolProfileId())) {
                next[i] = updated;
                return new CommandPadProfileSet(next);
            }
        }
        throw new IllegalArgumentException("unknown command profile id " + updated.toolProfileId());
    }

    public CommandPadProfileSet withCommand(
            String toolProfileId,
            CommandPadLayer layer,
            int index,
            CommandPadCommand command) {
        CommandPadMatrix matrix = matrixForTool(toolProfileId);
        return withMatrix(matrix.withCommand(layer, index, command));
    }

    public CommandPadProfileSet restoreDefaults(String toolProfileId) {
        return withMatrix(DefaultCommandProfiles.forTool(toolProfileId));
    }

    private static CommandPadMatrix[] normalize(CommandPadMatrix[] source) {
        if (source == null || source.length == 0) {
            throw new IllegalArgumentException("matrices must not be empty");
        }
        CommandPadMatrix[] normalized = source.clone();
        for (int i = 0; i < normalized.length; i++) {
            if (normalized[i] == null) {
                throw new IllegalArgumentException("matrix must not be null");
            }
            for (int j = i + 1; j < normalized.length; j++) {
                if (normalized[j] != null
                        && normalized[i].toolProfileId().equals(normalized[j].toolProfileId())) {
                    throw new IllegalArgumentException(
                            "duplicate command profile id " + normalized[i].toolProfileId());
                }
            }
        }
        return normalized;
    }
}
