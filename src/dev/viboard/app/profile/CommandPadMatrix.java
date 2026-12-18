package dev.viboard.app.profile;

public final class CommandPadMatrix {
    public static final int PAD_COUNT = 4;

    private final String toolProfileId;
    private final CommandPadCommand[] normalCommands;
    private final CommandPadCommand[] fnCommands;

    private CommandPadMatrix(
            String toolProfileId,
            CommandPadCommand[] normalCommands,
            CommandPadCommand[] fnCommands) {
        this.toolProfileId = requireToolProfileId(toolProfileId);
        this.normalCommands = copyCommands(normalCommands, "normalCommands");
        this.fnCommands = copyCommands(fnCommands, "fnCommands");
    }

    public static CommandPadMatrix of(
            String toolProfileId,
            CommandPadCommand[] normalCommands,
            CommandPadCommand[] fnCommands) {
        return new CommandPadMatrix(toolProfileId, normalCommands, fnCommands);
    }

    public String toolProfileId() {
        return toolProfileId;
    }

    public CommandPadCommand commandAt(CommandPadLayer layer, int index) {
        if (index < 0 || index >= PAD_COUNT) {
            throw new IllegalArgumentException("unknown command pad index " + index);
        }
        return commandsFor(layer)[index];
    }

    public CommandPadMatrix withCommand(CommandPadLayer layer, int index, CommandPadCommand command) {
        if (command == null) {
            throw new IllegalArgumentException("command must not be null");
        }
        if (index < 0 || index >= PAD_COUNT) {
            throw new IllegalArgumentException("unknown command pad index " + index);
        }
        CommandPadLayer safeLayer = layer == null ? CommandPadLayer.NORMAL : layer;
        CommandPadCommand[] normal = normalCommands();
        CommandPadCommand[] fn = fnCommands();
        if (safeLayer == CommandPadLayer.FN) {
            fn[index] = command;
        } else {
            normal[index] = command;
        }
        return new CommandPadMatrix(toolProfileId, normal, fn);
    }

    public CommandPadCommand[] commandsFor(CommandPadLayer layer) {
        CommandPadLayer safeLayer = layer == null ? CommandPadLayer.NORMAL : layer;
        return (safeLayer == CommandPadLayer.FN ? fnCommands : normalCommands).clone();
    }

    public CommandPadCommand[] normalCommands() {
        return normalCommands.clone();
    }

    public CommandPadCommand[] fnCommands() {
        return fnCommands.clone();
    }

    private static String requireToolProfileId(String value) {
        if (value == null || value.trim().length() == 0) {
            throw new IllegalArgumentException("toolProfileId must not be empty");
        }
        return value;
    }

    private static CommandPadCommand[] copyCommands(CommandPadCommand[] source, String label) {
        if (source == null || source.length != PAD_COUNT) {
            throw new IllegalArgumentException(label + " must contain " + PAD_COUNT + " commands");
        }
        CommandPadCommand[] copy = source.clone();
        for (CommandPadCommand command : copy) {
            if (command == null) {
                throw new IllegalArgumentException(label + " must not contain null commands");
            }
        }
        return copy;
    }
}
