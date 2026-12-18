package dev.viboard.app.profile;

import dev.viboard.app.input.TextSendMethod;

public final class SendSettings {
    private final TextSendMethod method;
    private final boolean addEnterAfterSend;
    private final boolean clearAfterSend;

    public SendSettings(TextSendMethod method, boolean addEnterAfterSend, boolean clearAfterSend) {
        this.method = method == null ? TextSendMethod.AUTO : method;
        this.addEnterAfterSend = addEnterAfterSend;
        this.clearAfterSend = clearAfterSend;
    }

    public static SendSettings defaults() {
        return new SendSettings(TextSendMethod.AUTO, false, true);
    }

    public TextSendMethod method() {
        return method;
    }

    public boolean addEnterAfterSend() {
        return addEnterAfterSend;
    }

    public boolean clearAfterSend() {
        return clearAfterSend;
    }
}
