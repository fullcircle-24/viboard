package dev.viboard.app.input;

public final class TextSendPlan {
    private final TextSendMethod method;
    private final boolean supported;
    private final boolean printableAsciiOnly;
    private final boolean requiresHostClipboard;
    private final String reason;

    public TextSendPlan(
            TextSendMethod method,
            boolean supported,
            boolean printableAsciiOnly,
            boolean requiresHostClipboard,
            String reason) {
        this.method = method;
        this.supported = supported;
        this.printableAsciiOnly = printableAsciiOnly;
        this.requiresHostClipboard = requiresHostClipboard;
        this.reason = reason;
    }

    public TextSendMethod method() {
        return method;
    }

    public boolean supported() {
        return supported;
    }

    public boolean printableAsciiOnly() {
        return printableAsciiOnly;
    }

    public boolean requiresHostClipboard() {
        return requiresHostClipboard;
    }

    public String reason() {
        return reason;
    }

    public String summary() {
        return method
                + " supported=" + supported
                + " asciiOnly=" + printableAsciiOnly
                + " hostClipboard=" + requiresHostClipboard
                + " reason=" + reason;
    }
}
